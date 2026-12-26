package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityFireworks/expectedLifespan", """

            // Spigot Start
            @Override
            public void inactiveTick()
            {
                this.ticksFlown += 1;
                super.inactiveTick();
            }
            // Spigot End
        """);
        source.replace("after EntityFireworks/t_()/greater_than", "before EntityFireworks/t_()/call die", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) this.world.broadcastEntityEffect(this, (byte) 17);
        """);
    }
}
