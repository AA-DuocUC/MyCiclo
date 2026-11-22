package com.example.myciclo.ui.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myciclo.ui.viewmodel.AppViewModelProvider
import com.example.myciclo.ui.viewmodel.DiarioViewModel
import com.example.myciclo.ui.viewmodel.EducacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    diarioViewModel: DiarioViewModel,
    onCerrarSesion: () -> Unit,
    onAbrirBitacora: () -> Unit = {},
    esInvitado: Boolean = false
) {
    var pestanaSeleccionada by remember { mutableIntStateOf(0) }
    var mostrarRecordatorio by remember { mutableStateOf(false) }
    val educacionViewModel: EducacionViewModel = viewModel(factory = AppViewModelProvider.Factory)

    if (mostrarRecordatorio) {
        RecordatorioDialog(onDismiss = { mostrarRecordatorio = false })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esInvitado) "MyCiclo (Invitado)" else "MyCiclo") },
                actions = {
                    IconButton(onClick = { mostrarRecordatorio = true }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Configurar recordatorio diario"
                        )
                    }
                    IconButton(onClick = onAbrirBitacora) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Abrir Bitácora (calendario)"
                        )
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = if (esInvitado) "Salir del modo offline" else "Cerrar Sesión"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Diario") },
                    label = { Text("Ovulación / Diario") }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Educación") },
                    label = { Text("Módulo Educativo") }
                )
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            if (esInvitado) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Modo offline: tus registros se guardan solo en este dispositivo y no están asociados a una cuenta.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                when (pestanaSeleccionada) {
                    0 -> DiarioScreen(viewModel = diarioViewModel)
                    1 -> EducacionScreen(viewModel = educacionViewModel)
                }
            }
        }
    }
}
