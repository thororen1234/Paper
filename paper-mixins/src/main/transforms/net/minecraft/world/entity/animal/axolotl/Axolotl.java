package io.papermc.paper.transforms.net.minecraft.world.entity.animal.axolotl;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Axolotl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Axolotl/getMaxAirSupply()/return", "        return this.maxAirTicks; // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()\n");
        source.replace("Axolotl/applySupportingEffects(Player)/call addEffect", """
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenDuration, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AXOLOTL); // CraftBukkit
        """);
        source.replace("Axolotl/applySupportingEffects(Player)/call removeEffect", """
                player.removeEffect(MobEffects.MINING_FATIGUE, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AXOLOTL); // Paper - Add missing effect cause
        """);
        source.insert("before Axolotl/getDefaultDimensions(Pose)", """
            // CraftBukkit start - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            @Override
            public int getDefaultMaxAirSupply() {
                return AXOLOTL_TOTAL_AIR_SUPPLY;
            }
            // CraftBukkit end

        """);
    }
}
