package com.example.util

/**
 * Formats Western digits to Urdu/Eastern Arabic digits (۰۱۲۳۴۵۶۷۸۹) when enabled by Settings.
 */
object UrduNumeralFormatter {

    private val URDU_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun format(number: Int, useUrduNumerals: Boolean): String =
        format(number.toString(), useUrduNumerals)

    fun format(text: String, useUrduNumerals: Boolean): String {
        if (!useUrduNumerals) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(URDU_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatInText(text: String, useUrduNumerals: Boolean): String =
        format(text, useUrduNumerals)
}
