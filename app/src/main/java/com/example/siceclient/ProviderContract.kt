package com.example.siceclient

import android.net.Uri

object ProviderContract {
    const val AUTHORITY = "com.example.siceboy.provider"

    val CARGA_URI: Uri = Uri.parse("content://$AUTHORITY/carga")
    val KARDEX_URI: Uri = Uri.parse("content://$AUTHORITY/kardex")

    object CargaCols {
        const val ID = "id"
        const val SEM = "sem"
        const val CLAVE = "clave"
        const val MATERIA = "materia"
        const val DOCENTE = "docente"
        const val CREDITOS = "creditos"
        const val LUNES = "lunes"
        const val MARTES = "martes"
        const val MIERCOLES = "miercoles"
        const val JUEVES = "jueves"
        const val VIERNES = "viernes"
        const val SABADO = "sabado"
    }

    object KardexCols {
        const val ID = "id"
        const val CLAVE = "clave"
        const val MATERIA = "materia"
        const val CALIFICACION = "calificacion"
        const val ACREDITACION = "acreditacion"
        const val SEMESTRE = "semestre"
    }
}