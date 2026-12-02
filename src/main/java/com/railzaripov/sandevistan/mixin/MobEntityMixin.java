package com.railzaripov.sandevistan.mixin;

import com.railzaripov.sandevistan.SandevistanMod;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void sandevistan$freezeMob(CallbackInfo ci) {
        if (SandevistanMod.shouldFreeze((MobEntity) (Object) this)) {
            ci.cancel();
        }
    }
}