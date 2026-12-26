package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPig implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityPig", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end

        """);
        source.replace("head EntityPig/getRidingPassenger()/block", "tail EntityPig/getRidingPassenger()", """
                return this.passengers.isEmpty() ? null : (Entity) this.passengers.get(0); // Paper - do not copy list
        """);
        source.replace("before EntityPig/onLightningStrike(WorldServer, EntityLightning)/call addEntity", "before EntityPig/onLightningStrike(WorldServer, EntityLightning)/call die", """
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
                    worldserver.addEntity(entitypigzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
                    // CraftBukkit end
        """);
    }
}
