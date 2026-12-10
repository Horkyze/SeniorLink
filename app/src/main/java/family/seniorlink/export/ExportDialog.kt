package family.seniorlink.export

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import family.seniorlink.MainViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExportDialog(model: MainViewModel, source: String, phone: String, close: () -> Unit) {
    var choices by rememberSaveable(source) { mutableStateOf<List<String>>(ExportData.entries.map { it.name }) }
    var startMillis by rememberSaveable(source) { mutableStateOf<Long?>(null) }
    var endMillis by rememberSaveable(source) { mutableStateOf<Long?>(null) }
    var choosingRange by rememberSaveable { mutableStateOf(false) }
    val zone = rememberSaveable(source) { ZoneId.systemDefault().id }
    fun pickerDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    val period = HeartReportPeriod(ZoneId.of(zone), startMillis?.let(::pickerDate), endMillis?.let(::pickerDate))
    var checking by remember { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val writing by model.exporting.collectAsStateWithLifecycle()
    val busy = picking || checking || writing
    val scope = rememberCoroutineScope()
    val selected = choices.map(ExportData::valueOf).toSet()

    fun save(uri: Uri?, pdf: Boolean) {
        picking = false
        if (uri == null) return
        model.saveExport(uri, source, phone, if (pdf) setOf(ExportData.HEART) else selected, period.takeIf { pdf })
        close()
    }
    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { save(it, false) }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { save(it, true) }
    fun chooseDestination(pdf: Boolean) {
        checking = true
        message = null
        scope.launch {
            try {
                val data = if (pdf) setOf(ExportData.HEART) else selected
                if (model.hasSavedExport(source, data, period.takeIf { pdf })) {
                    picking = true
                    if (pdf) {
                        val dates = period.from?.let { "${it}-to-${period.through}" } ?: LocalDate.now().toString()
                        pdfPicker.launch("SeniorLink-heart-rate-$dates.pdf")
                    } else csvPicker.launch("SeniorLink-data-${LocalDate.now()}.csv")
                } else message = if (pdf) "No saved heart-rate readings in this range."
                    else "No saved data matches your selection."
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                picking = false
                message = "Could not open the export. Check the selected phone and try again."
            } finally {
                checking = false
            }
        }
    }

    AlertDialog(onDismissRequest = { if (!busy) close() }, title = { Text("Export data") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Saved history from $phone", style = MaterialTheme.typography.titleSmall)
                message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Save a copy to a location you choose.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Text("Heart-rate PDF", style = MaterialTheme.typography.titleSmall)
                Text(period.label)
                Row {
                    TextButton(onClick = { choosingRange = true }, enabled = !busy) { Text("Choose date range") }
                    if (startMillis != null) TextButton(onClick = {
                        startMillis = null
                        endMillis = null
                        message = null
                    }, enabled = !busy) { Text("Use all dates") }
                }
                Button(onClick = { chooseDestination(true) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Save heart-rate PDF")
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                Text("CSV · All saved days", style = MaterialTheme.typography.titleSmall)
                ExportData.entries.forEach { option ->
                    val checked = option in selected
                    Row(Modifier.fillMaxWidth().toggleable(checked, enabled = !busy, role = Role.Checkbox) {
                        choices = if (it) choices + option.name else choices - option.name
                        message = null
                    }.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked, onCheckedChange = null, enabled = !busy)
                        Text(option.label, Modifier.padding(start = 10.dp))
                    }
                }
            }
        }, confirmButton = {
            TextButton(onClick = { chooseDestination(false) }, enabled = selected.isNotEmpty() && !busy) { Text("Save CSV") }
        }, dismissButton = { TextButton(onClick = close, enabled = !busy) { Text("Close") } })

    if (choosingRange) {
        val picker = rememberDateRangePickerState(initialSelectedStartDateMillis = startMillis,
            initialSelectedEndDateMillis = endMillis)
        DatePickerDialog(onDismissRequest = { choosingRange = false }, confirmButton = {
            TextButton(enabled = picker.selectedStartDateMillis != null && picker.selectedEndDateMillis != null, onClick = {
                startMillis = picker.selectedStartDateMillis
                endMillis = picker.selectedEndDateMillis
                message = null
                choosingRange = false
            }) { Text("Apply range") }
        }, dismissButton = { TextButton(onClick = { choosingRange = false }) { Text("Cancel") } }) {
            DateRangePicker(picker, modifier = Modifier.weight(1f, fill = false))
        }
    }
}
