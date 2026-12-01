package com.example.myciclo.ui.views

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.myciclo.recordatorio.RecordatorioPrefs
import com.example.myciclo.recordatorio.RecordatorioScheduler
import com.example.myciclo.utils.RecordatorioUtils

@Composable
fun RecordatorioDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { RecordatorioPrefs(context) }

    var activo by remember { mutableStateOf(prefs.activo) }
    var hora by remember { mutableStateOf(prefs.hora) }
    var minuto by remember { mutableStateOf(prefs.minuto) }
    var permisoDenegado by remember { mutableStateOf(false) }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoDenegado = !concedido
    }

    fun tienePermiso(): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recordatorio diario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Avisarme todos los días")
                    Switch(
                        checked = activo,
                        onCheckedChange = { nuevo ->
                            activo = nuevo
                            if (nuevo && Build.VERSION.SDK_INT >= 33 && !tienePermiso()) {
                                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                }

                Text(
                    text = "Hora del aviso: ${RecordatorioUtils.formatearHora(hora, minuto)}",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Hora", modifier = Modifier.weight(1f))
                    TextButton(onClick = { hora = (hora + 23) % 24 }) { Text("−") }
                    TextButton(onClick = { hora = (hora + 1) % 24 }) { Text("+") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Minutos", modifier = Modifier.weight(1f))
                    TextButton(onClick = { minuto = (minuto + 55) % 60 }) { Text("−") }
                    TextButton(onClick = { minuto = (minuto + 5) % 60 }) { Text("+") }
                }

                if (permisoDenegado) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sin el permiso de notificaciones no se mostrará el aviso. " +
                            "Puedes activarlo en Ajustes > Aplicaciones > MyCiclo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                prefs.activo = activo
                prefs.hora = hora
                prefs.minuto = minuto
                if (activo) {
                    RecordatorioScheduler.programar(context, hora, minuto)
                } else {
                    RecordatorioScheduler.cancelar(context)
                }
                onDismiss()
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
