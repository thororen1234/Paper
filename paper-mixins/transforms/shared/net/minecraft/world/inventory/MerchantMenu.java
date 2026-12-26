package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after MerchantMenu/canRestock", """
                // CraftBukkit start
                private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftMerchantView view = null;
                private final Inventory inventory;

                @Override
                public org.bukkit.craftbukkit.inventory.view.CraftMerchantView getBukkitView() {
                    if (this.view == null) {
                        this.view = new org.bukkit.craftbukkit.inventory.view.CraftMerchantView(this.inventory.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventoryMerchant(this.trader, this.tradeContainer), this, this.trader);
                    }
                    return this.view;
                }
                // CraftBukkit end
            """);
        } else {
            source.insert("after MerchantMenu/onTradesChanged", """
                // CraftBukkit start
                private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftMerchantView view = null;
                private final Inventory inventory;

                @Override
                public org.bukkit.craftbukkit.inventory.view.CraftMerchantView getBukkitView() {
                    if (this.view == null) {
                        this.view = new org.bukkit.craftbukkit.inventory.view.CraftMerchantView(this.inventory.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventoryMerchant(this.trader, this.tradeContainer), this, this.trader);
                    }
                    return this.view;
                }
                // CraftBukkit end
            """);
            source.replace("MerchantMenu/<init>(int, Inventory, Merchant)/new MerchantContainer", """
                    this.tradeContainer = new MerchantContainer(merchant, this); // Paper - TradeResultUpdateEvent
            """);
        }
        source.insert("before MerchantMenu/<init>(int, Inventory, Merchant)/call addStandardInventorySlots", "        this.inventory = inventory; // CraftBukkit\n");
        source.insert("before MerchantMenu/stillValid(Player)/call stillValid", "        if (!checkReachable) return true; // Paper - checkReachable\n");
        source.replace("MerchantMenu/quickMoveStack(Player, int)/call moveItemStackTo [1/4]", """
                        if (!this.moveItemStackTo(stack, 3, 39, true, true)) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("before MerchantMenu/quickMoveStack(Player, int)/call onQuickCraft", "after MerchantMenu/quickMoveStack(Player, int)/call playTradeSound", """
                        // slot.onQuickCraft(stack, clicked); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; moved to after the non-check moveItemStackTo call
                        // this.playTradeSound();
        """);
        source.insert("before MerchantMenu/quickMoveStack(Player, int)/call isEmpty", """
                    if (slotIndex != 2) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; moved down for slot 2
        """);
        if (source.version().equals("26.3")) {
            source.insert("after MerchantMenu/quickMoveStack(Player, int)/call onTake", """
                        } // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; handle slot 2
                        if (slotIndex == 2) { // is merchant result slot
                            slot.onTake(player, stack);
                            if (stack.isEmpty()) {
                                slot.set(ItemStack.EMPTY);
                                return ItemStack.EMPTY;
                            }

                            this.moveItemStackTo(stack, 3, 39, true, false); // This should always succeed because it's checked above

                            slot.onQuickCraft(stack, clicked);
                            this.playTradeSound();
                            slot.set(ItemStack.EMPTY); // item should ALWAYS be empty
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
            """);
        } else {
            source.insert("after MerchantMenu/quickMoveStack(Player, int)/call onTake", """
                        } // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; handle slot 2
                        if (slotIndex == 2) { // is merchant result slot
                            slot.setChanged(); // refresh the offer before taking the trade, as vanilla does, so the trader still answers it
                            slot.onTake(player, stack);
                            if (stack.isEmpty()) {
                                slot.set(ItemStack.EMPTY);
                                return ItemStack.EMPTY;
                            }

                            this.moveItemStackTo(stack, 3, 39, true, false); // This should always succeed because it's checked above

                            slot.onQuickCraft(stack, clicked);
                            this.playTradeSound();
                            slot.set(ItemStack.EMPTY); // item should ALWAYS be empty
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
            """);
        }
        source.replace("MerchantMenu/playTradeSound()/call isClientSide", """
                if (!this.trader.isClientSide() && this.trader instanceof Entity) { // CraftBukkit - SPIGOT-5035
        """);
    }
}
