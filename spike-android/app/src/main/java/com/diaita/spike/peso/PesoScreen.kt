package com.diaita.spike.peso

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ES_AR = Locale.forLanguageTag("es-AR")
private val FORMATO_MOMENTO = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss", ES_AR)

// Abre Health Connect en Play Store; `url` lo lleva a su configuración inicial al instalarlo.
private const val HEALTH_CONNECT_EN_PLAY_STORE =
    "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"

@Composable
fun PesoScreen(viewModel: PesoViewModel, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pedirPermisos = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract(),
    ) { viewModel.actualizar() }

    // Al volver de Health Connect o de la app de la balanza, relee todo.
    LifecycleResumeEffect(Unit) {
        viewModel.actualizar()
        onPauseOrDispose { }
    }

    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Peso", style = MaterialTheme.typography.headlineMedium)
        EstadoBalanzaSection(
            estado = uiState.estadoBalanza,
            onConectar = { pedirPermisos.launch(HealthConnectPesajes.PERMISOS) },
        )
        uiState.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
        CargaManual(onGuardar = viewModel::cargarManual)
        HorizontalDivider()
        ListaPesajes(uiState.pesajes)
    }
}

@Composable
private fun EstadoBalanzaSection(estado: EstadoBalanza?, onConectar: () -> Unit) {
    val context = LocalContext.current
    when (estado) {
        null -> Text("Cargando…")
        EstadoBalanza.NO_INSTALADA -> Column {
            Text("Para leer tu balanza hace falta Health Connect.")
            Button(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(HEALTH_CONNECT_EN_PLAY_STORE)))
            }) { Text("Instalar Health Connect") }
        }
        EstadoBalanza.SIN_PERMISO -> Column {
            Text("Solo leemos tu peso y tu grasa, para calcular tu gasto.")
            Button(onClick = onConectar) { Text("Conectar la balanza") }
        }
        EstadoBalanza.CONECTADA -> Text("Balanza conectada por Health Connect")
    }
}

@Composable
private fun CargaManual(onGuardar: (Double) -> Unit) {
    var texto by rememberSaveable { mutableStateOf("") }
    val pesoKg = parsearPesoKg(texto)
    val mostrarError = texto.isNotBlank() && pesoKg == null

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Peso (kg)") },
            isError = mostrarError,
            supportingText = { if (mostrarError) Text("Entre 30 y 300 kg") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        Button(
            enabled = pesoKg != null,
            onClick = {
                pesoKg?.let(onGuardar)
                texto = ""
            },
        ) { Text("Guardar") }
    }
}

@Composable
private fun ListaPesajes(pesajes: List<Pesaje>) {
    val grasasUnidas = pesajes.count { it.grasaPct != null }
    Text("${pesajes.size} pesajes, $grasasUnidas con grasa", style = MaterialTheme.typography.labelLarge)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(pesajes) { FilaPesaje(it) }
    }
}

@Composable
private fun FilaPesaje(pesaje: Pesaje) {
    val momento = pesaje.momento.atZone(ZoneId.systemDefault()).format(FORMATO_MOMENTO)
    val grasa = pesaje.grasaPct?.let { " · %.1f %% grasa".format(ES_AR, it) }.orEmpty()
    val origen = when (pesaje.origen) {
        Origen.MANUAL -> "Manual"
        Origen.BALANZA -> "Balanza (${pesaje.app})"
    }
    Column(Modifier.fillMaxWidth()) {
        Text("%.1f kg".format(ES_AR, pesaje.pesoKg) + grasa, style = MaterialTheme.typography.titleMedium)
        Text("$momento · $origen", style = MaterialTheme.typography.bodySmall)
    }
}
