package io.papermc.paper.mixin;

import io.papermc.paper.event.entity.EntityEffectTickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEffect.class)
abstract class MobEffectMixin {

    @Inject(method = "applyInstantaneousEffect", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void onInstantEffect(final ServerLevel level, final @Nullable Entity source, final @Nullable Entity indirectSource,
                                 final LivingEntity mob, final int amplifier, final double scale, final CallbackInfo callback) {
        final MobEffect effect = (MobEffect) (Object) this;
        if (!new EntityEffectTickEvent(mob.getBukkitEntity(), CraftPotionEffectType.minecraftToBukkit(effect), amplifier).callEvent()) {
            callback.cancel();
        }
    }
}
