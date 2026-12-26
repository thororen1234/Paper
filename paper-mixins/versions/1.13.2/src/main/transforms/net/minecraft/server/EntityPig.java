package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPig implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end
        """);
        source.replace("head EntityPig/die(DamageSource)", "after EntityPig/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit - Moved to end
        """);
        source.insert("tail EntityPig/die(DamageSource)", """
                super.die(damagesource); // CraftBukkit - Moved from above
        """);
        source.replace("after EntityPig/onLightningStrike(EntityLightning)/conditional_and", "after EntityPig/onLightningStrike(EntityLightning)/entitypigzombie", """
                    EntityPigZombie entitypigzombie = EntityTypes.ZOMBIE_PIGMAN.create(world); // Paper
        """);
        source.replace("before EntityPig/onLightningStrike(EntityLightning)/call addEntity", "before EntityPig/onLightningStrike(EntityLightning)/call die", """
                    // Paper start
                    if (CraftEventFactory.callEntityZapEvent(this, entitylightning, entitypigzombie).isCancelled()) {
                        return;
                    }
                    // Paper end

                    // CraftBukkit start
                    if (CraftEventFactory.callPigZapEvent(this, entitylightning, entitypigzombie).isCancelled()) {
                        return;
                    }
                    // CraftBukkit - added a reason for spawning this creature
                    this.world.addEntity(entitypigzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
                    // CraftBukkit end
        """);
        source.replace("head EntityPig/createChild(EntityAgeable)", "tail EntityPig/createChild(EntityAgeable)", """
                return EntityTypes.PIG.create(world); // Paper
        """);
    }
}
