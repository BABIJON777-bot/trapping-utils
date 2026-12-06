package bar__3.trappingutils.client.counter

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

enum class HudPosition(private val translationKey: String) {
    TOP_LEFT("hud_position.trapping-utils.top_left"),
    TOP_RIGHT("hud_position.trapping-utils.top_right"),
    BOTTOM_LEFT("hud_position.trapping-utils.bottom_left"),
    BOTTOM_RIGHT("hud_position.trapping-utils.bottom_right"),
    BOSSBAR("hud_position.trapping-utils.bossbar"),
    ABOVE_XP("hud_position.trapping-utils.above_xp");

    val displayName: Component
        get() = Component.translatable(translationKey)

    fun x(mc: Minecraft, contentWidth: Int): Int {
        val width = mc.window.guiScaledWidth
        return when (this) {
            TOP_LEFT, BOTTOM_LEFT -> 10
            TOP_RIGHT, BOTTOM_RIGHT -> width - 10 - contentWidth
            BOSSBAR, ABOVE_XP -> width / 2 - contentWidth / 2
        }
    }

    fun y(mc: Minecraft): Int {
        val height = mc.window.guiScaledHeight
        return when (this) {
            TOP_LEFT, TOP_RIGHT -> 10
            BOTTOM_LEFT, BOTTOM_RIGHT -> height - 35
            BOSSBAR -> 14
            ABOVE_XP -> height - 49
        }
    }

    fun next(): HudPosition = entries[(ordinal + 1) % entries.size]
}
