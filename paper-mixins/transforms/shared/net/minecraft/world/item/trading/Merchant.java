package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Merchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Merchant/notifyTrade(MerchantOffer)", """
            default void processTrade(MerchantOffer offer, io.papermc.paper.event.player.@Nullable PlayerPurchaseEvent event) { this.notifyTrade(offer); } // Paper

        """);
        source.insert("after Merchant/stillValid(Player)", """

            org.bukkit.craftbukkit.inventory.CraftMerchant getCraftMerchant(); // CraftBukkit
        """);
    }
}
