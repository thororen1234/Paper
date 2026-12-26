package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantOffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MerchantOffer/access xp", """
                        , Codec.BOOL.lenientOptionalFieldOf("Paper.IgnoreDiscounts", false).forGetter(merchantOffer -> merchantOffer.ignoreDiscounts) // Paper
        """);
        source.insert("after MerchantOffer/xp", """
            public boolean ignoreDiscounts; // Paper - Add ignore discounts API

            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftMerchantRecipe bukkitHandle;

            public org.bukkit.craftbukkit.inventory.CraftMerchantRecipe asBukkit() {
                return (this.bukkitHandle == null) ? this.bukkitHandle = new org.bukkit.craftbukkit.inventory.CraftMerchantRecipe(this) : this.bukkitHandle;
            }

            public MerchantOffer(ItemCost baseCostA, Optional<ItemCost> costB, ItemStack result, int uses, int maxUses, int experience, float priceMultiplier, int demand, final boolean ignoreDiscounts, org.bukkit.craftbukkit.inventory.CraftMerchantRecipe bukkit) { // Paper
                this(baseCostA, costB, result, uses, maxUses, experience, priceMultiplier, demand);
                this.ignoreDiscounts = ignoreDiscounts; // Paper
                this.bukkitHandle = bukkit;
            }
            // CraftBukkit end
        """);
        source.insert("before MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)/block", """
                , final boolean ignoreDiscounts // Paper
        """);
        source.insert("tail MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, boolean, int, int, float, int)", """
                this.ignoreDiscounts = ignoreDiscounts; // Paper
        """);
        source.replace("head MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int)", "tail MerchantOffer/<init>(ItemCost, Optional<ItemCost>, ItemStack, int, int, int, float, int)", """
                this(baseCostA, costB, result, _uses, maxUses, true, 0, demand, priceMultiplier, xp, false); // Paper
        """);
        source.insert("after MerchantOffer/<init>(MerchantOffer)/access xp", """
                    , other.ignoreDiscounts // Paper
        """);
        source.replace("head MerchantOffer/updateDemand()", "tail MerchantOffer/updateDemand()", """
                this.demand = Math.max(0, this.demand + this.uses - (this.maxUses - this.uses)); // Paper - Fix MC-163962
        """);
        source.replace("MerchantOffer/take(ItemStack, ItemStack)/call getCostA", """
                    // CraftBukkit start
                    if (!this.getCostA().isEmpty()) {
                        playerOfferA.shrink(this.getCostA().getCount());
                    }
                    // CraftBukkit end
        """);
    }
}
