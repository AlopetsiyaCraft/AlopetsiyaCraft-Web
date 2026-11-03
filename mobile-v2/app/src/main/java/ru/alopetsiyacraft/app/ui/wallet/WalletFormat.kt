package ru.alopetsiyacraft.app.ui.wallet

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val RU = Locale.forLanguageTag("ru-RU")
private val RU_INT = NumberFormat.getIntegerInstance(RU)
private val WALLET_DATE = DateTimeFormatter.ofPattern("dd.MM, HH:mm")

/** Same grouping as `Number.prototype.toLocaleString("ru-RU")` on the site. */
fun formatWalletAmount(value: Long): String = RU_INT.format(value)

/** The site prints ledger dates in Europe/Moscow as `dd.MM, HH:mm`. */
fun formatWalletDate(value: String): String {
    if (value.isBlank()) return ""
    return runCatching {
        WALLET_DATE.format(Instant.parse(value).atZone(ZoneId.of("Europe/Moscow")))
    }.getOrDefault(value)
}
