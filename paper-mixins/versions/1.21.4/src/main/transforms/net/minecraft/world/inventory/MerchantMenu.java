package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MerchantMenu/canRestock", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftMerchantView bukkitEntity = null;
            private Inventory player;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftMerchantView getBukkitView() {
                if (this.bukkitEntity == null) {
                    this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftMerchantView(this.player.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventoryMerchant(this.trader, this.tradeContainer), this, this.trader);
                }
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before MerchantMenu/<init>(int, Inventory, Merchant)/call addStandardInventorySlots", """
                this.player = playerInventory; // CraftBukkit - save player
        """);
        source.replace("before MerchantMenu/quickMoveStack(Player, int)/if [3/10]", "after MerchantMenu/quickMoveStack(Player, int)/use item [2/9]", """
                        if (!this.moveItemStackTo(item, 3, 39, true, true)) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("before MerchantMenu/quickMoveStack(Player, int)/call onQuickCraft", "after MerchantMenu/quickMoveStack(Player, int)/call playTradeSound", """
                        // slot.onQuickCraft(item, itemStack); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; moved to after the non-check moveItemStackTo call
                        // this.playTradeSound();
        """);
        source.insert("before MerchantMenu/quickMoveStack(Player, int)/call isEmpty", """
                    if (index != 2) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; moved down for slot 2
        """);
        source.insert("after MerchantMenu/quickMoveStack(Player, int)/use player", """
                    } // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; handle slot 2
                    if (index == 2) { // is merchant result slot
                        slot.onTake(player, item);
                        if (item.isEmpty()) {
                            slot.set(ItemStack.EMPTY);
                            return ItemStack.EMPTY;
                        }

                        this.moveItemStackTo(item, 3, 39, true, false); // This should always succeed because it's checked above

                        slot.onQuickCraft(item, itemStack);
                        this.playTradeSound();
                        slot.set(ItemStack.EMPTY); // item should ALWAYS be empty
                    }
                    // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("head MerchantMenu/playTradeSound()", "after MerchantMenu/playTradeSound()/parenthesized", """
                if (!this.trader.isClientSide() && this.trader instanceof Entity) { // CraftBukkit - SPIGOT-5035
        """);
    }
}
