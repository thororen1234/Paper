package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTippedArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityTippedArrow/getColor()", """
            // CraftBukkit start accessor methods
            public void refreshEffects() {
                this.getDataWatcher().set(EntityTippedArrow.COLOR, PotionUtil.a((Collection) PotionUtil.a(this.potionRegistry, (Collection) this.effects)));
            }

            public String getType() {
                return IRegistry.POTION.getKey(this.potionRegistry).toString();
            }

            public void setType(String string) {
                this.potionRegistry = IRegistry.POTION.get(new net.minecraft.resources.MinecraftKey(string));
                this.getDataWatcher().set(EntityTippedArrow.COLOR, PotionUtil.a((Collection) PotionUtil.a(this.potionRegistry, (Collection) this.effects)));
            }

            public boolean isTipped() {
                return !(this.effects.isEmpty() && this.potionRegistry == Potions.EMPTY);
            }
            // CraftBukkit end

        """);
        source.replace("EntityTippedArrow/a(EntityLiving)/divide", """
                    entityliving.addEffect(new MobEffect(mobeffect.getMobEffect(), Math.max(mobeffect.getDuration() / 8, 1), mobeffect.getAmplifier(), mobeffect.isAmbient(), mobeffect.isShowParticles()), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW); // CraftBukkit
        """);
        source.replace("after EntityTippedArrow/a(EntityLiving)/type_cast [2/2]", "tail EntityTippedArrow/a(EntityLiving)/block [4/4]", """
                        entityliving.addEffect(mobeffect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW); // CraftBukkit
        """);
    }
}
