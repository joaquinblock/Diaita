package com.diaita.spike

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.diaita.spike.ui.theme.DiaitaSpikeTheme

/** La explicación de para qué se usan los datos; Health Connect la abre desde su diálogo de permisos. */
class PrivacidadActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DiaitaSpikeTheme {
                Column(Modifier.padding(24.dp)) {
                    Text("Privacidad", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Diaita lee tu peso y tu grasa corporal de Health Connect para calcular " +
                            "tu gasto. Los datos quedan en tu celular y no se mandan a ningún lado.",
                    )
                }
            }
        }
    }
}
