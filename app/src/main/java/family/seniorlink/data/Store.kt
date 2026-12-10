package family.seniorlink.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import family.seniorlink.mailbox.MailboxStore
import family.seniorlink.core.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StoredEvent(val source: String, val event: Event)
data class TelegramJob(val source: String, val event: Event, val attempts: Int)

/** One transaction boundary owns event insertion, deduplication and cursor advancement. */
class Store(context: Context, name: String = "seniorlink") : SQLiteOpenHelper(context, "$name.db", null, 3), Inbox {
    val mailbox = MailboxStore(this)
    private val prefs = context.getSharedPreferences("$name-settings", Context.MODE_PRIVATE)
    private val revision = MutableStateFlow(0L)
    val changes = revision.asStateFlow()
    @Volatile var settings: Settings = prefs.getString("settings", null)
        ?.let { Wire.json.decodeFromString<Settings>(it) } ?: Settings()
        private set

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE peers(id TEXT PRIMARY KEY, name TEXT NOT NULL, cursor INTEGER NOT NULL DEFAULT 0, contact INTEGER NOT NULL DEFAULT 0, gap INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE counters(source TEXT PRIMARY KEY, sequence INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE events(source TEXT NOT NULL, sequence INTEGER NOT NULL, storedAt INTEGER NOT NULL, json TEXT NOT NULL, kind TEXT NOT NULL, occurredAt INTEGER NOT NULL, PRIMARY KEY(source, sequence))")
        createLocationIndex(db)
        MailboxStore.create(db)
        db.execSQL("CREATE TABLE telegram(source TEXT NOT NULL, sequence INTEGER NOT NULL, retryAt INTEGER NOT NULL, attempts INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(source, sequence), FOREIGN KEY(source, sequence) REFERENCES events(source, sequence) ON DELETE CASCADE)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion in 1..2 && newVersion == 3) { "A migration is required; never silently discard safety history." }
        if (oldVersion == 1) {
            db.execSQL("ALTER TABLE events ADD COLUMN kind TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE events ADD COLUMN occurredAt INTEGER NOT NULL DEFAULT 0")
            db.rawQuery("SELECT source,sequence,json FROM events", null).use { cursor ->
                while (cursor.moveToNext()) {
                    val event = Wire.json.decodeFromString<Event>(cursor.getString(2))
                    db.execSQL("UPDATE events SET kind=?,occurredAt=? WHERE source=? AND sequence=?",
                        arrayOf(event.kind.name, event.occurredAt, cursor.getString(0), cursor.getLong(1)))
                }
            }
            createLocationIndex(db)
        }
        MailboxStore.create(db)
    }

    private fun createLocationIndex(db: SQLiteDatabase) = db.execSQL(
        "CREATE INDEX events_location ON events(source,kind,occurredAt DESC,sequence DESC)",
    )

    private fun changed() { revision.value += 1 }

    @Synchronized fun updateSettings(requested: Settings, localId: String) {
        // Give each selected device a random shareable ID, independent of its Bluetooth address.
        val next = requested.copy(wearableId = when {
            requested.wearableAddress.isEmpty() -> ""
            requested.wearableAddress != settings.wearableAddress || settings.wearableId.isEmpty() -> java.util.UUID.randomUUID().toString()
            else -> settings.wearableId
        })
        require(next.role == settings.role || settings.role == Role.UNSET)
        require(next.smsSenders.length <= SmsPolicy.MAX_SENDERS_LENGTH && next.telegramChat.length <= 100)
        require(next.wearableName.length <= 80 && (next.wearableAddress.isEmpty() ||
            Regex("[0-9A-F]{2}(:[0-9A-F]{2}){5}").matches(next.wearableAddress)))
        require(!next.wearable || next.wearableAddress.isNotEmpty())
        val old = settings
        // Remove retained local content when its permission is withdrawn, including queued Telegram jobs.
        transaction { db ->
            localEvents(localId).forEach { event ->
                val withdraw = !next.allows(event.kind) ||
                    (event.kind == Kind.WEARABLE && old.wearableAddress != next.wearableAddress) ||
                    (event.kind == Kind.SMS && ((event.body != null && !next.smsBodies) || !SmsPolicy.permits(event.sender.orEmpty(), next)))
                if (withdraw) db.delete("events", "source=? AND sequence=?", arrayOf(localId, event.sequence.toString()))
            }
            if (!next.telegram || old.telegramChat != next.telegramChat) db.delete("telegram", null, null)
            if (old != next && old.role == Role.SHARER) mailbox.invalidate(db)
        }
        check(prefs.edit().putString("settings", Wire.json.encodeToString(next)).commit())
        settings = next
        changed()
    }

    @Synchronized fun peers(): List<Peer> = readableDatabase.rawQuery(
        "SELECT id,name,cursor,contact,gap FROM peers ORDER BY name,id", null,
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(Peer(c.getString(0), c.getString(1), c.getLong(2), c.getLong(3), c.getInt(4) != 0))
        }
    }

    @Synchronized fun approved(id: String): Boolean = peers().any { it.id == id }

    @Synchronized fun addPeer(id: String, name: String, ownId: String) {
        require(Pairing.parsePeer(id, ownId) == id)
        require(name.isNotBlank() && name.length <= 40)
        require(approved(id) || peers().size < 8) { "At most eight paired phones." }
        if (approved(id)) {
            writableDatabase.execSQL("UPDATE peers SET name=? WHERE id=?", arrayOf(name, id))
        } else {
            writableDatabase.execSQL("INSERT INTO peers(id,name) VALUES(?,?)", arrayOf(id, name))
        }
        changed()
    }

    @Synchronized fun removePeer(id: String) {
        transaction { db ->
            mailbox.closePeer(db, id)
            db.delete("peers", "id=?", arrayOf(id))
            if (settings.role == Role.CAREGIVER) db.delete("events", "source=?", arrayOf(id))
        }
        changed()
    }

    @Synchronized fun append(source: String, event: Event, now: Long): Event {
        require(settings.role == Role.SHARER && settings.allows(event.kind))
        var saved = event
        transaction { db ->
            val seq = latest(source) + 1
            saved = event.copy(sequence = seq)
            if (saved.kind == Kind.SMS) {
                require(SmsPolicy.permits(saved.sender.orEmpty(), settings))
                saved = saved.copy(body = if (settings.smsBodies) saved.body?.let(SmsPolicy::safeBody) else null)
            }
            saved.validate()
            db.execSQL("INSERT OR REPLACE INTO counters(source,sequence) VALUES(?,?)", arrayOf<Any>(source, seq))
            insert(db, source, saved, now)
            mailbox.enqueue(db, source, seq)
            if (settings.telegram) {
                db.execSQL("INSERT INTO telegram(source,sequence,retryAt) VALUES(?,?,?)", arrayOf<Any>(source, seq, now))
            }
            prune(db, source, now)
        }
        changed()
        return saved
    }

    @Synchronized fun latest(source: String): Long = readableDatabase.rawQuery(
        "SELECT sequence FROM counters WHERE source=?", arrayOf(source),
    ).use { if (it.moveToFirst()) it.getLong(0) else 0 }

    @Synchronized fun batch(source: String, after: Long, now: Long): Batch {
        require(after in 0..latest(source))
        prune(writableDatabase, source, now)
        val latest = latest(source)
        val earliest = readableDatabase.rawQuery(
            "SELECT MIN(sequence) FROM events WHERE source=?", arrayOf(source),
        ).use { it.moveToFirst(); if (it.isNull(0)) latest + 1 else it.getLong(0) }
        val scanned = readableDatabase.rawQuery(
            "SELECT json FROM events WHERE source=? AND sequence>? ORDER BY sequence LIMIT ${Wire.PAGE_SIZE}",
            arrayOf(source, after.toString()),
        ).use { c -> buildList { while (c.moveToNext()) add(Wire.json.decodeFromString<Event>(c.getString(0))) } }
        return Batch(
            source = source,
            through = if (scanned.size < Wire.PAGE_SIZE) latest else scanned.last().sequence,
            latest = latest,
            earliest = earliest,
            events = scanned.filter { settings.allows(it.kind) },
        )
    }

    @Synchronized override fun cursor(source: String): Long =
        peers().firstOrNull { it.id == source }?.cursor ?: error("Phone is no longer paired")

    @Synchronized override fun commit(batch: Batch, receivedAt: Long) {
        require(settings.role == Role.CAREGIVER && approved(batch.source))
        val after = cursor(batch.source)
        batch.validate(batch.source, after)
        transaction { db ->
            batch.events.forEach { insert(db, batch.source, it, receivedAt) }
            db.execSQL(
                "UPDATE peers SET cursor=?,contact=?,gap=MAX(gap,?) WHERE id=?",
                arrayOf<Any>(batch.through, receivedAt, if (batch.hasGap(after)) 1 else 0, batch.source),
            )
            prune(db, batch.source, receivedAt)
        }
        changed()
    }

    @Synchronized fun acknowledge(peer: String, through: Long, now: Long) {
        require(approved(peer) && through >= 0)
        writableDatabase.execSQL(
            "UPDATE peers SET cursor=MAX(cursor,?),contact=? WHERE id=?", arrayOf<Any>(through, now, peer),
        )
        changed()
    }

    @Synchronized fun recent(now: Long = System.currentTimeMillis()): List<StoredEvent> {
        writableDatabase.delete("events", "storedAt<?", arrayOf((now - RETENTION_MS).toString()))
        return readableDatabase.rawQuery(
        "SELECT source,json FROM events ORDER BY storedAt DESC,sequence DESC LIMIT 100", null,
        ).use { c ->
            buildList {
                while (c.moveToNext()) add(StoredEvent(c.getString(0), Wire.json.decodeFromString<Event>(c.getString(1))))
            }
        }
    }

    /** A fresh snapshot of the selected phone, independent of dashboard limits. */
    @Synchronized internal fun exportEvents(source: String, localId: String, kinds: Set<Kind>,
        now: Long = System.currentTimeMillis()): List<Event> {
        val allowed = when (settings.role) {
            Role.SHARER -> source == localId
            Role.CAREGIVER -> approved(source)
            Role.UNSET -> false
        }
        require(allowed) { "Phone is unavailable" }
        val selected = kinds.filter { settings.role == Role.CAREGIVER || settings.allows(it) }
        if (selected.isEmpty()) return emptyList()
        val placeholders = selected.joinToString(",") { "?" }
        val args = arrayOf(source, (now - RETENTION_MS).toString()) + selected.map { it.name }
        return readableDatabase.rawQuery(
            "SELECT json FROM events WHERE source=? AND storedAt>=? AND kind IN ($placeholders) " +
                "ORDER BY occurredAt,sequence", args,
        ).use { cursor -> buildList {
            while (cursor.moveToNext()) add(Wire.json.decodeFromString<Event>(cursor.getString(0)))
        } }
    }

    /** Counts use all retained records, independent of the limited mixed dashboard feed. */
    @Synchronized fun activityDay(source: String, date: LocalDate, kind: Kind? = null, limit: Int = 0,
        now: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): ActivityDay {
        require(limit in 0..10_000)
        val (start, end) = dayBounds(date, zone)
        val cutoff = (now - RETENTION_MS).toString()
        val where = "source=? AND storedAt>=? AND occurredAt>=? AND occurredAt<?"
        val args = arrayOf(source, cutoff, start.toString(), end.toString())
        val counts = readableDatabase.rawQuery(
            "SELECT kind,COUNT(*),MAX(occurredAt) FROM events WHERE $where GROUP BY kind", args,
        ).use { c -> buildList {
            while (c.moveToNext()) add(ActivityCount(Kind.valueOf(c.getString(0)), c.getInt(1), c.getLong(2)))
        } }
        fun records(filter: Kind?, size: Int): List<StoredEvent> = readableDatabase.rawQuery(
            "SELECT json FROM events WHERE $where" + (if (filter != null) " AND kind=?" else "") +
                " ORDER BY occurredAt DESC,sequence DESC LIMIT ?",
            args + (filter?.let { arrayOf(it.name) } ?: emptyArray()) + size.toString(),
        ).use { c -> buildList {
            while (c.moveToNext()) add(StoredEvent(source, Wire.json.decodeFromString<Event>(c.getString(0))))
        } }
        val page = if (limit == 0) emptyList() else records(kind, limit + 1)
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val range = readableDatabase.rawQuery(
            "SELECT MIN(occurredAt),MAX(occurredAt) FROM events WHERE source=? AND storedAt>=?", arrayOf(source, cutoff),
        ).use { c ->
            c.moveToFirst()
            if (c.isNull(0)) today to today else
                minOf(today, Instant.ofEpochMilli(c.getLong(0)).atZone(zone).toLocalDate()) to
                    maxOf(today, Instant.ofEpochMilli(c.getLong(1)).atZone(zone).toLocalDate())
        }
        return ActivityDay(source, date, counts, page.take(limit), page.size > limit, range.first, range.second,
            if (kind == Kind.WEARABLE && limit > 0) records(Kind.WEARABLE, 1000) else emptyList(),
            if (kind == Kind.PHONE_BATTERY && limit > 0) records(Kind.PHONE_BATTERY, 10000) else emptyList())
    }

    /** Resolve an explicitly opened historical fix without keeping a second cache after revocation. */
    @Synchronized fun location(source: String, sequence: Long, now: Long = System.currentTimeMillis()): StoredEvent? =
        readableDatabase.rawQuery("SELECT json FROM events WHERE source=? AND sequence=? AND kind=? AND storedAt>=?",
            arrayOf(source, sequence.toString(), Kind.LOCATION.name, (now - RETENTION_MS).toString()),
        ).use { c -> if (c.moveToFirst()) StoredEvent(source, Wire.json.decodeFromString<Event>(c.getString(0))) else null }

    @Synchronized fun nextTelegram(now: Long): TelegramJob? = readableDatabase.rawQuery(
        "SELECT t.source,e.json,t.attempts FROM telegram t JOIN events e ON e.source=t.source AND e.sequence=t.sequence WHERE t.retryAt<=? ORDER BY t.sequence LIMIT 1",
        arrayOf(now.toString()),
    ).use {
        if (it.moveToFirst()) TelegramJob(it.getString(0), Wire.json.decodeFromString<Event>(it.getString(1)), it.getInt(2))
        else null
    }

    /** Independent of the mixed feed: SMS/unlocks must never crowd locations out. */
    @Synchronized fun locations(source: String, now: Long = System.currentTimeMillis()): List<StoredEvent> {
        writableDatabase.delete("events", "storedAt<?", arrayOf((now - RETENTION_MS).toString()))
        return readableDatabase.rawQuery(
            "SELECT json FROM events WHERE source=? AND kind=? ORDER BY occurredAt DESC,sequence DESC LIMIT 1000",
            arrayOf(source, Kind.LOCATION.name),
        ).use { c -> buildList {
            while (c.moveToNext()) add(StoredEvent(source, Wire.json.decodeFromString<Event>(c.getString(0))))
        } }
    }

    @Synchronized fun finishTelegram(job: TelegramJob, retryAt: Long?) {
        if (retryAt == null) writableDatabase.delete(
            "telegram", "source=? AND sequence=?", arrayOf(job.source, job.event.sequence.toString()),
        ) else writableDatabase.execSQL(
            "UPDATE telegram SET attempts=attempts+1,retryAt=? WHERE source=? AND sequence=?",
            arrayOf<Any>(retryAt, job.source, job.event.sequence),
        )
        changed()
    }

    /** Dedicated wearable history is not displaced by a busy mixed feed. */
    @Synchronized fun wearables(source: String, now: Long = System.currentTimeMillis()): List<StoredEvent> {
        writableDatabase.delete("events", "storedAt<?", arrayOf((now - RETENTION_MS).toString()))
        return readableDatabase.rawQuery(
            "SELECT json FROM events WHERE source=? AND kind=? ORDER BY occurredAt DESC,sequence DESC LIMIT 1000",
            arrayOf(source, Kind.WEARABLE.name),
        ).use { c -> buildList {
            while (c.moveToNext()) add(StoredEvent(source, Wire.json.decodeFromString<Event>(c.getString(0))))
        } }
    }

    /** Battery remains available even when other events fill the Updates feed. */
    @Synchronized fun phoneBattery(source: String, now: Long = System.currentTimeMillis()): StoredEvent? =
        readableDatabase.rawQuery(
            "SELECT json FROM events WHERE source=? AND kind=? AND storedAt>=? ORDER BY occurredAt DESC,sequence DESC LIMIT 1",
            arrayOf(source, Kind.PHONE_BATTERY.name, (now - RETENTION_MS).toString()),
        ).use { c -> if (c.moveToFirst()) StoredEvent(source, Wire.json.decodeFromString<Event>(c.getString(0))) else null }

    /** SMS for one paired sharing phone across all retained days, newest first. */
    @Synchronized internal fun receivedSms(source: String, latestOnly: Boolean, now: Long = System.currentTimeMillis()): List<Event> {
        if (settings.role != Role.CAREGIVER) return emptyList()
        val limit = if (latestOnly) " LIMIT 1" else ""
        return readableDatabase.rawQuery(
            "SELECT json FROM events JOIN peers ON peers.id=events.source " +
                "WHERE source=? AND kind=? AND storedAt>=? ORDER BY occurredAt DESC,sequence DESC" + limit,
            arrayOf(source, Kind.SMS.name, (now - RETENTION_MS).toString()),
        ).use { cursor -> buildList {
            while (cursor.moveToNext()) add(Wire.json.decodeFromString<Event>(cursor.getString(0)))
        } }
    }

    /** Retained battery timeline, independent of mixed activity and other sources. */
    @Synchronized fun phoneBatteries(source: String, now: Long = System.currentTimeMillis()): List<StoredEvent> =
        readableDatabase.rawQuery(
            "SELECT json FROM events WHERE source=? AND kind=? AND storedAt>=? ORDER BY occurredAt DESC,sequence DESC LIMIT 10000",
            arrayOf(source, Kind.PHONE_BATTERY.name, (now - RETENTION_MS).toString()),
        ).use { c -> buildList {
            while (c.moveToNext()) add(StoredEvent(source, Wire.json.decodeFromString<Event>(c.getString(0))))
        } }

    @Synchronized fun pendingTelegram(): Long = readableDatabase.rawQuery("SELECT COUNT(*) FROM telegram", null)
        .use { it.moveToFirst(); it.getLong(0) }

    private fun localEvents(source: String): List<Event> = readableDatabase.rawQuery(
        "SELECT json FROM events WHERE source=?", arrayOf(source),
    ).use { c -> buildList { while (c.moveToNext()) add(Wire.json.decodeFromString<Event>(c.getString(0))) } }

    internal fun insertMailboxEvent(db: SQLiteDatabase, source: String, event: Event, now: Long) {
        insert(db, source, event, now)
        prune(db, source, now)
        changed()
    }

    private fun insert(db: SQLiteDatabase, source: String, event: Event, now: Long) {
        val existing = db.rawQuery("SELECT json FROM events WHERE source=? AND sequence=?", arrayOf(source, event.sequence.toString())).use {
            if (it.moveToFirst()) Wire.json.decodeFromString<Event>(it.getString(0)) else null
        }
        if (existing != null) { require(existing == event) { "Conflicting event identity" }; return }
        val values = ContentValues().apply {
            put("source", source); put("sequence", event.sequence); put("storedAt", now)
            put("json", Wire.json.encodeToString(event))
            put("kind", event.kind.name); put("occurredAt", event.occurredAt)
        }
        db.insertOrThrow("events", null, values)
    }

    private fun prune(db: SQLiteDatabase, source: String, now: Long) {
        mailbox.beforeHistoryPrune(source, now)
        db.delete("events", "source=? AND storedAt<?", arrayOf(source, (now - RETENTION_MS).toString()))
        db.execSQL(
            "DELETE FROM events WHERE source=? AND sequence NOT IN (SELECT sequence FROM events WHERE source=? ORDER BY sequence DESC LIMIT 10000)",
            arrayOf(source, source),
        )
    }

    private inline fun transaction(block: (SQLiteDatabase) -> Unit) {
        val db = writableDatabase
        db.beginTransaction()
        try { block(db); db.setTransactionSuccessful() } finally { db.endTransaction() }
    }

    companion object { const val RETENTION_MS = 7L * 24 * 60 * 60 * 1000 }
}
