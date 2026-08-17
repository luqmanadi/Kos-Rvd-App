package com.kosrvd.app.core.presentation.utils

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

object RupiahFormatter {
    private val symbols = DecimalFormatSymbols(INDONESIAN_LOCALE).apply {
        groupingSeparator = '.'
    }
    private val formatter = DecimalFormat("#,###", symbols)

    // Fungsi 1: Ubah angka murni (String/Long) jadi format Rupiah
    fun format(input: String): String {
        if (input.isEmpty()) return ""
        val parsed = input.filter { it.isDigit() }.toLongOrNull() ?: 0L
        if (parsed == 0L) return "" // Opsional: tampilkan kosong jika 0
        return formatter.format(parsed)
    }

    // Fungsi 2: Ubah format Rupiah jadi angka murni string ("Rp 1.000" -> "1000")
    fun parseToRaw(input: String): String {
        return input.filter { it.isDigit() }
    }
}

object RupiahInputTransformation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val rawText = RupiahFormatter.parseToRaw(asCharSequence().toString())

        if (rawText.isEmpty()) {
            replace(0, length, "")
            return
        }

        val formattedText = RupiahFormatter.format(rawText)
        replace(0, length, formattedText)
    }
}