package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail IMerchant", """

            org.bukkit.craftbukkit.inventory.CraftMerchant getCraftMerchant(); // CraftBukkit
        """);
    }
}
