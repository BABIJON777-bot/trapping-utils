package bar__3.trappingutils.client.counter

import bar__3.trappingutils.client.config.TrappingConfig
import bar__3.trappingutils.mixin.ArrowLifeAccessor
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.animal.golem.SnowGolem
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
import net.minecraft.world.entity.vehicle.minecart.Minecart
import net.minecraft.world.entity.vehicle.minecart.MinecartChest
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT
import net.minecraft.world.level.block.HopperBlock
import net.minecraft.world.level.block.PoweredRailBlock
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import kotlin.math.max

object CounterHud : HudElement {
    private const val SLOT_WIDTH = 45
    private const val COLOR_WHITE = -1
    private const val COLOR_WARNING = -48060
    private const val COLOR_POWERED = -16711936
    private const val COLOR_UNPOWERED = COLOR_WARNING
    private const val ARROW_DESPAWN_TICKS = 1200

    override fun extractRenderState(graphics: GuiGraphicsExtractor, delta: DeltaTracker) {
        val mc = Minecraft.getInstance()
        val level = mc.level ?: return
        val player = mc.player ?: return
        if (mc.gui.hud.isHidden() || player.isSpectator) {
            return
        }

        val target = mc.hitResult ?: return
        val slots = when (target.type) {
            HitResult.Type.BLOCK -> blockSlots(level, target as? BlockHitResult)
            HitResult.Type.ENTITY -> entitySlots(level, target as? EntityHitResult)
            else -> emptyList()
        }

        if (slots.isEmpty()) {
            return
        }
        renderSlots(graphics, mc, slots)
    }

    private fun blockSlots(level: ClientLevel, hit: BlockHitResult?): List<HudSlot> {
        if (hit == null) {
            return emptyList()
        }

        val pos = hit.blockPos
        val state = level.getBlockState(pos)
        val slots = mutableListOf<HudSlot>()

        if (state.block is HopperBlock) {
            slots += countEntityStacks(entitiesIn(level, AABB(pos)))
        }

        if (TrappingConfig.showRailPower && state.block is PoweredRailBlock) {
            val powered = state.getOptionalValue(PoweredRailBlock.POWERED).orElse(false)
            slots += HudSlot(
                stack = ItemStack(if (powered) Items.POWERED_RAIL else Items.RAIL),
                label = Component.translatable(
                    if (powered) "hud.trapping-utils.on" else "hud.trapping-utils.off"
                ),
                topLabel = null,
                topColor = if (powered) COLOR_POWERED else COLOR_UNPOWERED,
            )
        }

        if (TrappingConfig.showArrows) {
            val arrows = entitiesIn(level, AABB(pos).inflate(0.5)).filterIsInstance<AbstractArrow>()
            if (arrows.isNotEmpty()) {
                val timer = if (TrappingConfig.showArrowDespawn) arrowTimer(arrows.first()) else null
                slots += HudSlot(
                    stack = ItemStack(Items.ARROW),
                    label = Component.translatable("hud.trapping-utils.count", arrows.size),
                    topLabel = timer?.first,
                    topColor = timer?.second ?: 0,
                )
            }
        }

        if (TrappingConfig.showWindCharges) {
            val charges = entitiesIn(level, AABB(pos).inflate(1.0)).filterIsInstance<AbstractWindCharge>()
            if (charges.isNotEmpty()) {
                slots += HudSlot(
                    stack = ItemStack(Items.WIND_CHARGE),
                    label = Component.translatable("hud.trapping-utils.count", charges.size),
                    topLabel = null,
                    topColor = 0,
                )
            }
        }

        return slots
    }

    private fun entitySlots(level: ClientLevel, hit: EntityHitResult?): List<HudSlot> {
        val entity = hit?.entity ?: return emptyList()
        val slots = mutableListOf<HudSlot>()

        if (entity is AbstractMinecart || entity is SnowGolem || entity is ArmorStand) {
            slots += countEntityStacks(entitiesIn(level, AABB(entity.blockPosition())))
        }

        if (TrappingConfig.showArrows && entity is AbstractArrow) {
            val arrows = entitiesIn(level, AABB(entity.blockPosition()).inflate(0.5))
                .filterIsInstance<AbstractArrow>()
            if (arrows.isNotEmpty()) {
                val timer = if (TrappingConfig.showArrowDespawn) arrowTimer(entity) else null
                slots += HudSlot(
                    stack = ItemStack(Items.ARROW),
                    label = Component.translatable("hud.trapping-utils.count", arrows.size),
                    topLabel = timer?.first,
                    topColor = timer?.second ?: 0,
                )
            }
        }

        if (TrappingConfig.showWindCharges && entity is AbstractWindCharge) {
            val charges = entitiesIn(level, AABB(entity.blockPosition()).inflate(1.0))
                .filterIsInstance<AbstractWindCharge>()
            slots += HudSlot(
                stack = ItemStack(Items.WIND_CHARGE),
                label = Component.translatable("hud.trapping-utils.count", charges.size),
                topLabel = null,
                topColor = 0,
            )
        }

        return slots
    }

    private fun entitiesIn(level: ClientLevel, box: AABB): List<Entity> =
        level.getEntities(EntityTypeTest.forClass(Entity::class.java), box) { entity -> entity.isAlive }

    private fun countEntityStacks(entities: List<Entity>): List<HudSlot> {
        val counts = mutableListOf<ItemCount>()

        for (entity in entities) {
            if (!shouldShowEntity(entity)) {
                continue
            }

            val stack = entity.pickResult ?: continue
            if (stack.isEmpty) {
                continue
            }

            val existing = counts.firstOrNull { count -> ItemStack.isSameItemSameComponents(count.stack, stack) }
            if (existing == null) {
                counts += ItemCount(stack.copyWithCount(1), 1)
            } else {
                existing.amount++
            }
        }

        return counts.map { count ->
            HudSlot(
                count.stack,
                Component.translatable("hud.trapping-utils.count", count.amount),
                null,
                0,
            )
        }
    }

    private fun shouldShowEntity(entity: Entity): Boolean = when (entity) {
        is MinecartTNT -> TrappingConfig.showTnt
        is MinecartHopper -> TrappingConfig.showHopper
        is MinecartChest -> TrappingConfig.showChest
        is MinecartFurnace -> TrappingConfig.showFurnace
        is Minecart -> TrappingConfig.showEmpty
        is SnowGolem -> TrappingConfig.showSnowGolem
        is ArmorStand -> TrappingConfig.showArmorStand
        else -> false
    }

    private fun arrowTimer(arrow: AbstractArrow): Pair<String, Int> {
        val inGroundTime = (arrow as? ArrowLifeAccessor)?.tuInGroundTime() ?: 0
        val seconds = max(0, ARROW_DESPAWN_TICKS - inGroundTime) / 20
        return "${seconds}s" to if (seconds > 20) COLOR_WHITE else COLOR_WARNING
    }

    private fun renderSlots(graphics: GuiGraphicsExtractor, mc: Minecraft, slots: List<HudSlot>) {
        val position = TrappingConfig.hudPosition
        val contentWidth = slots.size * SLOT_WIDTH
        val y = position.y(mc)
        val rightAnchored = position == HudPosition.TOP_RIGHT || position == HudPosition.BOTTOM_RIGHT
        val startX = position.x(mc, contentWidth)

        for ((index, slot) in slots.withIndex()) {
            val x = if (rightAnchored) {
                mc.window.guiScaledWidth - 10 - (index + 1) * SLOT_WIDTH
            } else {
                startX + index * SLOT_WIDTH
            }

            graphics.item(slot.stack, x, y)

            val labelColor = if (slot.topColor != 0) slot.topColor else COLOR_WHITE
            graphics.text(mc.font, slot.label, x + 20, y + 5, labelColor, true)

            val topLabel = slot.topLabel
            if (topLabel != null) {
                graphics.text(mc.font, topLabel, x, y - 10, slot.topColor, true)
            }
        }
    }

    private data class ItemCount(val stack: ItemStack, var amount: Int)
}
