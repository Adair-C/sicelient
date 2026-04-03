package com.example.siceclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ClientScreen()
                }
            }
        }
    }
}

data class CargaItem(
    val id: Int,
    val clave: String,
    val materia: String,
    val docente: String,
    val creditos: Int
)

data class KardexItem(
    val id: Int,
    val clave: String,
    val materia: String,
    val calificacion: Int,
    val acreditacion: String,
    val semestre: Int
)

enum class ResultadoTipo {
    NINGUNO, CARGA, KARDEX
}

@Composable
fun ClientScreen() {
    val context = LocalContext.current

    var tipoResultado by remember { mutableStateOf(ResultadoTipo.NINGUNO) }
    var mensaje by remember { mutableStateOf("Selecciona una consulta") }
    var cargaItems by remember { mutableStateOf(emptyList<CargaItem>()) }
    var kardexItems by remember { mutableStateOf(emptyList<KardexItem>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Cliente de prueba para ContentProvider",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val resultado = consultarCarga(context)
                tipoResultado = ResultadoTipo.CARGA
                cargaItems = resultado
                kardexItems = emptyList()
                mensaje = if (resultado.isEmpty()) "No hay datos de carga académica" else ""
            }) {
                Text("Query Carga")
            }

            Button(onClick = {
                val resultado = consultarKardex(context)
                tipoResultado = ResultadoTipo.KARDEX
                kardexItems = resultado
                cargaItems = emptyList()
                mensaje = if (resultado.isEmpty()) "No hay datos de kardex" else ""
            }) {
                Text("Query Kardex")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (tipoResultado) {
            ResultadoTipo.NINGUNO -> {
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            ResultadoTipo.CARGA -> {
                Text(
                    text = "CARGA ACADÉMICA",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (cargaItems.isEmpty()) {
                    Text(text = mensaje)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(cargaItems) { item ->
                            CargaCard(item)
                        }
                    }
                }
            }

            ResultadoTipo.KARDEX -> {
                Text(
                    text = "KARDEX",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (kardexItems.isEmpty()) {
                    Text(text = mensaje)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(kardexItems) { item ->
                            KardexCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CargaCard(item: CargaItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = item.materia,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.clave,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Docente: ${item.docente}")
            Text(text = "Créditos: ${item.creditos}")
            Text(text = "ID: ${item.id}")
        }
    }
}

@Composable
fun KardexCard(item: KardexItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = item.materia,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.clave,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Calificación: ${item.calificacion}")
            Text(text = "Acreditación: ${item.acreditacion}")
            Text(text = "Semestre: ${item.semestre}")
            Text(text = "ID: ${item.id}")
        }
    }
}

private fun consultarCarga(context: android.content.Context): List<CargaItem> {
    return try {
        val cursor = context.contentResolver.query(
            ProviderContract.CARGA_URI,
            null,
            null,
            null,
            "materia ASC"
        ) ?: return emptyList()

        val resultados = mutableListOf<CargaItem>()

        cursor.use {
            while (it.moveToNext()) {
                resultados.add(
                    CargaItem(
                        id = it.getInt(it.getColumnIndexOrThrow(ProviderContract.CargaCols.ID)),
                        clave = it.getString(it.getColumnIndexOrThrow(ProviderContract.CargaCols.CLAVE)),
                        materia = it.getString(it.getColumnIndexOrThrow(ProviderContract.CargaCols.MATERIA)),
                        docente = it.getString(it.getColumnIndexOrThrow(ProviderContract.CargaCols.DOCENTE)),
                        creditos = it.getInt(it.getColumnIndexOrThrow(ProviderContract.CargaCols.CREDITOS))
                    )
                )
            }
        }

        resultados
    } catch (e: Exception) {
        emptyList()
    }
}

private fun consultarKardex(context: android.content.Context): List<KardexItem> {
    return try {
        val cursor = context.contentResolver.query(
            ProviderContract.KARDEX_URI,
            null,
            null,
            null,
            "semestre ASC"
        ) ?: return emptyList()

        val resultados = mutableListOf<KardexItem>()

        cursor.use {
            while (it.moveToNext()) {
                resultados.add(
                    KardexItem(
                        id = it.getInt(it.getColumnIndexOrThrow(ProviderContract.KardexCols.ID)),
                        clave = it.getString(it.getColumnIndexOrThrow(ProviderContract.KardexCols.CLAVE)),
                        materia = it.getString(it.getColumnIndexOrThrow(ProviderContract.KardexCols.MATERIA)),
                        calificacion = it.getInt(it.getColumnIndexOrThrow(ProviderContract.KardexCols.CALIFICACION)),
                        acreditacion = it.getString(it.getColumnIndexOrThrow(ProviderContract.KardexCols.ACREDITACION)),
                        semestre = it.getInt(it.getColumnIndexOrThrow(ProviderContract.KardexCols.SEMESTRE))
                    )
                )
            }
        }

        resultados
    } catch (e: Exception) {
        emptyList()
    }
}