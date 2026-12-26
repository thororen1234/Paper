package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail IMerchant/a(MerchantRecipe)", "head IMerchant/a(MerchantRecipe)", """
            void a(MerchantRecipe merchantrecipe); default void handlePurchase(MerchantRecipe merchantRecipe) { a(merchantRecipe); } // Paper - OBFHELPER
        """);
        source.insert("tail IMerchant", """

            org.bukkit.craftbukkit.inventory.CraftMerchant getCraftMerchant(); // CraftBukkit
        """);
    }
}
