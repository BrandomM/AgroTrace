package com.agrotrace.app.utils

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun View.snack(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, message, duration).show()
}

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Activity.hideKeyboard() {
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
}

/** Formatea una fecha ISO a formato legible en español.
 *  Usa Locale.ROOT para el parseo (garantiza dígitos ASCII en cualquier dispositivo)
 *  y Locale.getDefault() solo para la presentación final. */
fun String.toReadableDate(): String {
    return try {
        // Eliminar fracción de segundos y zona horaria antes de parsear
        val clean = this.substringBefore(".").substringBefore("Z").substringBefore("+")
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT)
        val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val date = isoFormat.parse(clean) ?: return this
        displayFormat.format(date)
    } catch (e: Exception) {
        this
    }
}

/** Retorna la fecha actual en formato ISO para enviar al backend.
 *  Usa Locale.ROOT para garantizar dígitos ASCII. */
fun Date.toIsoString(): String {
    return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT).format(this)
}
