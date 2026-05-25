package com.cdsar.alarmclock.ui.component

import android.app.Activity
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RingtoneRow(
    ringtoneUri: String,
    onRingtoneChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()
    var previewJob by remember { mutableStateOf<Job?>(null) }

    val ringtoneName = remember(ringtoneUri) {
        if (ringtoneUri.isEmpty()) "Default alarm"
        else runCatching {
            RingtoneManager.getRingtone(context, Uri.parse(ringtoneUri))?.getTitle(context)
        }.getOrNull() ?: "Custom"
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = result.data
                ?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            onRingtoneChanged(uri?.toString() ?: "")
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Text(
            text  = ringtoneName,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = {
                previewJob?.cancel()
                previewJob = scope.launch {
                    val uri = if (ringtoneUri.isEmpty())
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    else Uri.parse(ringtoneUri)
                    val ringtone = RingtoneManager.getRingtone(context, uri)
                    ringtone?.play()
                    delay(2_000)
                    ringtone?.stop()
                }
            }) {
                Text("Preview")
            }
            FilledTonalButton(onClick = {
                val intent = android.content.Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                    if (ringtoneUri.isNotEmpty()) {
                        putExtra(
                            RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                            Uri.parse(ringtoneUri),
                        )
                    }
                }
                launcher.launch(intent)
            }) {
                Text("Change")
            }
        }
    }
}
