package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillagerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftMerchant;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.AbstractVillager;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.15.2 {
            "before EntityVillagerAbstract/bx",
            //?} else {
            /*"before EntityVillagerAbstract/bA",
            *///?}
            """
            // CraftBukkit start
            private CraftMerchant craftMerchant;

            @Override
            public CraftMerchant getCraftMerchant() {
                return (craftMerchant == null) ? craftMerchant = new CraftMerchant(this) : craftMerchant;
            }
            // CraftBukkit end
        """);
        source.replace("after EntityVillagerAbstract/trades", "after EntityVillagerAbstract/inventory", """
            private final InventorySubcontainer inventory = new InventorySubcontainer(8, (org.bukkit.craftbukkit.entity.CraftAbstractVillager) this.getBukkitEntity()); // CraftBukkit add argument
        """);
        //? if >= 1.15.2 {
        source.insert("before EntityVillagerAbstract/eq()", """
            public final int getUnhappy() { return eq(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityVillagerAbstract/s(int)", """
            public final void setUnhappy(int i) { s(i); } // Paper - OBFHELPER
        """);
        //?}
        source.replace("after EntityVillagerAbstract/a(MerchantRecipeList, VillagerTrades.IMerchantRecipeOption[], int)/not_equal_to", "after EntityVillagerAbstract/a(MerchantRecipeList, VillagerTrades.IMerchantRecipeOption[], int)/use merchantrecipelist", """
                        // CraftBukkit start
                        VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((AbstractVillager) getBukkitEntity(), merchantrecipe.asBukkit());
                        // Suppress during worldgen
                        if (this.valid) {
                            Bukkit.getPluginManager().callEvent(event);
                        }
                        if (!event.isCancelled()) {
                            merchantrecipelist.add(CraftMerchantRecipe.fromBukkit(event.getRecipe()).toMinecraft());
                        }
                        // CraftBukkit end
        """);
    }
}
