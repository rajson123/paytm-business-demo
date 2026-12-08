package com.demo.merchantdashboard.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Formatters {

    fun formatIndianCurrency(amount: Double, withSpace: Boolean = true): String {
        val symbols = DecimalFormatSymbols(Locale.ENGLISH)
        val hasDecimals = kotlin.math.abs(amount - amount.toLong()) > 0.001
        val integerPart = amount.toLong()
        val formattedInt = formatIndianInteger(integerPart)
        val prefix = if (withSpace) "₹ " else "₹"
        return if (hasDecimals) {
            val dec = String.format(Locale.US, "%.2f", amount).substringAfter(".")
            "$prefix$formattedInt.$dec"
        } else {
            "$prefix$formattedInt"
        }
    }

    fun formatIndianCurrencyAlwaysDecimals(amount: Double, withSpace: Boolean = true): String {
        val formatted = String.format(Locale.US, "%.2f", amount)
        val parts = formatted.split(".")
        val intPart = formatIndianInteger(parts[0].toLongOrNull() ?: 0L)
        val prefix = if (withSpace) "₹ " else "₹"
        return "$prefix$intPart.${parts[1]}"
    }

    fun splitCurrencyParts(amount: Double): Pair<String, String> {
        val formatted = String.format(Locale.US, "%.2f", amount)
        val parts = formatted.split(".")
        val intPart = formatIndianInteger(parts[0].toLongOrNull() ?: 0L)
        return Pair(intPart, ".${parts[1]}")
    }

    private fun formatIndianInteger(value: Long): String {
        val s = kotlin.math.abs(value).toString()
        if (s.length <= 3) return if (value < 0) "-$s" else s
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val groups = mutableListOf<String>()
        while (rest.length > 2) {
            groups.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) groups.add(0, rest)
        val res = groups.joinToString(",") + "," + last3
        return if (value < 0) "-$res" else res
    }

    fun initialsFromName(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "DM"
        if (parts.size == 1) return parts[0].take(2).uppercase(Locale.ENGLISH)
        return (parts.first().first().toString() + parts.last().first().toString()).uppercase(Locale.ENGLISH)
    }

    fun amountToIndianWords(amount: Double): String {
        val formatted = String.format(Locale.US, "%.2f", amount)
        val parts = formatted.split(".")
        val rupees = parts[0].toLongOrNull() ?: 0L
        val paise = parts[1].toIntOrNull() ?: 0

        val rupeesWords = if (rupees == 0L) "Zero" else convertNumberToWords(rupees)
        return if (paise > 0) {
            val paiseWords = convertNumberToWords(paise.toLong())
            "Rupees $rupeesWords and $paiseWords Paise only"
        } else {
            "Rupees $rupeesWords only"
        }
    }

    private val ones = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private fun twoDigitWords(n: Int): String {
        return if (n < 20) ones[n]
        else {
            val t = tens[n / 10]
            val o = ones[n % 10]
            if (o.isEmpty()) t else "$t $o"
        }
    }

    private fun convertNumberToWords(num: Long): String {
        if (num == 0L) return "Zero"
        val sb = StringBuilder()
        var n = num
        val crore = (n / 10000000L).toInt()
        n %= 10000000L
        val lakh = (n / 100000L).toInt()
        n %= 100000L
        val thousand = (n / 1000L).toInt()
        n %= 1000L
        val hundred = (n / 100L).toInt()
        val remainder = (n % 100L).toInt()

        if (crore > 0) sb.append(convertNumberToWords(crore.toLong())).append(" Crore ")
        if (lakh > 0) sb.append(twoDigitWords(lakh)).append(" Lakh ")
        if (thousand > 0) sb.append(twoDigitWords(thousand)).append(" Thousand ")
        if (hundred > 0) sb.append(ones[hundred]).append(" Hundred ")
        if (remainder > 0) {
            if (sb.isNotEmpty()) sb.append("and ")
            sb.append(twoDigitWords(remainder))
        }
        return sb.toString().trim()
    }
}
