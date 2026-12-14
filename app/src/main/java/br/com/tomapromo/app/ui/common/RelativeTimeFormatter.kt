package br.com.tomapromo.app.ui.common

import java.time.Duration
import java.time.Instant

private const val MINUTE = 60L
private const val HOUR = 60L * MINUTE
private const val DAY = 24L * HOUR

/**
 * Renders a publication instant as a short pt-BR relative label ("Agora", "Há 5 minutos",
 * "Há 3 horas", "Há 2 dias"). Falls back to a static label for older or missing values.
 */
fun formatRelativeTime(
    postedAt: Instant?,
    now: Instant = Instant.now(),
): String {
    if (postedAt == null) return "Data desconhecida"

    val elapsed = Duration.between(postedAt, now).seconds

    return when {
        elapsed < MINUTE -> "Agora"
        elapsed < HOUR -> "Há ${elapsed / MINUTE} min"
        elapsed < DAY -> "Há ${elapsed / HOUR} ${if (elapsed / HOUR == 1L) "hora" else "horas"}"
        elapsed < 30 * DAY -> "Há ${elapsed / DAY} ${if (elapsed / DAY == 1L) "dia" else "dias"}"
        else -> "Há mais de um mês"
    }
}
