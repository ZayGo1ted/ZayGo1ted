package com.example.util

object NumberToFrenchWords {
    private val ones = arrayOf("", "Un", "Deux", "Trois", "Quatre", "Cinq", "Six", "Sept", "Huit", "Neuf")
    private val teens = arrayOf("Dix", "Onze", "Douze", "Treize", "Quatorze", "Quinze", "Seize", "Dix-sept", "Dix-huit", "Dix-neuf")
    private val tens = arrayOf("", "Dix", "Vingt", "Trente", "Quarante", "Cinquante", "Soixante", "Soixante-dix", "Quatre-vingt", "Quatre-vingt-dix")
    
    fun convert(number: Long): String {
        if (number == 0L) return "Zéro"
        return convertRecursive(number).trim().replace(Regex(" +"), " ")
    }
    
    private fun convertRecursive(n: Long): String {
        if (n < 10) return ones[n.toInt()]
        if (n in 10..19) return teens[(n - 10).toInt()]
        if (n < 100) {
            val ten = (n / 10).toInt()
            val rest = (n % 10).toInt()
            if (ten == 7 || ten == 9) {
               return tens[ten - 1] + "-" + convertRecursive((rest + 10).toLong())
            }
            return tens[ten] + if (rest > 0) (if (rest == 1 && ten != 8) " et " else "-") + ones[rest] else ""
        }
        if (n < 1000) {
            val hundred = (n / 100).toInt()
            val rest = n % 100
            var word = ""
            if (hundred > 0) {
                word = (if (hundred == 1) "" else ones[hundred] + " ") + "Cent" + (if (hundred > 1 && rest == 0L) "s" else "")
            }
            return word + if (rest > 0L) " " + convertRecursive(rest) else ""
        }
        if (n < 1000000) {
            val thousand = (n / 1000)
            val rest = n % 1000
            var word = ""
            if (thousand > 0L) {
                word = (if (thousand == 1L) "" else convertRecursive(thousand) + " ") + "Mille"
            }
            return word + if (rest > 0L) " " + convertRecursive(rest) else ""
        }
        return n.toString() // Fallback
    }
}
