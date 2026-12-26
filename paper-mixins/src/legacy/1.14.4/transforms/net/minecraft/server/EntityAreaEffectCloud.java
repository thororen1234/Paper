package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAreaEffectCloud implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.entity.LivingEntity;
        // CraftBukkit end
        """);
        source.insert("before EntityAreaEffectCloud/getColor()", """
            // CraftBukkit start accessor methods
            public void refreshEffects() {
                if (!this.hasColor) {
                    this.getDataWatcher().set(EntityAreaEffectCloud.COLOR, PotionUtil.a((Collection) PotionUtil.a(this.potionRegistry, (Collection) this.effects))); // PAIL: rename
                }
            }

            public String getType() {
                return ((MinecraftKey) IRegistry.POTION.getKey(this.potionRegistry)).toString();
            }

            public void setType(String string) {
                a(IRegistry.POTION.get(new MinecraftKey(string)));
            }
            // CraftBukkit end

        """);
        source.insert("before EntityAreaEffectCloud/tick()",
        //? if >= 1.15.2 {
            """
            // Spigot start - copied from below
            @Override
            public void inactiveTick() {
                super.inactiveTick();

                if (this.ticksLived >= this.waitTime + this.duration) {
                    this.die();
                    return;
                }
            }
            // Spigot end

        """);
        //?} else {
        /*    """
            // Spigot start - copied from below
            @Override
            public void inactiveTick() {
                super.inactiveTick();

                if (this.ticksLived >= this.waitTime + this.at) {
                    this.die();
                    return;
                }
            }
            // Spigot end

        """);
        *///?}
        source.insert("after EntityAreaEffectCloud/tick()/f", """
                // Paper start - fix MC-114618
                if (f < 0.0F) {
                    this.die();
                    return;
                }
                // Paper end
        """);
        source.insert("before EntityAreaEffectCloud/tick()/block [25/34]", """
                                List<LivingEntity> entities = new java.util.ArrayList<LivingEntity>(); // CraftBukkit
        """);
        source.insert("before EntityAreaEffectCloud/tick()/call put", """
                                            // CraftBukkit start
                                            entities.add((LivingEntity) entityliving.getBukkitEntity());
                                        }
                                    }
                                }
                                org.bukkit.event.entity.AreaEffectCloudApplyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callAreaEffectCloudApplyEvent(this, entities);
                                if (!event.isCancelled()) {
                                    for (LivingEntity entity : event.getAffectedEntities()) {
                                        if (entity instanceof CraftLivingEntity) {
                                            EntityLiving entityliving = ((CraftLivingEntity) entity).getHandle();
                                            // CraftBukkit end
        """);
        source.replace("EntityAreaEffectCloud/tick()/call addEffect", """
                                                    entityliving.addEffect(new MobEffect(mobeffect1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AREA_EFFECT_CLOUD); // CraftBukkit
        """);
    }
}
