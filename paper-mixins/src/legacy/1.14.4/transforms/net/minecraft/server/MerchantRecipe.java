package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe; // CraftBukkit
        """);
        source.insert("after MerchantRecipe/xp", """
            // CraftBukkit start
            private CraftMerchantRecipe bukkitHandle;

            public CraftMerchantRecipe asBukkit() {
                return (bukkitHandle == null) ? bukkitHandle = new CraftMerchantRecipe(this) : bukkitHandle;
            }

            public MerchantRecipe(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int uses, int maxUses, int experience, float priceMultiplier, CraftMerchantRecipe bukkit) {
                this(itemstack, itemstack1, itemstack2, uses, maxUses, experience, priceMultiplier);
                this.bukkitHandle = bukkit;
            }
            // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.insert("after MerchantRecipe/getBuyItem1()/i", """
                if (i <= 0) return ItemStack.a; // CraftBukkit - SPIGOT-5476
        """);
        source.replace("head MerchantRecipe/e()", "tail MerchantRecipe/e()", """
                this.demand = Math.max(0, this.demand + this.uses - (this.maxUses - this.uses)); // Paper
        """);
        //?}
    }
}
