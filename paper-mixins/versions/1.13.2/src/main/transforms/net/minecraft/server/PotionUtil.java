package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PotionUtil/a(ItemStack, PotionRegistry)", """
            public static ItemStack addPotionToItemStack(ItemStack itemstack, PotionRegistry potionregistry) { return a(itemstack, potionregistry); } // Paper - OBFHELPER
        """);
    }
}
