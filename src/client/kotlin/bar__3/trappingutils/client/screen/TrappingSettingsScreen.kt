package bar__3.trappingutils.client.screen

import bar__3.trappingutils.client.config.TrappingConfig
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class TrappingSettingsScreen(private val parent: Screen?) :
    Screen(Component.translatable("screen.trapping-utils.settings")) {

    override fun init() {
        val col1 = columnStart(0)
        val col2 = columnStart(1)
        val col3 = columnStart(2)
        val startY = 44
        val rowHeight = 24
        val buttonWidth = buttonWidth()

        addToggle(col1, startY, buttonWidth, "option.trapping-utils.show_tnt",
            { TrappingConfig.showTnt }, { TrappingConfig.showTnt = it })
        addToggle(col1, startY + rowHeight, buttonWidth, "option.trapping-utils.show_hopper",
            { TrappingConfig.showHopper }, { TrappingConfig.showHopper = it })
        addToggle(col1, startY + rowHeight * 2, buttonWidth, "option.trapping-utils.show_chest",
            { TrappingConfig.showChest }, { TrappingConfig.showChest = it })
        addToggle(col1, startY + rowHeight * 3, buttonWidth, "option.trapping-utils.show_furnace",
            { TrappingConfig.showFurnace }, { TrappingConfig.showFurnace = it })
        addToggle(col1, startY + rowHeight * 4, buttonWidth, "option.trapping-utils.show_empty",
            { TrappingConfig.showEmpty }, { TrappingConfig.showEmpty = it })

        addToggle(col2, startY, buttonWidth, "option.trapping-utils.show_snow_golem",
            { TrappingConfig.showSnowGolem }, { TrappingConfig.showSnowGolem = it })
        addToggle(col2, startY + rowHeight, buttonWidth, "option.trapping-utils.show_armor_stand",
            { TrappingConfig.showArmorStand }, { TrappingConfig.showArmorStand = it })
        addToggle(col2, startY + rowHeight * 2, buttonWidth, "option.trapping-utils.show_arrows",
            { TrappingConfig.showArrows }, { TrappingConfig.showArrows = it })
        addToggle(col2, startY + rowHeight * 3, buttonWidth, "option.trapping-utils.show_wind_charges",
            { TrappingConfig.showWindCharges }, { TrappingConfig.showWindCharges = it })
        addToggle(col2, startY + rowHeight * 4, buttonWidth, "option.trapping-utils.show_rail_power",
            { TrappingConfig.showRailPower }, { TrappingConfig.showRailPower = it })
        addToggle(col2, startY + rowHeight * 5, buttonWidth, "option.trapping-utils.show_arrow_despawn",
            { TrappingConfig.showArrowDespawn }, { TrappingConfig.showArrowDespawn = it })

        addButton(col3, startY + rowHeight * 2, buttonWidth, hudPositionLabel()) { button ->
            TrappingConfig.hudPosition = TrappingConfig.hudPosition.next()
            button.message = hudPositionLabel()
            TrappingConfig.save()
        }

        addButton(col3, startY + rowHeight * 3, buttonWidth, Component.translatable("screen.trapping-utils.open_calculator")) {
            minecraft.setScreenAndShow(CalculatorScreen(this))
        }

        addToggle(col3, startY + rowHeight * 4, buttonWidth, "option.trapping-utils.wind_charge_fix",
            { TrappingConfig.windChargeFix }, { TrappingConfig.windChargeFix = it })

        addButton(width / 2 - 50, height - 30, 100, Component.translatable("screen.trapping-utils.done")) {
            close()
        }
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        graphics.fillGradient(0, 0, width, height, -1072689136, -804253680)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        graphics.centeredText(font, title, width / 2, 15, 0xFFFFFF)
        graphics.text(font, Component.translatable("screen.trapping-utils.section.minecarts"), columnStart(0), 30, 0xAAAAAA)
        graphics.text(font, Component.translatable("screen.trapping-utils.section.counters"), columnStart(1), 30, 0xAAAAAA)
        graphics.text(font, Component.translatable("screen.trapping-utils.section.hud_tools"), columnStart(2), 30, 0xAAAAAA)
    }

    override fun onClose() {
        close()
    }

    private fun addToggle(
        x: Int,
        y: Int,
        width: Int,
        labelKey: String,
        getter: () -> Boolean,
        setter: (Boolean) -> Unit,
    ) {
        addButton(x, y, width, toggleLabel(labelKey, getter())) { button ->
            val next = !getter()
            setter(next)
            button.message = toggleLabel(labelKey, next)
            TrappingConfig.save()
        }
    }

    private fun addButton(x: Int, y: Int, width: Int, label: Component, action: (Button) -> Unit) {
        addRenderableWidget(
            Button.builder(label, action)
                .bounds(x, y, width, 20)
                .build(),
        )
    }

    private fun close() {
        TrappingConfig.save()
        val parentScreen = parent
        if (parentScreen == null) {
            super.onClose()
        } else {
            minecraft.setScreenAndShow(parentScreen)
        }
    }

    private fun hudPositionLabel(): Component =
        Component.translatable("screen.trapping-utils.hud_position", TrappingConfig.hudPosition.displayName)

    private fun toggleLabel(labelKey: String, enabled: Boolean): Component =
        Component.translatable(labelKey)
            .append(": ")
            .append(
                Component.translatable(
                    if (enabled) "value.trapping-utils.on" else "value.trapping-utils.off",
                ),
            )

    private fun buttonWidth(): Int = ((width - 40) / 3).coerceIn(100, 190)

    private fun columnStart(index: Int): Int {
        val buttonWidth = buttonWidth()
        val totalWidth = buttonWidth * 3 + COLUMN_GAP * 2
        return width / 2 - totalWidth / 2 + index * (buttonWidth + COLUMN_GAP)
    }

    private companion object {
        private const val COLUMN_GAP = 10
    }
}
