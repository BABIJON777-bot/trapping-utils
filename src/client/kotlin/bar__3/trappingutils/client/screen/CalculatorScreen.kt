package bar__3.trappingutils.client.screen

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.util.Locale
import kotlin.math.floor
import kotlin.math.max

class CalculatorScreen(private val parent: Screen?) :
    Screen(Component.translatable("screen.trapping-utils.calculator")) {

    private var display: String = "0"
    private var pending: String = ""
    private var operator: String = ""
    private var freshInput: Boolean = true

    override fun init() {
        val centerX = width / 2
        val centerY = height / 2
        val startX = centerX - GRID_WIDTH / 2
        val startY = centerY - 60

        for (row in KEYS.indices) {
            val rowKeys = KEYS[row]
            for (column in rowKeys.indices) {
                val key = rowKeys[column]
                if (key.isEmpty()) {
                    continue
                }

                val x = startX + column * (BUTTON_WIDTH + GAP)
                val y = startY + row * (BUTTON_HEIGHT + GAP)
                addRenderableWidget(
                    Button.builder(Component.literal(key)) {
                        handleKey(key)
                    }
                        .bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                        .build(),
                )
            }
        }

        addRenderableWidget(
            Button.builder(Component.translatable("screen.trapping-utils.close")) {
                close()
            }
                .bounds(centerX - 50, centerY + 75, 100, 20)
                .build(),
        )
    }

    private fun handleKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                pending = ""
                operator = ""
                freshInput = true
            }

            "+/-" -> {
                if (display != "0" && display != ERROR) {
                    display = if (display.startsWith("-")) display.substring(1) else "-$display"
                }
            }

            "←" -> {
                if (display == ERROR) {
                    display = "0"
                    freshInput = true
                } else if (display.length > 1) {
                    display = display.substring(0, display.length - 1)
                } else {
                    display = "0"
                    freshInput = true
                }
            }

            "=" -> {
                if (operator.isNotEmpty() && pending.isNotEmpty()) {
                    display = calculate(pending, display, operator)
                    pending = ""
                    operator = ""
                    freshInput = true
                }
            }

            "+", "-", "*", "/" -> {
                if (operator.isNotEmpty() && !freshInput) {
                    display = calculate(pending, display, operator)
                }

                pending = display
                operator = key
                display = "0"
                freshInput = true
            }

            else -> {
                if (display == ERROR) {
                    display = key
                    freshInput = false
                    return
                }

                if (key == "." && display.contains(".")) {
                    return
                }

                display = if (freshInput) {
                    freshInput = false
                    if (key == ".") "0." else key
                } else {
                    if (display == "0" && key != ".") key else display + key
                }

                if (display.length > MAX_INPUT_LENGTH) {
                    display = display.substring(0, MAX_INPUT_LENGTH)
                }
            }
        }
    }

    private fun calculate(first: String, second: String, operation: String): String {
        val firstValue = first.toDoubleOrNull() ?: return ERROR
        val secondValue = second.toDoubleOrNull() ?: return ERROR

        val result = when (operation) {
            "+" -> firstValue + secondValue
            "-" -> firstValue - secondValue
            "*" -> firstValue * secondValue
            "/" -> if (secondValue == 0.0) Double.NaN else firstValue / secondValue
            else -> secondValue
        }

        if (result.isNaN() || result.isInfinite()) {
            return ERROR
        }

        if (result == floor(result)) {
            return result.toLong().toString()
        }

        return String.format(Locale.ROOT, "%.6f", result)
            .replace(Regex("0+$"), "")
            .replace(Regex("\\.$"), "")
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        graphics.fillGradient(0, 0, width, height, -1072689136, -804253680)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        val centerX = width / 2
        val centerY = height / 2
        val startX = centerX - GRID_WIDTH / 2
        val displayY = centerY - 85

        graphics.fill(startX - 2, displayY, startX + GRID_WIDTH + 2, displayY + 22, -14540254)

        val expression = when {
            operator.isEmpty() -> display
            freshInput -> "$pending $operator"
            else -> "$pending $operator $display"
        }
        val textColor = if (display == ERROR) -48060 else -1
        val textX = startX + GRID_WIDTH - font.width(expression)
        graphics.text(font, Component.literal(expression), max(startX + 2, textX), displayY + 7, textColor)
    }

    override fun onClose() {
        close()
    }

    private fun close() {
        val parentScreen = parent
        if (parentScreen == null) {
            super.onClose()
        } else {
            minecraft.setScreenAndShow(parentScreen)
        }
    }

    private companion object {
        private const val BUTTON_WIDTH = 32
        private const val BUTTON_HEIGHT = 22
        private const val GAP = 3
        private const val GRID_WIDTH = 4 * BUTTON_WIDTH + 3 * GAP
        private const val MAX_INPUT_LENGTH = 12
        private const val ERROR = "Error"

        private val KEYS: Array<Array<String>> = arrayOf(
            arrayOf("7", "8", "9", "/"),
            arrayOf("4", "5", "6", "*"),
            arrayOf("1", "2", "3", "-"),
            arrayOf("0", ".", "=", "+"),
            arrayOf("C", "+/-", "←", ""),
        )
    }
}
