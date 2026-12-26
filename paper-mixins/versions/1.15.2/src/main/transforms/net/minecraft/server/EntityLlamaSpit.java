package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlamaSpit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityLlamaSpit/shooter", "before EntityLlamaSpit/c", """
            public EntityLiving shooter; // CraftBukkit - type
        """);
        source.insert("head EntityLlamaSpit/a(MovingObjectPosition)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // CraftBukkit - Call event
        """);
    }
}
