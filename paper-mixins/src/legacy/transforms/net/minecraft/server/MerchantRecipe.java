package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.insert("after package", """

        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe; // CraftBukkit
        """);
        //?} else {
        /*source.insert("after use javax", """
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe; // CraftBukkit
        """);
        *///?}
        source.insert("after MerchantRecipe/rewardExp", """
            // CraftBukkit start
            private CraftMerchantRecipe bukkitHandle;

            public CraftMerchantRecipe asBukkit() {
                return (bukkitHandle == null) ? bukkitHandle = new CraftMerchantRecipe(this) : bukkitHandle;
            }

            public MerchantRecipe(ItemStack itemstack, ItemStack itemstack1, ItemStack itemstack2, int i, int j, CraftMerchantRecipe bukkit) {
                this(itemstack, itemstack1, itemstack2, i, j);
                this.bukkitHandle = bukkit;
            }
            // CraftBukkit end
        """);
    }
}
