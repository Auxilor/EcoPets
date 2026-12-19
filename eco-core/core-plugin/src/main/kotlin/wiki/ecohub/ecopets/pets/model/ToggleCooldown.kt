package wiki.ecohub.ecopets.pets.model

/**
 * If a toggle at [now] comes within [cooldown] milliseconds of the [last] one. Toggling respawns or
 * removes the pet entity, so spam clicks are dropped.
 */
fun isToggleCoolingDown(last: Long?, now: Long, cooldown: Int): Boolean = last != null && now - last < cooldown
