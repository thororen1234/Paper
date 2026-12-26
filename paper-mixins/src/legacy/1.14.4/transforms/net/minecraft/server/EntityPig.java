package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPig implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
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
    }
}
