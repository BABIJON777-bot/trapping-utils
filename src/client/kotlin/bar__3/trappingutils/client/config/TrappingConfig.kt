package bar__3.trappingutils.client.config

import bar__3.trappingutils.client.counter.HudPosition
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties

object TrappingConfig {
    private const val FILE_NAME = "trapping-utils.properties"
    private val logger = LoggerFactory.getLogger(TrappingConfig::class.java)

    var showTnt: Boolean = true
    var showHopper: Boolean = true
    var showChest: Boolean = true
    var showFurnace: Boolean = true
    var showEmpty: Boolean = true
    var showSnowGolem: Boolean = true
    var showArmorStand: Boolean = true
    var showArrows: Boolean = true
    var showWindCharges: Boolean = true
    var showRailPower: Boolean = false
    var showArrowDespawn: Boolean = false
    var windChargeFix: Boolean = true
    var arrowLineSpread: Double = 0.3
    var hudPosition: HudPosition = HudPosition.BOTTOM_LEFT

    private var configPath: Path? = null
    private var initialized: Boolean = false

    fun init() {
        if (initialized) {
            return
        }

        initialized = true
        configPath = Minecraft.getInstance().gameDirectory.toPath()
            .resolve("config")
            .resolve(FILE_NAME)
        load()
    }

    fun save() {
        val path = configPath ?: return
        val properties = Properties()
        properties.setProperty("showTnt", showTnt.toString())
        properties.setProperty("showHopper", showHopper.toString())
        properties.setProperty("showChest", showChest.toString())
        properties.setProperty("showFurnace", showFurnace.toString())
        properties.setProperty("showEmpty", showEmpty.toString())
        properties.setProperty("showSnowGolem", showSnowGolem.toString())
        properties.setProperty("showArmorStand", showArmorStand.toString())
        properties.setProperty("showArrows", showArrows.toString())
        properties.setProperty("showWindCharges", showWindCharges.toString())
        properties.setProperty("showRailPower", showRailPower.toString())
        properties.setProperty("showArrowDespawn", showArrowDespawn.toString())
        properties.setProperty("windChargeFix", windChargeFix.toString())
        properties.setProperty("arrowLineSpread", arrowLineSpread.toString())
        properties.setProperty("hudPosition", hudPosition.name)

        try {
            path.parent?.let(Files::createDirectories)
            Files.newOutputStream(path).use { output ->
                properties.store(output, "Trapping Utils configuration")
            }
        } catch (exception: IOException) {
            logger.warn("Failed to save configuration to {}", path, exception)
        }
    }

    private fun load() {
        val path = configPath ?: return
        if (!Files.isRegularFile(path)) {
            return
        }

        val properties = Properties()
        try {
            Files.newInputStream(path).use(properties::load)
        } catch (exception: IOException) {
            logger.warn("Failed to read configuration from {}", path, exception)
            return
        }

        showTnt = properties.boolean("showTnt", true)
        showHopper = properties.boolean("showHopper", true)
        showChest = properties.boolean("showChest", true)
        showFurnace = properties.boolean("showFurnace", true)
        showEmpty = properties.boolean("showEmpty", true)
        showSnowGolem = properties.boolean("showSnowGolem", true)
        showArmorStand = properties.boolean("showArmorStand", true)
        showArrows = properties.boolean("showArrows", true)
        showWindCharges = properties.boolean("showWindCharges", true)
        showRailPower = properties.boolean("showRailPower", false)
        showArrowDespawn = properties.boolean("showArrowDespawn", false)
        windChargeFix = properties.boolean("windChargeFix", true)
        arrowLineSpread = (properties.getProperty("arrowLineSpread")?.toDoubleOrNull() ?: 0.3)
            .coerceIn(0.01, 10.0)

        val positionName = properties.getProperty("hudPosition")
        hudPosition = HudPosition.entries
            .firstOrNull { position -> position.name == positionName }
            ?: HudPosition.BOTTOM_LEFT
    }

    private fun Properties.boolean(key: String, fallback: Boolean): Boolean {
        val value = getProperty(key) ?: return fallback
        return value.toBooleanStrictOrNull() ?: fallback
    }
}
