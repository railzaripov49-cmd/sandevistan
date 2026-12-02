package com.railzaripov.sandevistan.mixin;

import com.railzaripov.sandevistan.SandevistanMod;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    // Run mob AI on roughly 35% of game ticks. The entity's normal tick is NOT cancelled:
    // gravity, movement, hurt timers and damage immunity continue to update every tick.
    @Unique private float sandevistan$aiAccumulator = 0.0f;

    @Inject(method = "mobTick", at = @At("HEAD"), cancellable = true)
    private void sandevistan$slowMobAi(CallbackInfo ci) {
        MobEntity mob = (MobEntity) (Object) this;
        if (!SandevistanMod.isActiveNear(mob)) {
            sandevistan$aiAccumulator = 0.0f;
            return;
        }
        sandevistan$aiAccumulator += 0.35f;
        if (sandevistan$aiAccumulator < 1.0f) {
            ci.cancel();
        } else {
            sandevistan$aiAccumulator -= 1.0f;
        }
    }
}