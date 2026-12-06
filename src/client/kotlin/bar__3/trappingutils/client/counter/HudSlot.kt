package bar__3.trappingutils.client.counter

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

data class HudSlot(
    val stack: ItemStack,
    val label: Component,
    val topLabel: String?,
    val topColor: Int,
)
