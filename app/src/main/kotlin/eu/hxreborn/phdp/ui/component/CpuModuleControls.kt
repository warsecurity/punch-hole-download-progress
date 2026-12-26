package eu.hxreborn.phdp.ui.component

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val ZIP = "cpu-graph.zip"
private const val MODULE = "/data/adb/modules/phdp_cpu_graph"

private fun moduleRunning(): Boolean =
    runCatching {
        Class
            .forName("android.os.SystemProperties")
            .getMethod("get", String::class.java)
            .invoke(null, "debug.phdp.module") == "1"
    }.getOrDefault(false)

private fun applyConfig(
    enabled: Boolean,
    speed: Int,
): Boolean =
    runCatching {
        val seconds = listOf("0.5", "1", "2")[speed.coerceIn(0, 2)]
        val on = if (enabled) 1 else 0
        val process = ProcessBuilder("su").redirectErrorStream(true).start()
        process.outputStream.bufferedWriter().use {
            it.write("echo $on > $MODULE/on && echo $seconds > $MODULE/interval\n")
        }
        process.inputStream.readBytes()
        process.waitFor() == 0
    }.getOrDefault(false)

private fun exportZip(context: Context): String =
    runCatching {
        val source = context.assets.open(ZIP).use { it.readBytes() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values =
                ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, ZIP)
                    put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                }
            val resolver = context.contentResolver
            val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
            checkNotNull(resolver.openOutputStream(uri)).use { it.write(source) }
            "Saved to Downloads as $ZIP. Install it in KernelSU or Magisk, then reboot."
        } else {
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), ZIP)
            file.writeBytes(source)
            "Saved to ${file.absolutePath}. Install it in KernelSU or Magisk, then reboot."
        }
    }.getOrElse { "Export failed: ${it.message}" }

private fun hasRoot(): Boolean =
    runCatching {
        val process = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        process.waitFor() == 0 && output.contains("uid=0")
    }.getOrDefault(false)

@Composable
private fun StatusLine(
    name: String,
    ok: Boolean?,
    yes: String,
    no: String,
) {
    val color =
        when (ok) {
            true -> Color(0xFF2E9E44)
            false -> Color(0xFFE53935)
            null -> Color.Gray
        }
    val state =
        when (ok) {
            true -> yes
            false -> no
            null -> "checking"
        }
    Text("\u25CF $name: $state", color = color)
}

@Composable
fun CpuModuleControls(
    enabled: Boolean,
    speed: Int,
    onSpeedChange: (Int) -> Unit,
) {
    val context = LocalContext.current
    var check by remember { mutableStateOf(0) }
    val installed = remember(enabled, check) { moduleRunning() }
    var root by remember { mutableStateOf<Boolean?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { check++ }
    LaunchedEffect(check) { root = withContext(Dispatchers.IO) { hasRoot() } }
    var message by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(enabled, speed) {
        if (!installed) {
            showDialog = enabled
        } else if (!withContext(Dispatchers.IO) { applyConfig(enabled, speed) }) {
            message = "Allow root for this app to change speed or pause the module."
        } else {
            message = ""
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatusLine("Root access", root, "granted", "not granted")
        StatusLine("Module", installed, "running", "not running")
        TextButton(onClick = { check++ }) { Text("Check again") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Fast", "Balanced", "Saver").forEachIndexed { index, label ->
                FilterChip(
                    selected = speed == index,
                    onClick = { onSpeedChange(index) },
                    label = { Text(label) },
                )
            }
        }
        Button(onClick = { message = exportZip(context) }) { Text("Export module") }
        if (message.isNotEmpty()) Text(message)
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Install the module first") },
            text = { Text("Export $ZIP, install it in KernelSU or Magisk, then reboot.") },
            confirmButton = {
                TextButton(onClick = {
                    message = exportZip(context)
                    showDialog = false
                }) { Text("Export") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Later") } },
        )
    }
}
