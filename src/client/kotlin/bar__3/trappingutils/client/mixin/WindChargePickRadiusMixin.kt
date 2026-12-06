package bar__3.trappingutils.client.mixin

import bar__3.trappingutils.client.config.TrappingConfig
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(Projectile::class)
abstract class WindChargePickRadiusMixin {
    @Inject(method = ["getPickRadius()F"], at = [At("HEAD")], cancellable = true)
    private fun windChargePickRadius(callback: CallbackInfoReturnable<Float>) {
        val target: Any = this
        if (TrappingConfig.windChargeFix && target is AbstractWindCharge) {
            callback.returnValue = 0.0f
        }
    }
}
