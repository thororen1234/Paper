package io.papermc.paper.transforms.net.minecraft.world.entity.animal.axolotl;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Axolotl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Axolotl/getMaxAirSupply()/block", "tail Axolotl/getMaxAirSupply()", """
                return this.maxAirTicks; // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
        """);
        source.replace("Axolotl/applySupportingEffects(Player)/use min", """
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, min, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AXOLOTL); // CraftBukkit
        """);
        source.replace("before Axolotl/applySupportingEffects(Player)/call removeEffect", "tail Axolotl/applySupportingEffects(Player)", """
                player.removeEffect(MobEffects.DIG_SLOWDOWN, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AXOLOTL); // Paper - Add missing effect cause
        """);
        source.insert("before Axolotl/AnimationState", """
            // CraftBukkit start - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            @Override
            public int getDefaultMaxAirSupply() {
                return Axolotl.AXOLOTL_TOTAL_AIR_SUPPLY;
            }
            // CraftBukkit end

        """);
    }
}
