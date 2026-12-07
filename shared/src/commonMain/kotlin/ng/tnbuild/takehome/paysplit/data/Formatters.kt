package ng.tnbuild.takehome.paysplit.data

private const val NAIRA = "\u20A6"

/** Formats an amount in kobo (the API's unit) as Naira, e.g. 85000000 -> ₦850,000.00. */
fun formatNaira(kobo: Long?): String {
    val amount = kobo ?: 0L
    val negative = amount < 0
    val absolute = if (negative) -amount else amount
    val naira = absolute / 100
    val koboPart = (absolute % 100).toInt()
    val grouped =
        naira
            .toString()
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
    val sign = if (negative) "-" else ""
    return "$sign$NAIRA$grouped.${koboPart.toString().padStart(2, '0')}"
}

/** Formats an amount in kobo without decimals, for compact chart labels. */
fun formatNairaCompact(kobo: Long?): String {
    val amount = kobo ?: 0L
    val naira = amount / 100
    val grouped =
        naira
            .toString()
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
    return "$NAIRA$grouped"
}

fun Int?.orZero(): Int = this ?: 0

fun Double?.orZero(): Double = this ?: 0.0
