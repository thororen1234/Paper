package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantOffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MerchantOffer/xp", """
            public boolean ignoreDiscounts; // Paper
        """);
        //? if >= 1.18.2 {
        source.replace("head MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float, int, CraftMerchantRecipe)", "after MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float, int, CraftMerchantRecipe)/call this", """
                // Paper start - add ignoreDiscounts param
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, demand, false, bukkit);
            }
            public MerchantOffer(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int uses, int maxUses, int experience, float priceMultiplier, boolean ignoreDiscounts, CraftMerchantRecipe bukkit) {
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, 0, ignoreDiscounts, bukkit);
            }
            public MerchantOffer(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int uses, int maxUses, int experience, float priceMultiplier, int demand, boolean ignoreDiscounts, CraftMerchantRecipe bukkit) {
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, demand, ignoreDiscounts);
                // Paper end
        """);
        //?} else {
        /*source.replace("head MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float, CraftMerchantRecipe)", "after MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float, CraftMerchantRecipe)/call this", """
                // Paper start - add ignoreDiscounts param
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, false, bukkit);
            }
            public MerchantOffer(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int uses, int maxUses, int experience, float priceMultiplier, boolean ignoreDiscounts, CraftMerchantRecipe bukkit) {
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, 0, ignoreDiscounts);
                // Paper end
        """);
        *///?}
        source.insert("tail MerchantOffer/<init>(CompoundTag)", """
                this.ignoreDiscounts = nbt.getBoolean("Paper.IgnoreDiscounts"); // Paper
        """);
        source.replace("head MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float)", "tail MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float)", """
                // Paper start - add ignoreDiscounts param
                this(firstBuyItem, secondBuyItem, sellItem, uses, maxUses, merchantExperience, priceMultiplier, false);
            }
            public MerchantOffer(ItemStack firstBuyItem, ItemStack secondBuyItem, ItemStack sellItem, int uses, int maxUses, int merchantExperience, float priceMultiplier, boolean ignoreDiscounts) {
                this(firstBuyItem, secondBuyItem, sellItem, uses, maxUses, merchantExperience, priceMultiplier, 0, ignoreDiscounts);
        """);
        source.insert("head MerchantOffer/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float, int)", """
                this(firstBuyItem, secondBuyItem, sellItem, uses, maxUses, merchantExperience, priceMultiplier, demandBonus, false);
            }
            public MerchantOffer(ItemStack firstBuyItem, ItemStack secondBuyItem, ItemStack sellItem, int uses, int maxUses, int merchantExperience, float priceMultiplier, int demandBonus, boolean ignoreDiscounts) {
                this.ignoreDiscounts = ignoreDiscounts;
                // Paper end
        """);
        source.replace("head MerchantOffer/updateDemand()", "tail MerchantOffer/updateDemand()", """
                this.demand = Math.max(0, this.demand + this.uses - (this.maxUses - this.uses)); // Paper
        """);
        source.insert("before MerchantOffer/createTag()/return", """
                nbttagcompound.putBoolean("Paper.IgnoreDiscounts", this.ignoreDiscounts); // Paper
        """);
        //? if < 1.18.2 {
        /*source.insert("before MerchantOffer/take(ItemStack, ItemStack)/call getCostA", """
                    if (!this.getCostA().isEmpty()) // Paper
        """);
        *///?}
    }
}
