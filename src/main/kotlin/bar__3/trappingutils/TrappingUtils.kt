package bar__3.trappingutils

import net.minecraft.resources.Identifier

object TrappingUtils {
    const val MOD_ID: String = "trapping-utils"

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}
