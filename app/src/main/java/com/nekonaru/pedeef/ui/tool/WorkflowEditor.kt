package com.nekonaru.pedeef.ui.tool

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.i18n.Id
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.Opts
import com.nekonaru.pedeef.tools.defaults
import com.nekonaru.pedeef.tools.put
import com.nekonaru.pedeef.tools.str
import com.nekonaru.pedeef.tools.stepTools
import kotlinx.serialization.json.JsonObject
import com.nekonaru.pedeef.engine.WorkflowStep
import com.nekonaru.pedeef.tools.Tool
import com.nekonaru.pedeef.data.Workflow
import com.nekonaru.pedeef.data.Workflows
import com.nekonaru.pedeef.ui.kit.LocalSnackbar
import com.nekonaru.pedeef.ui.kit.Options
import kotlinx.serialization.json.decodeFromJsonElement

@Composable
fun WorkflowEditor(opts: Opts, onChange: (Opts) -> Unit) {
  val s = LocalPedeefStrings.current
  val indonesian = s === Id
  val context = androidx.compose.ui.platform.LocalContext.current
  val showMessage = LocalSnackbar.current ?: { _: String -> Unit }
  val editorScope = androidx.compose.runtime.rememberCoroutineScope()
  val steps: List<WorkflowStep> = opts["steps"]?.let { runCatching { kotlinx.serialization.json.Json.decodeFromJsonElement<List<WorkflowStep>>(it) }.getOrNull() } ?: emptyList()
  var saveDialog by remember { mutableStateOf(false) }
  var loadDialog by remember { mutableStateOf(false) }
  var nameInput by remember { mutableStateOf("") }
  var savedWorkflows by remember { mutableStateOf(emptyList<Workflow>()) }
  LaunchedEffect(Unit) {
    savedWorkflows = withContext(kotlinx.coroutines.Dispatchers.IO) { Workflows.load(context) }
  }

  fun apply(next: List<WorkflowStep>) = onChange(opts.put("steps", next))

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (steps.isEmpty()) {
      Text(
        if (indonesian) "Tambah langkah di bawah. Langkah berjalan dari atas ke bawah." else "Add steps below. They run top to bottom.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    steps.forEachIndexed { i, step ->
      val tool = com.nekonaru.pedeef.tools.toolById(step.op) ?: return@forEachIndexed
      Surface(shape = RoundedCornerShape(14.dp), tonalElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${i + 1}.", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(end = 8.dp))
            Text(tool.title(indonesian), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 1)
            IconButton(onClick = { if (i > 0) apply(steps.swap(i, i - 1)) }, enabled = i > 0) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.moveUp) }
            IconButton(onClick = { if (i < steps.size - 1) apply(steps.swap(i, i + 1)) }, enabled = i < steps.size - 1) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.moveDown) }
            IconButton(onClick = { apply(steps.filterIndexed { j, _ -> j != i }) }) { Icon(Icons.Default.Close, contentDescription = s.delete) }
          }
          if (tool.opts.isNotEmpty()) {
            Spacer8()
            Options(tool.opts, step.opts, indonesian, onChange = { newOpts ->
              apply(steps.mapIndexed { j, st -> if (j == i) st.copy(opts = newOpts) else st })
            })
          }
          Spacer8()
          Text(s.condition, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // No "if empty": the engine already skips empty input, so the option did nothing.
            listOf("always" to s.always, "if-size-below" to s.ifSizeBelow, "if-page-count-above" to s.ifPageAbove).forEach { (key, label) ->
              FilterChip(selected = step.condition == key, onClick = {
                apply(steps.mapIndexed { j, st -> if (j == i) st.copy(condition = key) else st })
              }, label = { Text(label) })
            }
          }
          if (step.condition == "if-size-below" || step.condition == "if-page-count-above") {
            OutlinedTextField(
              value = step.opts.str("conditionValue"),
              onValueChange = { raw ->
                val next = JsonObject(step.opts + ("conditionValue" to kotlinx.serialization.json.JsonPrimitive(raw.filter { it.isDigit() }.take(9))))
                apply(steps.mapIndexed { j, st -> if (j == i) st.copy(opts = next) else st })
              },
              label = { Text(s.conditionValue) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          Text(s.repeatTimes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
          Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..10).forEach { count ->
              FilterChip(selected = step.repeat == count, onClick = {
                apply(steps.mapIndexed { j, st -> if (j == i) st.copy(repeat = count) else st })
              }, label = { Text("$count") })
            }
          }
        }
      }
    }
    Text(if (indonesian) "Tambah langkah:" else "Add step:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(stepTools()) { t ->
        AssistChip(onClick = { apply(steps + WorkflowStep("s${System.nanoTime()}", t.id, defaults(t.opts))) }, label = { Text(t.title(indonesian)) })
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TextButton(onClick = { saveDialog = true }) { Text(s.saveWorkflow) }
      TextButton(onClick = { loadDialog = true }) { Text(s.loadWorkflow) }
    }
  }

  if (saveDialog) {
    AlertDialog(
      onDismissRequest = { saveDialog = false },
      title = { Text(s.saveWorkflow) },
      text = { OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, singleLine = true, label = { Text(s.workflowName) }) },
      confirmButton = {
        TextButton(onClick = {
          val name = nameInput
          nameInput = ""
          saveDialog = false
          if (name.isNotBlank()) {
            editorScope.launch {
              savedWorkflows = withContext(kotlinx.coroutines.Dispatchers.IO) {
                Workflows.add(context, Workflow("wf-${System.currentTimeMillis()}", name.trim(), steps))
              }
              showMessage(s.workflowSaved)
            }
          }
        }) { Text(s.ok) }
      },
      dismissButton = { TextButton(onClick = { saveDialog = false }) { Text(s.cancel) } },
    )
  }
  if (loadDialog) {
    AlertDialog(
      onDismissRequest = { loadDialog = false },
      title = { Text(s.loadWorkflow) },
      text = {
        Column {
          val items = savedWorkflows.filter { it.steps.isNotEmpty() }
          if (items.isEmpty()) Text(s.noWorkflows)
          items.forEach { wf ->
            TextButton(onClick = { apply(wf.steps); loadDialog = false }) { Text(wf.name) }
          }
        }
      },
      confirmButton = { TextButton(onClick = { loadDialog = false }) { Text(s.ok) } },
    )
  }
}

@Composable
private fun Spacer8() = androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))

private fun List<WorkflowStep>.swap(a: Int, b: Int): List<WorkflowStep> {
  if (a < 0 || b < 0 || a >= size || b >= size) return this
  return toMutableList().apply { val t = this[a]; this[a] = this[b]; this[b] = t }
}
