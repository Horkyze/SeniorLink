package family.seniorlink.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
enum class Role { UNSET, SHARER, CAREGIVER }

@Serializable
enum class Kind { UNLOCK, LOCATION, SMS, CHECK_IN, WEARABLE, PHONE_BATTERY }

@Serializable
data class Settings(
    val role: Role = Role.UNSET,
    val unlock: Boolean = false,
    val phoneBattery: Boolean = false,
    val location: Boolean = false,
    val sms: Boolean = false,
    val smsBodies: Boolean = false,
    val smsSenders: String = "",
    val telegram: Boolean = false,
    val telegramChat: String = "",
    val wearable: Boolean = false,
    // The Bluetooth address stays on the sharing phone; it is never a wire device identifier.
    val wearableAddress: String = "",
    val wearableName: String = "",
    val wearableId: String = "",
    val smsAllSenders: Boolean = false,
) {
    companion object {
        /** Setup defaults only; legacy decoding must preserve missing/disabled choices. */
        fun forNewRole(role: Role) = Settings(role = role,
            phoneBattery = role == Role.SHARER, unlock = role == Role.SHARER, location = role == Role.SHARER)
    }

    fun allows(kind: Kind): Boolean = when (kind) {
        Kind.UNLOCK -> unlock
        Kind.LOCATION -> location
        Kind.SMS -> sms
        Kind.CHECK_IN -> true
        Kind.WEARABLE -> wearable
        Kind.PHONE_BATTERY -> phoneBattery
    }
}

/** The stable event ID is (authenticated source public key, sequence). */
@Serializable
data class Event(
    val sequence: Long,
    val kind: Kind,
    val occurredAt: Long,
    val sender: String? = null,
    val body: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracy: Float? = null,
    val wearable: WearableSummary? = null,
    val phoneBattery: PhoneBattery? = null,
) {
    fun validate() {
        require(sequence > 0 && occurredAt > 0)
        require((sender?.length ?: 0) <= 100 && (body?.length ?: 0) <= 2000)
        require(kind == Kind.WEARABLE || wearable == null)
        require(kind == Kind.PHONE_BATTERY || phoneBattery == null)
        when (kind) {
            Kind.PHONE_BATTERY -> {
                require(sender == null && body == null && latitude == null && longitude == null && accuracy == null)
                requireNotNull(phoneBattery).validate()
            }
            Kind.WEARABLE -> {
                require(sender == null && body == null && latitude == null && longitude == null && accuracy == null)
                requireNotNull(wearable).validate(occurredAt)
            }
            Kind.LOCATION -> {
                require(latitude != null && latitude.isFinite() && latitude in -90.0..90.0)
                require(longitude != null && longitude.isFinite() && longitude in -180.0..180.0)
                require(accuracy != null && accuracy.isFinite() && accuracy >= 0)
                require(sender == null && body == null)
            }
            Kind.SMS -> {
                require(!sender.isNullOrBlank())
                require(latitude == null && longitude == null && accuracy == null)
            }
            else -> require(
                sender == null && body == null && latitude == null && longitude == null && accuracy == null,
            )
        }
    }
}

@Serializable
data class PhoneBattery(val percent: Int, val charging: Boolean? = null) {
    fun validate() { require(percent in 0..100) }
}

data class Peer(
    val id: String,
    val name: String,
    val cursor: Long = 0,
    val lastContact: Long = 0,
    val historyGap: Boolean = false,
)

@Serializable
data class Pull(val version: Int = Wire.VERSION, val after: Long) {
    fun validate() { require(version == Wire.VERSION && after >= 0) }
}

@Serializable
data class Batch(
    val version: Int = Wire.VERSION,
    val source: String,
    val through: Long,
    val latest: Long,
    val earliest: Long,
    val events: List<Event>,
) {
    fun validate(expectedSource: String, after: Long) {
        require(version == Wire.VERSION && source == expectedSource)
        require(after >= 0 && through >= after && latest >= through)
        require(earliest >= 1 && earliest <= latest + 1)
        require(events.size <= Wire.PAGE_SIZE)
        var previous = after
        events.forEach {
            it.validate()
            require(it.sequence > previous && it.sequence <= through)
            previous = it.sequence
        }
        require(through > after || through == latest) { "Non-progressing batch" }
    }

    fun hasGap(after: Long) = earliest > after + 1
}

@Serializable
data class Ack(val version: Int = Wire.VERSION, val through: Long)

@Serializable
data class Receipt(val version: Int = Wire.VERSION, val through: Long)

object Wire {
    // A distinct ALPN prevents older apps from accepting an enum/payload they cannot decode.
    const val VERSION = 3
    val ALPN = "family.seniorlink/sync/3".toByteArray()
    const val PAGE_SIZE = 20
    const val MAX_REQUEST = 1024
    const val MAX_RESPONSE = 512 * 1024
    val json = Json { encodeDefaults = true }

    inline fun <reified T> encode(value: T): ByteArray =
        json.encodeToString(value).toByteArray(Charsets.UTF_8)

    inline fun <reified T> decode(bytes: ByteArray, limit: Int): T {
        require(bytes.size <= limit) { "Message too large" }
        return json.decodeFromString(bytes.toString(Charsets.UTF_8))
    }
}

object Pairing {
    private val keyPattern = Regex("[0-9a-f]{64}")
    fun parse(text: String): String {
        val key = text.trim().removePrefix("seniorlink:").lowercase()
        require(keyPattern.matches(key)) { "Scan or paste the full SeniorLink public pairing code." }
        return key
    }

    fun parsePeer(text: String, ownId: String): String = parse(text).also {
        require(it != ownId) { "This is your own code. Scan or paste the other phone's code." }
    }

    fun code(key: String) = "seniorlink:${parse(key)}"
}

object SmsPolicy {
    // Exact normalized match, not suffix matching: avoids leaking to lookalike senders.
    fun normalize(sender: String): String = sender.trim().lowercase()
        .replace(Regex("[\\s()\\-]"), "")

    const val MAX_SENDERS_LENGTH = 2000

    private fun selected(allowlist: String) = allowlist.lineSequence()
        .map(::normalize).filter { it.isNotBlank() && it != "*" }

    fun hasSelectedSender(allowlist: String) = selected(allowlist).any()

    fun permits(sender: String, settings: Settings): Boolean = sender.isNotBlank() &&
        (settings.smsAllSenders || normalize(sender) in selected(settings.smsSenders))

    private val secretWord = Regex(
        """(?i)\b(?:otp|verification|verify|password|passcode|security code|pin|overovac\w*|ověřovac\w*|heslo)\b""",
    )
    private val numericCredential = Regex(
        """(?i)\b((?:verification code|security code|passcode|otp|pin)\s*(?:is\s+|[:=]\s*)?)\d{4,8}(?![\w-])""",
    )
    private val referenceOrNumber = Regex(
        """(?i)\b(?:order|invoice|appointment)\s*(?:#|number\s+|no\.\s*)\s*\d{4,8}\b""" +
            """|\b(?:19|20)\d{2}-\d{2}-\d{2}\b|\b\d{1,2}([./])\d{1,2}\1(?:19|20)\d{2}\b|\b\d{4,8}\b""",
    )

    fun safeBody(text: String): String {
        // If a credential has no identifiable numeric boundary, preserve the existing whole-body protection.
        if (secretWord.containsMatchIn(numericCredential.replace(text, ""))) return "[Sensitive-looking message body withheld]"
        val masked = numericCredential.replace(text) { it.groupValues[1] + "[code withheld]" }
        return referenceOrNumber.replace(masked) { match ->
            if (match.value.all(Char::isDigit)) "[Number withheld]" else match.value
        }.take(2000)
    }
}

/** Persist the batch and cursor in one transaction BEFORE the transport sends an ACK. */
interface Inbox {
    fun cursor(source: String): Long
    fun commit(batch: Batch, receivedAt: Long)
}

interface Exchange {
    suspend fun pull(after: Long): Batch
    suspend fun acknowledge(through: Long): Receipt
}

suspend fun catchUpPage(source: String, inbox: Inbox, exchange: Exchange, now: Long): Boolean {
    val after = inbox.cursor(source)
    val batch = exchange.pull(after)
    batch.validate(source, after)
    inbox.commit(batch, now)
    val receipt = exchange.acknowledge(batch.through)
    require(receipt.version == Wire.VERSION && receipt.through == batch.through)
    return batch.through < batch.latest
}
