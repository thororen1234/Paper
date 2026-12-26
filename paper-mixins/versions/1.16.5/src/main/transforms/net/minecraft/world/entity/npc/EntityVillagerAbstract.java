package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillagerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityVillagerAbstract", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftMerchant;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.AbstractVillager;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        // CraftBukkit end
        // Paper start
        import io.papermc.paper.event.player.PlayerTradeEvent;
        // Paper end

        """);
        source.insert("before EntityVillagerAbstract/bp", """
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
        source.insert("before EntityVillagerAbstract/eK()", """
            public final int getUnhappy() { return eK(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityVillagerAbstract/s(int)", """
            public final void setUnhappy(int i) { s(i); } // Paper - OBFHELPER
        """);
        source.insert("before EntityVillagerAbstract/getOffers()", """
            // Paper start
            public void resetOffers() {
                this.trades = new MerchantRecipeList();
                this.updateTrades();
            }
            // Paper end

        """);
        source.replace("after EntityVillagerAbstract/a(MerchantRecipe)/modifiers", "before EntityVillagerAbstract/a(MerchantRecipe)/if", """
                // Paper - moved down
                // Paper start
        """);
        source.replace("EntityVillagerAbstract/a(MerchantRecipe)/call a", """
                    PlayerTradeEvent event = new PlayerTradeEvent(((EntityPlayer) this.tradingPlayer).getBukkitEntity(), (AbstractVillager) this.getBukkitEntity(), merchantrecipe.asBukkit(), true, true);
                    event.callEvent();
                    if (!event.isCancelled()) {
                        MerchantRecipe recipe = CraftMerchantRecipe.fromBukkit(event.getTrade()).toMinecraft();
                        if (event.willIncreaseTradeUses()) recipe.increaseUses();
                        this.setAmbientSoundTime(-getAmbientSoundInterval());
                        if (event.isRewardingExp()) this.rewardTradeXp(recipe);
                        CriterionTriggers.s.a((EntityPlayer) this.tradingPlayer, this, recipe.getSellingItem());
                    }
                } else {
                    merchantrecipe.increaseUses();
                    this.setAmbientSoundTime(-getAmbientSoundInterval());
                    this.rewardTradeXp(merchantrecipe);
        """);
        source.replace("after EntityVillagerAbstract/a(MerchantRecipe)/if", "tail EntityVillagerAbstract/a(MerchantRecipe)", """
                // Paper end
        """);
        source.replace("tail EntityVillagerAbstract/b(MerchantRecipe)", "head EntityVillagerAbstract/b(MerchantRecipe)", """
            protected abstract void b(MerchantRecipe merchantrecipe); public void rewardTradeXp(MerchantRecipe merchantrecipe) { this.b(merchantrecipe); } // Paper - OBFHELPER
        """);
        source.insert("tail EntityVillagerAbstract/eW()", """
            protected final void updateTrades() { eW(); } // Paper - OBFHELPER
        """);
        source.replace("after EntityVillagerAbstract/a(MerchantRecipeList, VillagerTrades.IMerchantRecipeOption[], int)/not_equal_to", "after EntityVillagerAbstract/a(MerchantRecipeList, VillagerTrades.IMerchantRecipeOption[], int)/use merchantrecipelist", """
                        // CraftBukkit start
                        VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((AbstractVillager) getBukkitEntity(), merchantrecipe.asBukkit());
                        // Suppress during worldgen
                        if (this.valid) {
                            Bukkit.getPluginManager().callEvent(event);
                        }
                        if (!event.isCancelled()) {
                            // Paper start
                            final CraftMerchantRecipe craftMerchantRecipe = CraftMerchantRecipe.fromBukkit(event.getRecipe());
                            if (craftMerchantRecipe.getIngredients().isEmpty()) return;
                            merchantrecipelist.add(craftMerchantRecipe.toMinecraft());
                            // Paper end
                        }
                        // CraftBukkit end
        """);
    }
}
