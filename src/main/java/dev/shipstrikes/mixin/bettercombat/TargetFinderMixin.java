package dev.shipstrikes.mixin.bettercombat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.shipstrikes.bettercombat.CrewTargets;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.client.collision.TargetFinder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Adds ship crew to Better Combat's finished target list. Its own search and filters stay as they are, so it does not
 * matter whether another mod (AzureLib) replaces them.
 */
@Mixin(value = TargetFinder.class, remap = false)
abstract class TargetFinderMixin {
    /** {@code range} is read when the method returns, after Better Combat has applied its range modifiers to it. */
    @ModifyReturnValue(method = "findAttackTargetResult", at = @At("RETURN"))
    private static TargetFinder.TargetResult shipstrikes$addShipCrew(TargetFinder.TargetResult result, Player player,
                                                                    Entity cursorTarget, WeaponAttributes.Attack attack,
                                                                    double range) {
        result.entities = CrewTargets.supplement(result.entities, player, cursorTarget, result.obb, range, attack.angle());
        return result;
    }
}
