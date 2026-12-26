package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentThorns implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EnchantmentThorns/b(EntityLiving, Entity, int)/use a", "before EnchantmentThorns/b(EntityLiving, Entity, int)/not_equal_to", """
                if (entity != null && a(i, random)) { // CraftBukkit
        """);
    }
}
