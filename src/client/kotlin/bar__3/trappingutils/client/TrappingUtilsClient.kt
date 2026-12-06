package bar__3.trappingutils.client

import bar__3.trappingutils.TrappingUtils
import bar__3.trappingutils.client.command.TrappingCommands
import bar__3.trappingutils.client.config.TrappingConfig
import bar__3.trappingutils.client.counter.CounterHud
import bar__3.trappingutils.client.screen.CalculatorScreen
import bar__3.trappingutils.client.screen.TrappingSettingsScreen
import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft

object TrappingUtilsClient : ClientModInitializer {
    private var openSettings: KeyMapping? = null
    private var openCalculator: KeyMapping? = null

    override fun onInitializeClient() {
        TrappingConfig.init()
        TrappingCommands.register()

        val category = KeyMapping.Category.register(TrappingUtils.id("keybinds"))
        openSettings = KeyMappingHelper.registerKeyMapping(
            KeyMapping(
                "key.trapping-utils.open_settings",
                InputConstants.UNKNOWN.value,
                category,
            ),
        )
        openCalculator = KeyMappingHelper.registerKeyMapping(
            KeyMapping(
                "key.trapping-utils.open_calculator",
                InputConstants.UNKNOWN.value,
                category,
            ),
        )

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            handleKeybinds(client)
        }

        HudElementRegistry.addLast(TrappingUtils.id("counter_hud"), CounterHud)
    }

    private fun handleKeybinds(client: Minecraft) {
        if (client.gui.screen() != null) {
            return
        }

        if (openSettings?.consumeClick() == true) {
            client.setScreenAndShow(TrappingSettingsScreen(null))
        }

        if (openCalculator?.consumeClick() == true) {
            client.setScreenAndShow(CalculatorScreen(null))
        }
    }
}
