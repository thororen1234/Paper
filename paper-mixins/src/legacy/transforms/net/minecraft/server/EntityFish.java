package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "after EntityFish/isTypeNotPersistent(double)/d0", "tail EntityFish/isTypeNotPersistent(double)",
            //?} else {
            /*"head EntityFish/isTypeNotPersistent()", "tail EntityFish/isTypeNotPersistent()",
            *///?}
            """
                return true; // CraftBukkit
        """);
        source.insert("tail EntityFish/setFromBucket(boolean)", """
                this.persistent = this.isPersistent(); // CraftBukkit - SPIGOT-4106 update persistence
        """);
    }
}
