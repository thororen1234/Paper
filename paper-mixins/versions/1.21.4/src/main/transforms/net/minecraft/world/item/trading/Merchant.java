package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Merchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail Merchant/notifyTrade(MerchantOffer)", """
            default void processTrade(MerchantOffer merchantRecipe, @Nullable io.papermc.paper.event.player.PlayerPurchaseEvent event) { this.notifyTrade(merchantRecipe); } // Paper
        """);
        source.insert("tail Merchant", """

            org.bukkit.craftbukkit.inventory.CraftMerchant getCraftMerchant(); // CraftBukkit
        """);
    }
}
