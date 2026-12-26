package io.papermc.paper.transforms.net.minecraft.world.entity.npc.villager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractVillager/inventory", """
            private final SimpleContainer inventory = new SimpleContainer(8, (org.bukkit.craftbukkit.entity.CraftAbstractVillager) this.getBukkitEntity()); // CraftBukkit - add argument
        """);
        source.insert("before AbstractVillager/getOffers()", """
            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftMerchant getCraftMerchant() {
                return (org.bukkit.craftbukkit.entity.CraftAbstractVillager) this.getBukkitEntity();
            }
            // CraftBukkit end

            // Paper start - Villager#resetOffers
            public void resetOffers() {
                this.offers = new MerchantOffers();
                this.updateTrades((ServerLevel) this.level());
            }
            // Paper end - Villager#resetOffers

        """);
        source.insert("before AbstractVillager/notifyTrade(MerchantOffer)", """
            // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
            @Override
            public void processTrade(MerchantOffer offer, io.papermc.paper.event.player.@Nullable PlayerPurchaseEvent event) { // The MerchantRecipe passed in here is the one set by the PlayerPurchaseEvent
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
        source.insert("before AbstractVillager/addOffersFromTradeSet(ServerLevel, MerchantOffers, ResourceKey<TradeSet>)/call getOptional", """
                // Paper start - More vanilla friendly methods to update trades
                addOffersFromTradeSet(level, offers, resourceKey, -1);
            }
            protected void addOffersFromTradeSet(final ServerLevel level, final MerchantOffers offers, final ResourceKey<TradeSet> resourceKey, int offerCount) {
                // Paper end - More vanilla friendly methods to update trades
        """);
        source.replace("AbstractVillager/addOffersFromTradeSet(ServerLevel, MerchantOffers, ResourceKey<TradeSet>)/call calculateNumberOfTrades", """
                    int numberOfOffers = offerCount != -1 ? offerCount : tradeSet.calculateNumberOfTrades(lootContext); // Paper - More vanilla friendly methods to update trades
        """);
        source.replace("AbstractVillager/addOffersFromTradeSet(ServerLevel, MerchantOffers, ResourceKey<TradeSet>)/call addOffersFromItemListings", """
                        addOffersFromItemListings(lootContext, offers, tradeSet.trades(), numberOfOffers, this); // Paper - pass villager
        """);
        source.replace("AbstractVillager/addOffersFromTradeSet(ServerLevel, MerchantOffers, ResourceKey<TradeSet>)/call addOffersFromItemListingsWithoutDuplicates", """
                        addOffersFromItemListingsWithoutDuplicates(lootContext, offers, tradeSet.trades(), numberOfOffers, this); // Paper - pass villager
        """);
        source.replace("AbstractVillager/addOffersFromItemListings(LootContext, MerchantOffers, HolderSet<VillagerTrade>, int)/lootContext", """
                final LootContext lootContext, final MerchantOffers merchantOffers, final HolderSet<VillagerTrade> potentialOffers, final int numberOfOffers, AbstractVillager villager // Paper
        """);
        source.replace("AbstractVillager/addOffersFromItemListings(LootContext, MerchantOffers, HolderSet<VillagerTrade>, int)/call add", """
                        tryAcquireTrade(villager, merchantOffers, offer); // Paper
        """);
        source.replace("AbstractVillager/addOffersFromItemListingsWithoutDuplicates(LootContext, MerchantOffers, HolderSet<VillagerTrade>, int)/lootContext", """
                final LootContext lootContext, final MerchantOffers merchantOffers, final HolderSet<VillagerTrade> potentialOffers, final int numberOfOffers, final AbstractVillager villager // Paper
        """);
        source.replace("AbstractVillager/addOffersFromItemListingsWithoutDuplicates(LootContext, MerchantOffers, HolderSet<VillagerTrade>, int)/call add", """
                        tryAcquireTrade(villager, merchantOffers, offer); // Paper
        """);
        if (source.version().equals("26.3")) {
            source.insert("before AbstractVillager/getRopeHoldPosition(float)", """
                // Paper start
                private static void tryAcquireTrade(final AbstractVillager villager, final MerchantOffers merchantOffers, MerchantOffer offer) {
                    // CraftBukkit start
                    org.bukkit.event.entity.VillagerAcquireTradeEvent event = new org.bukkit.event.entity.VillagerAcquireTradeEvent((org.bukkit.entity.AbstractVillager) villager.getBukkitEntity(), offer.asBukkit());
                    // Suppress during worldgen
                    if (villager.valid) {
                        event.callEvent();
                    }
                    if (!event.isCancelled()) {
                        // Paper start - Fix crash from invalid ingredient list
                        final org.bukkit.craftbukkit.inventory.CraftMerchantRecipe craftMerchantRecipe = org.bukkit.craftbukkit.inventory.CraftMerchantRecipe.fromBukkit(event.getRecipe());
                        if (craftMerchantRecipe.getIngredients().isEmpty()) return;
                        merchantOffers.add(craftMerchantRecipe.toMinecraft());
                        // Paper end - Fix crash from invalid ingredient list
                    }
                    // CraftBukkit end
                }
                // Paper end

            """);
        } else {
            source.insert("before AbstractVillager/canShearEquipment(Player)", """
                // Paper start
                private static void tryAcquireTrade(final AbstractVillager villager, final MerchantOffers merchantOffers, MerchantOffer offer) {
                    // CraftBukkit start
                    org.bukkit.event.entity.VillagerAcquireTradeEvent event = new org.bukkit.event.entity.VillagerAcquireTradeEvent((org.bukkit.entity.AbstractVillager) villager.getBukkitEntity(), offer.asBukkit());
                    // Suppress during worldgen
                    if (villager.valid) {
                        event.callEvent();
                    }
                    if (!event.isCancelled()) {
                        // Paper start - Fix crash from invalid ingredient list
                        final org.bukkit.craftbukkit.inventory.CraftMerchantRecipe craftMerchantRecipe = org.bukkit.craftbukkit.inventory.CraftMerchantRecipe.fromBukkit(event.getRecipe());
                        if (craftMerchantRecipe.getIngredients().isEmpty()) return;
                        merchantOffers.add(craftMerchantRecipe.toMinecraft());
                        // Paper end - Fix crash from invalid ingredient list
                    }
                    // CraftBukkit end
                }
                // Paper end

            """);
        }
    }
}
