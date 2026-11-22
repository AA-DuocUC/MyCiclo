package com.example.myciclo.ui.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myciclo.data.room.FaqEntity
import com.example.myciclo.data.room.GuiaEntity
import com.example.myciclo.ui.viewmodel.EducacionViewModel

@Composable
fun EducacionScreen(viewModel: EducacionViewModel) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Guías y preguntas frecuentes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (estado.cargando) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 12.dp))
                    Text("Actualizando contenido…")
                }
            }
        }

        if (estado.sinConexion) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (estado.guias.isEmpty())
                                "No se pudo conectar con el servidor y todavía no hay contenido descargado."
                            else
                                "Sin conexión con el servidor: mostrando el contenido guardado en la app.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = { viewModel.sincronizar() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }

        if (estado.guias.isNotEmpty()) {
            item {
                Text(
                    text = "Guías",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(estado.guias, key = { "guia-${it.id}" }) { guia ->
                GuiaCard(guia)
            }
        }

        if (estado.faqs.isNotEmpty()) {
            item {
                Text(
                    text = "Preguntas frecuentes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(estado.faqs, key = { "faq-${it.id}" }) { faq ->
                FaqCard(faq)
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "EVA es una herramienta de autoconocimiento y educación. No es un método anticonceptivo " +
                    "ni reemplaza la evaluación de un profesional de la salud.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GuiaCard(guia: GuiaEntity) {
    var expandida by rememberSaveable(guia.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandida = !expandida },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = guia.categoria.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = guia.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (expandida) guia.contenido else guia.resumen,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = if (expandida) "Ver menos" else "Ver más",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun FaqCard(faq: FaqEntity) {
    var expandida by rememberSaveable(faq.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandida = !expandida }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = faq.pregunta,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (expandida) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = faq.respuesta, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
