package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityFish/isTypeNotPersistent()", "tail EntityFish/isTypeNotPersistent()", """
                return true; // CraftBukkit
        """);
        source.insert("tail EntityFish/setFromBucket(boolean)", """
                this.persistent = this.isPersistent(); // CraftBukkit - SPIGOT-4106 update persistence
        """);
    }
}
