package com.example.agm.stepup

/** What we know about the thing the member is trying to do. */
data class Event(
    val amountCents: Long = 0,
    val newDevice: Boolean = false,
    val kmFromLastSession: Int = 0,
    val hourLocal: Int = 12,
    val failedAttemptsToday: Int = 0,
)

/**
 * Plain rules so you can read exactly when a face check fires. Replace the numbers with what your
 * own risk team sees; these are a sensible-looking starting point, not data.
 */
object RiskRules {
    private const val BIG_AMOUNT_CENTS = 50_000L
    private const val FAR_AWAY_KM = 500

    fun needsFace(e: Event): Boolean = reasons(e).isNotEmpty()

    fun reasons(e: Event): List<String> = buildList {
        if (e.amountCents >= BIG_AMOUNT_CENTS) add("large amount")
        if (e.newDevice) add("new device")
        if (e.kmFromLastSession >= FAR_AWAY_KM) add("far from last session")
        if (e.hourLocal in 0..4) add("unusual hour")
        if (e.failedAttemptsToday >= Policy.MAX_FAILS) add("repeated failures")
    }
}
