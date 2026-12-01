package com.example.tomaspalmacartelera

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Datos de una película de la cartelera.
 *
 * Es Parcelable (@Parcelize genera el código automáticamente) para poder
 * enviarla de MainActivity a DetailActivity dentro de un Intent.
 */
@Parcelize
data class Movie(
    val title: String,        // título que se muestra bajo el cartel
    val cover: String,        // URL de la imagen del cartel
    val description: String   // texto que se muestra en la pantalla de detalle
) : Parcelable
