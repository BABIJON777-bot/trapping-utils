package bar__3.trappingutils.mixin

import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Accessor

@Mixin(AbstractArrow::class)
interface ArrowLifeAccessor {
    @Accessor("inGroundTime")
    fun tuInGroundTime(): Int
}
