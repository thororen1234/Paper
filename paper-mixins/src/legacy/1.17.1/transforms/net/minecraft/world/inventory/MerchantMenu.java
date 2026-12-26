package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MerchantMenu/quickMoveStack(Player, int)/if [3/10]", "head MerchantMenu/quickMoveStack(Player, int)/block [4/12]", """
                        if (!this.moveItemStackTo(itemstack1, 3, 39, true, true)) { // Paper
        """);
        source.replace("before MerchantMenu/quickMoveStack(Player, int)/call onQuickCraft", "after MerchantMenu/quickMoveStack(Player, int)/call playTradeSound", """
                        // slot.onQuickCraft(itemstack1, itemstack); // Paper - moved to after the non-check moveItemStackTo call
                        // this.playTradeSound();
        """);
        source.insert("before MerchantMenu/quickMoveStack(Player, int)/call isEmpty", """
                    if (index != 2) { // Paper - moved down for slot 2
        """);
        source.insert("after MerchantMenu/quickMoveStack(Player, int)/call onTake", """
                    } // Paper start - handle slot 2
                    if (index == 2) { // is merchant result slot
                        slot.onTake(player, itemstack1);
                        if (itemstack1.isEmpty()) {
                            slot.set(ItemStack.EMPTY);
                            return ItemStack.EMPTY;
                        }

                        this.moveItemStackTo(itemstack1, 3, 39, true, false); // This should always succeed because it's checked above

                        slot.onQuickCraft(itemstack1, itemstack);
                        this.playTradeSound();
                        slot.set(ItemStack.EMPTY); // itemstack1 should ALWAYS be empty
                    }
                    // Paper end
        """);
    }
}
