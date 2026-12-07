package es.patio.basket.game.club

import es.patio.basket.game.model.World

data class IdlePayout(
    val euros: Long,
    val xp: Int,
    val awayMillis: Long,
)

object IdleIncome {
    const val STEP_MS: Long = 8_000L
    const val MAX_AWAY_MS: Long = 8L * 60L * 60L * 1000L
    const val DIALOG_AFTER_MS: Long = 20_000L

    fun perMinute(eurosPerTap: Long): Long = eurosPerTap * 60_000L / STEP_MS

    fun accrue(world: World, now: Long, dialogAfterMs: Long): Pair<World, IdlePayout?> {
        val last = world.lastActiveAtEpochMs
        if (last <= 0L) {
            return world.copy(lastActiveAtEpochMs = now) to null
        }
        val away = (now - last).coerceAtLeast(0L).coerceAtMost(MAX_AWAY_MS)
        val steps = away / STEP_MS
        if (steps <= 0L) {
            return world to null
        }
        val each = incomePerTap(world)
        val euros = each * steps
        val xp = steps.toInt()
        val next = world.copy(
            moneyEuros = world.moneyEuros + euros,
            progress = world.progress.copy(xp = world.progress.xp + xp),
            lastActiveAtEpochMs = now,
        )
        val payout = if (away >= dialogAfterMs) IdlePayout(euros, xp, away) else null
        return next to payout
    }
}
