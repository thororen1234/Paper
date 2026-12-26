package io.papermc.paper.transforms.net.minecraft.world.item.trading;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ItemStack", """

        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe; // CraftBukkit
        """);
        source.insert("after MerchantRecipe/xp", """
            public boolean ignoreDiscounts; // Paper
            // CraftBukkit start
            private CraftMerchantRecipe bukkitHandle;

            public CraftMerchantRecipe asBukkit() {
                return (bukkitHandle == null) ? bukkitHandle = new CraftMerchantRecipe(this) : bukkitHandle;
            }

            public MerchantRecipe(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int uses, int maxUses, int experience, float priceMultiplier, CraftMerchantRecipe bukkit) {
                // Paper start - add ignoreDiscounts param
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, false, bukkit);
            }
            public MerchantRecipe(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int uses, int maxUses, int experience, float priceMultiplier, boolean ignoreDiscounts, CraftMerchantRecipe bukkit) {
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier, ignoreDiscounts);
                // Paper end
                this.bukkitHandle = bukkit;
            }
            // CraftBukkit end
        """);
        source.insert("tail MerchantRecipe/<init>(NBTTagCompound)", """
                this.ignoreDiscounts = nbttagcompound.getBoolean("Paper.IgnoreDiscounts"); // Paper
        """);
        source.replace("head MerchantRecipe/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float)", "tail MerchantRecipe/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float)", """
                // Paper start - add ignoreDiscounts param
                this(itemstack, itemstack1, itemstack2, i, j, k, f, false);
            }
            public MerchantRecipe(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int i, int j, int k, float f, boolean ignoreDiscounts) {
                this(itemstack, itemstack1, itemstack2, i, j, k, f, 0, ignoreDiscounts);
        """);
        source.insert("head MerchantRecipe/<init>(ItemStack, ItemStack, ItemStack, int, int, int, float, int)", """
                this(itemstack, itemstack1, itemstack2, i, j, k, f, l, false);
            }
            public MerchantRecipe(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int i, int j, int k, float f, int l, boolean ignoreDiscounts) {
                this.ignoreDiscounts = ignoreDiscounts;
                // Paper end
        """);
        source.insert("after MerchantRecipe/getBuyItem1()/i", """
                if (i <= 0) return ItemStack.b; // CraftBukkit - SPIGOT-5476
        """);
        source.replace("head MerchantRecipe/e()", "tail MerchantRecipe/e()", """
                this.demand = Math.max(0, this.demand + this.uses - (this.maxUses - this.uses)); // Paper
        """);
        source.insert("before MerchantRecipe/t()/return", """
                nbttagcompound.setBoolean("Paper.IgnoreDiscounts", this.ignoreDiscounts); // Paper
        """);
    }
}
