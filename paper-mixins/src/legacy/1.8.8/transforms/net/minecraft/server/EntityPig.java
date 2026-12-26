package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPig implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after package",
            *///?}
            """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.9.4 {
            "before EntityPig/onLightningStrike(EntityLightning)/call setSlot",
            //?} else {
            /*"before EntityPig/onLightningStrike(EntityLightning)/int_literal",
            *///?}
            """
                    // CraftBukkit start
                    if (CraftEventFactory.callPigZapEvent(this, entitylightning, entitypigzombie).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("before EntityPig/onLightningStrike(EntityLightning)/call addEntity", "before EntityPig/onLightningStrike(EntityLightning)/call die", """
                    // CraftBukkit - added a reason for spawning this creature
                    this.world.addEntity(entitypigzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
        """);
    }
}
