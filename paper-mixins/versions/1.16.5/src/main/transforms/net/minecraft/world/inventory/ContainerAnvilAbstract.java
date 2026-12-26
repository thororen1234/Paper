package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerAnvilAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ContainerAnvilAbstract/a(IInventory)/call e", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
        source.insert("before ContainerAnvilAbstract/canUse(EntityHuman)/world", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
