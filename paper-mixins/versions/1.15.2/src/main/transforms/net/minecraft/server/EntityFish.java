package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityFish/isTypeNotPersistent(double)/d0", "tail EntityFish/isTypeNotPersistent(double)", """
                return true; // CraftBukkit
        """);
        source.insert("tail EntityFish/setFromBucket(boolean)", """
                this.persistent = this.isPersistent(); // CraftBukkit - SPIGOT-4106 update persistence
        """);
    }
}
