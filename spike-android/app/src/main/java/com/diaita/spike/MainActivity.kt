package com.diaita.spike

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.health.connect.client.HealthConnectClient
import androidx.lifecycle.viewmodel.compose.viewModel
import com.diaita.spike.peso.HealthConnectPesajes
import com.diaita.spike.peso.PesoRepository
import com.diaita.spike.peso.PesoScreen
import com.diaita.spike.peso.PesoViewModel
import com.diaita.spike.ui.theme.DiaitaSpikeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = PesoRepository(abrirHealthConnect())
        setContent {
            DiaitaSpikeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PesoScreen(
                        viewModel = viewModel(factory = PesoViewModel.factory(repository)),
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    // getOrCreate tira una excepción si Health Connect falta o pide actualizarse: antes se mira el estado.
    private fun abrirHealthConnect(): HealthConnectPesajes? =
        if (HealthConnectClient.getSdkStatus(this) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectPesajes(HealthConnectClient.getOrCreate(this))
        } else {
            null
        }
}
