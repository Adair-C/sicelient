package com.example.siceclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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

@Composable
fun ClientScreen() {
    val context = LocalContext.current
    var output by remember { mutableStateOf("Resultado...\n") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Cliente de prueba para ContentProvider",
            style = MaterialTheme.typography.titleLarge
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                output = consultarCarga(context)
            }) {
                Text("Query Carga")
            }

            Button(onClick = {
                output = consultarKardex(context)
            }) {
                Text("Query Kardex")
            }
        }

        Text(
            text = output,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun consultarCarga(context: android.content.Context): String {
    return try {
        val cursor = context.contentResolver.query(
            ProviderContract.CARGA_URI,
            null,
            null,
            null,
            "materia ASC"
        ) ?: return "No se pudo obtener cursor de carga"

        cursor.use {
            if (it.count == 0) return "No hay datos de carga académica"

            val sb = StringBuilder("CARGA ACADÉMICA\n\n")
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(ProviderContract.CargaCols.ID))
                val clave = it.getString(it.getColumnIndexOrThrow(ProviderContract.CargaCols.CLAVE))
                val materia = it.getString(it.getColumnIndexOrThrow(ProviderContract.CargaCols.MATERIA))
                val docente = it.getString(it.getColumnIndexOrThrow(ProviderContract.CargaCols.DOCENTE))
                val creditos = it.getInt(it.getColumnIndexOrThrow(ProviderContract.CargaCols.CREDITOS))

                sb.append("ID=$id | $clave | $materia | $docente | créditos=$creditos\n")
            }
            sb.toString()
        }
    } catch (e: SecurityException) {
        "Sin permiso de lectura: ${e.message}"
    } catch (e: Exception) {
        "Error consultando carga: ${e.message}"
    }
}

private fun consultarKardex(context: android.content.Context): String {
    return try {
        val cursor = context.contentResolver.query(
            ProviderContract.KARDEX_URI,
            null,
            null,
            null,
            "semestre ASC"
        ) ?: return "No se pudo obtener cursor de kardex"

        cursor.use {
            if (it.count == 0) return "No hay datos de kardex"

            val sb = StringBuilder("KARDEX\n\n")
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(ProviderContract.KardexCols.ID))
                val clave = it.getString(it.getColumnIndexOrThrow(ProviderContract.KardexCols.CLAVE))
                val materia = it.getString(it.getColumnIndexOrThrow(ProviderContract.KardexCols.MATERIA))
                val calificacion = it.getInt(it.getColumnIndexOrThrow(ProviderContract.KardexCols.CALIFICACION))
                val acreditacion = it.getString(it.getColumnIndexOrThrow(ProviderContract.KardexCols.ACREDITACION))
                val semestre = it.getInt(it.getColumnIndexOrThrow(ProviderContract.KardexCols.SEMESTRE))

                sb.append("ID=$id | $clave | $materia | calif=$calificacion | $acreditacion | sem=$semestre\n")
            }
            sb.toString()
        }
    } catch (e: SecurityException) {
        "Sin permiso de lectura: ${e.message}"
    } catch (e: Exception) {
        "Error consultando kardex: ${e.message}"
    }
}