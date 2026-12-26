package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before MerchantMenu/quickMoveStack(Player, int)/if [3/10]", "after MerchantMenu/quickMoveStack(Player, int)/use this [2/6]",
            //?} else {
            /*"before MerchantMenu/quickMoveStack(Player, int)/if [3/10]", "head MerchantMenu/quickMoveStack(Player, int)/block [4/12]",
            *///?}
            """
                        if (!this.moveItemStackTo(itemstack1, 3, 39, true, true)) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("before MerchantMenu/quickMoveStack(Player, int)/call onQuickCraft", "after MerchantMenu/quickMoveStack(Player, int)/call playTradeSound", """
                        //  slot1.onQuickCraft(itemstack1, itemstack); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; moved to after the non-check moveItemStackTo call
                        // this.playTradeSound();
        """);
        source.insert("before MerchantMenu/quickMoveStack(Player, int)/call isEmpty", """
                    if (slot != 2) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; moved down for slot 2
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after MerchantMenu/quickMoveStack(Player, int)/use player",
            //?} else {
            /*"after MerchantMenu/quickMoveStack(Player, int)/call onTake",
            *///?}
            """
                    } // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; handle slot 2
                    if (slot == 2) { // is merchant result slot
                        slot1.onTake(player, itemstack1);
                        if (itemstack1.isEmpty()) {
                            slot1.set(ItemStack.EMPTY);
                            return ItemStack.EMPTY;
                        }

                        this.moveItemStackTo(itemstack1, 3, 39, true, false); // This should always succeed because it's checked above

                        slot1.onQuickCraft(itemstack1, itemstack);
                        this.playTradeSound();
                        slot1.set(ItemStack.EMPTY); // itemstack1 should ALWAYS be empty
                    }
                    // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
    }
}
