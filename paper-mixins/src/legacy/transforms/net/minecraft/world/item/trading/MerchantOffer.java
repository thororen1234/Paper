package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantOffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MerchantOffer/access xp", """
                // Paper start
                }), Codec.BOOL.lenientOptionalFieldOf("Paper.IgnoreDiscounts", false).forGetter((merchantrecipe) -> {
                    return merchantrecipe.ignoreDiscounts;
                // Paper end
        """);
        source.insert("after MerchantOffer/xp", """
            public boolean ignoreDiscounts; // Paper - Add ignore discounts API
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int, CraftMerchantRecipe)", "after MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int, CraftMerchantRecipe)/uses",
            //?} else {
            /*"before MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int, CraftMerchantRecipe)", "head MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int, CraftMerchantRecipe)",
            *///?}
            """
            public MerchantOffer(ItemCost baseCostA, Optional<ItemCost> costB, ItemStack result, int uses, int maxUses, int experience, float priceMultiplier, int demand, final boolean ignoreDiscounts, CraftMerchantRecipe bukkit) { // Paper
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int, CraftMerchantRecipe)/assignment",
            //?} else {
            /*"after MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int, CraftMerchantRecipe)/call this",
            *///?}
            """
                this.ignoreDiscounts = ignoreDiscounts; // Paper
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)", "after MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)/uses",
            //?} else {
            /*"before MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)", "head MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)",
            *///?}
            """
            private MerchantOffer(ItemCost firstBuyItem, Optional<ItemCost> secondBuyItem, ItemStack sellItem, int uses, int maxUses, boolean rewardingPlayerExperience, int specialPrice, int demandBonus, float priceMultiplier, int merchantExperience, final boolean ignoreDiscounts) { // Paper
        """);
        source.insert("tail MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)", """
                this.ignoreDiscounts = ignoreDiscounts; // Paper
        """);
        source.replace("head MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int)", "tail MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int)", """
                this(firstBuyItem, secondBuyItem, sellItem, uses, maxUses, true, 0, demandBonus, priceMultiplier, merchantExperience, false); // Paper
        """);
        source.replace("head MerchantOffer/<init>(MerchantOffer)", "tail MerchantOffer/<init>(MerchantOffer)", """
                this(offer.baseCostA, offer.costB, offer.result.copy(), offer.uses, offer.maxUses, offer.rewardExp, offer.specialPriceDiff, offer.demand, offer.priceMultiplier, offer.xp, offer.ignoreDiscounts); // Paper
        """);
        source.replace("head MerchantOffer/updateDemand()", "tail MerchantOffer/updateDemand()", """
                this.demand = Math.max(0, this.demand + this.uses - (this.maxUses - this.uses)); // Paper - Fix MC-163962
        """);
    }
}
