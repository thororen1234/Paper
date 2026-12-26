package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractVillager/getOffers()", """
            // Paper start
            public void resetOffers() {
                this.offers = new MerchantOffers();
                this.updateTrades();
            }
            // Paper end

        """);
        source.insert("before AbstractVillager/notifyTrade(MerchantOffer)", """
            // Paper start
            @Override
            public void processTrade(MerchantOffer recipe, @Nullable io.papermc.paper.event.player.PlayerPurchaseEvent event) { // The MerchantRecipe passed in here is the one set by the PlayerPurchaseEvent
                if (event == null || event.willIncreaseTradeUses()) {
                    recipe.increaseUses();
                }
                if (event == null || event.isRewardingExp()) {
                    this.rewardTradeXp(recipe);
                }
                this.notifyTrade(recipe);
            }
            // Paper end

        """);
        source.replace("after AbstractVillager/notifyTrade(MerchantOffer)/offer", "before AbstractVillager/notifyTrade(MerchantOffer)/assignment", """
                // offer.increaseUses(); // Paper - handled in processTrade
        """);
        source.replace("after AbstractVillager/notifyTrade(MerchantOffer)/assignment", "before AbstractVillager/notifyTrade(MerchantOffer)/if", """
                // this.rewardTradeXp(offer); // Paper - handled in processTrade
        """);
        source.replace("AbstractVillager/addOffersFromItemListings(MerchantOffers, VillagerTrades.ItemListing[], int)/call getRecipe", """
                            // Paper start
                            final CraftMerchantRecipe craftMerchantRecipe = CraftMerchantRecipe.fromBukkit(event.getRecipe());
                            if (craftMerchantRecipe.getIngredients().isEmpty()) return;
                            recipeList.add(craftMerchantRecipe.toMinecraft());
                            // Paper end
        """);
    }
}
