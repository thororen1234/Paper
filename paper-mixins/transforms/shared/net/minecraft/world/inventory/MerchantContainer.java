package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after MerchantContainer/futureXp", """
                // CraftBukkit start - add fields and methods
                public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
                private int maxStack = MAX_STACK;

                public java.util.List<ItemStack> getContents() {
                    return this.itemStacks;
                }

                public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    this.transaction.add(player);
                }

                public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    this.transaction.remove(player);
                    this.merchant.setTradingPlayer(null); // SPIGOT-4860
                }

                public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                    return this.transaction;
                }

                @Override
                public int getMaxStackSize() {
                    return this.maxStack;
                }

                public void setMaxStackSize(int size) {
                    this.maxStack = size;
                }

                public org.bukkit.inventory.@Nullable InventoryHolder getOwner() {
                    return (this.merchant instanceof net.minecraft.world.entity.npc.villager.AbstractVillager villager) ? (org.bukkit.craftbukkit.entity.CraftAbstractVillager) villager.getBukkitEntity() : null;
                }

                @Override
                public org.bukkit.@Nullable Location getLocation() {
                    return (this.merchant instanceof net.minecraft.world.entity.npc.villager.AbstractVillager villager) ? villager.getBukkitEntity().getLocation() : null; // Paper - Fix inventories returning null Locations
                }
                // CraftBukkit end
            """);
        } else {
            source.insert("after MerchantContainer/futureXp", """
                private final MerchantMenu menu; // Paper - TradeResultUpdateEvent
                // CraftBukkit start - add fields and methods
                public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
                private int maxStack = MAX_STACK;
            """);
            source.replace("MerchantContainer/<init>(Merchant)/villager", """
                public java.util.List<ItemStack> getContents() {
                    return this.itemStacks;
                }

                public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    this.transaction.add(player);
                }

                public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    this.transaction.remove(player);
                    this.merchant.setTradingPlayer(null); // SPIGOT-4860
                }

                public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                    return this.transaction;
                }

                @Override
                public int getMaxStackSize() {
                    return this.maxStack;
                }

                public void setMaxStackSize(int size) {
                    this.maxStack = size;
                }

                public org.bukkit.inventory.@Nullable InventoryHolder getOwner() {
                    return (this.merchant instanceof net.minecraft.world.entity.npc.villager.AbstractVillager villager) ? (org.bukkit.craftbukkit.entity.CraftAbstractVillager) villager.getBukkitEntity() : null;
                }

                @Override
                public org.bukkit.@Nullable Location getLocation() {
                    return (this.merchant instanceof net.minecraft.world.entity.npc.villager.AbstractVillager villager) ? villager.getBukkitEntity().getLocation() : null; // Paper - Fix inventories returning null Locations
                }
                // CraftBukkit end

                // Paper start - TradeResultUpdateEvent
                public MerchantContainer(final Merchant villager, final MerchantMenu menu) {
                    this.menu = menu;
                    // Paper end - TradeResultUpdateEvent
            """);
            source.insert("before MerchantContainer/updateSellItem()/block [5/9]", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.callTradeResultUpdateEvent(this.menu, this); // Paper - TradeResultUpdateEvent
            """);
            source.insert("before MerchantContainer/updateSellItem()/call getItem", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.callTradeResultUpdateEvent(this.menu, this); // Paper - TradeResultUpdateEvent
            """);
        }
    }
}
