package com.railzaripov.sandevistan.mixin;

import com.railzaripov.sandevistan.SandevistanMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityMovementMixin {
    // Reduce displacement, not stored velocity: this avoids exponentially killing projectile speed.
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vec3d sandevistan$slowDisplacement(Vec3d movement) {
        Entity entity = (Entity) (Object) this;
        if ((entity instanceof MobEntity || entity instanceof ProjectileEntity)
                && SandevistanMod.isActiveNear(entity)) {
            return movement.multiply(0.35);
        }
        return movement;
    }
}