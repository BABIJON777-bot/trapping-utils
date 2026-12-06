package bar__3.trappingutils.client.modmenu

import bar__3.trappingutils.client.screen.TrappingSettingsScreen
import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.minecraft.client.gui.screens.Screen

class TrappingUtilsModMenu : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> =
        ConfigScreenFactory<Screen> { parent -> TrappingSettingsScreen(parent) }
}
