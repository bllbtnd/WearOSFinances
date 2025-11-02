package com.ballabotond.wearosfinances.data.model

data class Currency(
    val code: String,
    val symbol: String,
    val name: String
) {
    companion object {
        val currencies = listOf(
            Currency("USD", "$", "US Dollar"),
            Currency("EUR", "€", "Euro"),
            Currency("GBP", "£", "British Pound"),
            Currency("JPY", "¥", "Japanese Yen"),
            Currency("CHF", "CHF", "Swiss Franc"),
            Currency("CAD", "C$", "Canadian Dollar"),
            Currency("AUD", "A$", "Australian Dollar"),
            Currency("NZD", "NZ$", "New Zealand Dollar"),
            Currency("CNY", "¥", "Chinese Yuan"),
            Currency("INR", "₹", "Indian Rupee"),
            Currency("HUF", "Ft", "Hungarian Forint"),
            Currency("PLN", "zł", "Polish Zloty"),
            Currency("CZK", "Kč", "Czech Koruna"),
            Currency("RON", "lei", "Romanian Leu"),
            Currency("BGN", "лв", "Bulgarian Lev"),
            Currency("HRK", "kn", "Croatian Kuna"),
            Currency("RUB", "₽", "Russian Ruble"),
            Currency("UAH", "₴", "Ukrainian Hryvnia"),
            Currency("TRY", "₺", "Turkish Lira"),
            Currency("SEK", "kr", "Swedish Krona"),
            Currency("NOK", "kr", "Norwegian Krone"),
            Currency("DKK", "kr", "Danish Krone"),
            Currency("ISK", "kr", "Icelandic Króna"),
            Currency("BRL", "R$", "Brazilian Real"),
            Currency("MXN", "Mex$", "Mexican Peso"),
            Currency("ARS", "$", "Argentine Peso"),
            Currency("CLP", "$", "Chilean Peso"),
            Currency("ZAR", "R", "South African Rand"),
            Currency("KRW", "₩", "South Korean Won"),
            Currency("SGD", "S$", "Singapore Dollar"),
            Currency("HKD", "HK$", "Hong Kong Dollar"),
            Currency("THB", "฿", "Thai Baht"),
            Currency("MYR", "RM", "Malaysian Ringgit"),
            Currency("IDR", "Rp", "Indonesian Rupiah"),
            Currency("PHP", "₱", "Philippine Peso"),
            Currency("VND", "₫", "Vietnamese Dong"),
            Currency("ILS", "₪", "Israeli Shekel"),
            Currency("SAR", "﷼", "Saudi Riyal"),
            Currency("AED", "د.إ", "UAE Dirham"),
            Currency("EGP", "E£", "Egyptian Pound")
        )
        
        fun findByCode(code: String): Currency {
            return currencies.find { it.code == code } ?: currencies[0]
        }
    }
}
