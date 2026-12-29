package dev.shipstrikes.mixin.fauna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.shipstrikes.ShipFrame;
import net.magister.liberanimalium.attack.runtime.RayCast;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A breath ray stopped by a ship block ended in plot space, so its hit volume spanned the whole map. */
@Mixin(value = RayCast.class, remap = false)
abstract class RayCastMixin {
    @ModifyReturnValue(method = "cast", at = @At("RETURN"))
    private static RayCast.Result shipstrikes$worldEnd(RayCast.Result result, Level level, Entity owner) {
        Vec3 end = ShipFrame.toWorld(level, result.end());
        return end == result.end() ? result : new RayCast.Result(end, result.block());
    }
}
