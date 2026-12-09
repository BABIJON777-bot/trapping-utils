package bar__3.trappingutils.client.command

import bar__3.trappingutils.client.config.TrappingConfig
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import java.util.Locale
import java.util.Random
import java.util.UUID
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

object TrappingCommands {
    private const val DEFAULT_ARROW_LINE_COUNT = 300
    private const val MAX_ARROW_LINE_COUNT = 500
    private const val MIN_ARROW_LINE_SPREAD = 0.01f
    private const val MAX_ARROW_LINE_SPREAD = 10.0f
    private val ARROW_DAMAGES = doubleArrayOf(4.5, 7.5, 11.0)

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("tu")
                    .then(
                        ClientCommands.literal("tntcart")
                            .then(
                                ClientCommands.argument("count", IntegerArgumentType.integer(1, 500))
                                    .executes { context ->
                                        spawnEntities(
                                            context.source,
                                            "minecraft:tnt_minecart",
                                            IntegerArgumentType.getInteger(context, "count"),
                                        )
                                    },
                            ),
                    )
                    .then(
                        ClientCommands.literal("snowgolem")
                            .then(
                                ClientCommands.argument("count", IntegerArgumentType.integer(1, 500))
                                    .executes { context ->
                                        spawnEntities(
                                            context.source,
                                            "minecraft:snow_golem",
                                            IntegerArgumentType.getInteger(context, "count"),
                                        )
                                    },
                            ),
                    )
                    .then(
                        ClientCommands.literal("arrow")
                            .then(
                                ClientCommands.literal("line")
                                    .then(
                                        ClientCommands.argument(
                                            "count",
                                            IntegerArgumentType.integer(1, MAX_ARROW_LINE_COUNT)
                                        )
                                            .executes { context ->
                                                spawnArrowLine(
                                                    context.source,
                                                    IntegerArgumentType.getInteger(context, "count"),
                                                )
                                            },
                                    )
                                    .executes { context ->
                                        spawnArrowLine(context.source, DEFAULT_ARROW_LINE_COUNT)
                                    },
                            )
                            .then(
                                ClientCommands.literal("point")
                                    .then(
                                        ClientCommands.argument("randomness", FloatArgumentType.floatArg(0.0f, 2.0f))
                                            .executes { context ->
                                                spawnArrowPoint(
                                                    context.source,
                                                    FloatArgumentType.getFloat(context, "randomness"),
                                                )
                                            },
                                    )
                                    .executes { context -> spawnArrowPoint(context.source, 0.0f) },
                            ),
                    )
                    .then(
                        ClientCommands.literal("arrowlinespread")
                            .executes { context -> showArrowLineSpread(context.source) }
                            .then(
                                ClientCommands.argument(
                                    "value",
                                    FloatArgumentType.floatArg(MIN_ARROW_LINE_SPREAD, MAX_ARROW_LINE_SPREAD),
                                ).executes { context ->
                                    setArrowLineSpread(
                                        context.source,
                                        FloatArgumentType.getFloat(context, "value"),
                                    )
                                },
                            ),
                    ),
            )
        }
    }

    private fun showArrowLineSpread(source: FabricClientCommandSource): Int {
        source.sendFeedback(
            Component.literal(String.format(Locale.ROOT, "Arrow line spread: %.2f", TrappingConfig.arrowLineSpread)),
        )
        return 1
    }

    private fun setArrowLineSpread(source: FabricClientCommandSource, value: Float): Int {
        TrappingConfig.arrowLineSpread = value.toDouble()
        TrappingConfig.save()
        source.sendFeedback(
            Component.literal(
                String.format(Locale.ROOT, "Arrow line spread set to %.2f", TrappingConfig.arrowLineSpread),
            ),
        )
        return 1
    }

    private fun uuidToNbt(uuid: UUID): String {
        val most = uuid.mostSignificantBits
        val least = uuid.leastSignificantBits
        return String.format(
            Locale.ROOT,
            "[I;%d,%d,%d,%d]",
            (most shr 32).toInt(),
            most.toInt(),
            (least shr 32).toInt(),
            least.toInt(),
        )
    }

    private fun getCrosshairPos(mc: Minecraft, player: LocalPlayer): Vec3 {
        val target = mc.hitResult
        if (target != null && target.type == HitResult.Type.BLOCK) {
            val pos = (target as BlockHitResult).blockPos
            return Vec3(pos.x + 0.5, pos.y + 1.0, pos.z + 0.5)
        }
        if (target != null && target.type == HitResult.Type.ENTITY) {
            return (target as EntityHitResult).entity.getEyePosition()
        }
        val look = player.getViewVector(1.0f)
        return player.getEyePosition().add(look.x * 3.0, look.y * 3.0, look.z * 3.0)
    }

    private fun creativePlayer(source: FabricClientCommandSource): LocalPlayer? {
        val player = source.client.player ?: return null
        if (!player.isCreative()) {
            source.sendError(Component.translatable("command.trapping-utils.creative_only"))
            return null
        }
        return player
    }

    private fun spawnArrowPoint(source: FabricClientCommandSource, randomness: Float): Int {
        val player = creativePlayer(source) ?: return 0
        val center = getCrosshairPos(source.client, player)
        val ownerNbt = uuidToNbt(player.getUUID())
        val random = Random()

        for (damage in ARROW_DAMAGES) {
            val rx = (random.nextDouble() - 0.5) * randomness.toDouble()
            val rz = (random.nextDouble() - 0.5) * randomness.toDouble()
            player.connection.sendCommand(
                String.format(
                    Locale.ROOT,
                    "summon minecraft:arrow %.2f %.2f %.2f {damage:%.1fd,Owner:%s}",
                    center.x + rx,
                    center.y,
                    center.z + rz,
                    damage,
                    ownerNbt,
                ),
            )
        }

        return 1
    }

    private fun spawnArrowLine(source: FabricClientCommandSource, count: Int): Int {
        val player = creativePlayer(source) ?: return 0
        val center = getCrosshairPos(source.client, player)
        val yawRad = Math.toRadians(player.getYRot().toDouble())
        val perpX = cos(yawRad)
        val perpZ = sin(yawRad)
        val totalSpread = TrappingConfig.arrowLineSpread
        val stepSize = if (count > 1) totalSpread / (count - 1) else 0.0
        val startOffset = -(totalSpread / 2.0)
        val ownerNbt = uuidToNbt(player.getUUID())

        for (i in 0 until count) {
            val offset = startOffset + i * stepSize
            val x = center.x + perpX * offset
            val z = center.z + perpZ * offset
            val damage = ARROW_DAMAGES[i % ARROW_DAMAGES.size]
            player.connection.sendCommand(
                String.format(
                    Locale.ROOT,
                    "summon minecraft:arrow %.2f %.2f %.2f {damage:%.1fd,Owner:%s}",
                    x,
                    center.y,
                    z,
                    damage,
                    ownerNbt,
                ),
            )
        }

        return 1
    }

    private fun spawnEntities(source: FabricClientCommandSource, entityId: String, count: Int): Int {
        val player = creativePlayer(source) ?: return 0
        val pos = getCrosshairPos(source.client, player)
        val x = floor(pos.x).toInt()
        val y = floor(pos.y).toInt()
        val z = floor(pos.z).toInt()

        for (i in 0 until count) {
            player.connection.sendCommand(String.format(Locale.ROOT, "summon %s %d %d %d", entityId, x, y, z))
        }

        return count
    }
}
