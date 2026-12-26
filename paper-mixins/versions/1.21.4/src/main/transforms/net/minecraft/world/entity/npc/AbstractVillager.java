package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractVillager", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftMerchant;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        // CraftBukkit end

        """);
        source.insert("head AbstractVillager", """
            // CraftBukkit start
            @Override
            public CraftMerchant getCraftMerchant() {
                return (org.bukkit.craftbukkit.entity.CraftAbstractVillager) this.getBukkitEntity();
            }
            // CraftBukkit end
        """);
        source.replace("AbstractVillager/inventory", """
            private final SimpleContainer inventory = new SimpleContainer(8, (org.bukkit.craftbukkit.entity.CraftAbstractVillager) this.getBukkitEntity()); // CraftBukkit - add argument
        """);
        source.insert("before AbstractVillager/getOffers()", """
            // Paper start - Villager#resetOffers
            public void resetOffers() {
                this.offers = new MerchantOffers();
                this.updateTrades();
            }
            // Paper end - Villager#resetOffers

        """);
        source.insert("before AbstractVillager/notifyTrade(MerchantOffer)", """
            // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
            @Override
            public void processTrade(MerchantOffer offer, @Nullable io.papermc.paper.event.player.PlayerPurchaseEvent event) { // The MerchantRecipe passed in here is the one set by the PlayerPurchaseEvent
                if (event == null || event.willIncreaseTradeUses()) {
                    offer.increaseUses();
                }
                if (event == null || event.isRewardingExp()) {
                    this.rewardTradeXp(offer);
                }
                this.notifyTrade(offer);
            }
            // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent

        """);
        source.replace("AbstractVillager/notifyTrade(MerchantOffer)/call increaseUses", """
                // offer.increaseUses(); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("AbstractVillager/notifyTrade(MerchantOffer)/call rewardTradeXp", """
                // this.rewardTradeXp(offer); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("AbstractVillager/addOffersFromItemListings(MerchantOffers, VillagerTrades.ItemListing[], int)/call add", """
                        // CraftBukkit start
                        VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((org.bukkit.entity.AbstractVillager) this.getBukkitEntity(), offer.asBukkit());
                        // Suppress during worldgen
                        if (this.valid) {
                            Bukkit.getPluginManager().callEvent(event);
                        }
                        if (!event.isCancelled()) {
                            // Paper start - Fix crash from invalid ingredient list
                            final CraftMerchantRecipe craftMerchantRecipe = CraftMerchantRecipe.fromBukkit(event.getRecipe());
                            if (craftMerchantRecipe.getIngredients().isEmpty()) return;
                            givenMerchantOffers.add(craftMerchantRecipe.toMinecraft());
                            // Paper end - Fix crash from invalid ingredient list
                        }
                        // CraftBukkit end
        """);
    }
}
