package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HangingSignItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HangingSignItem/updateCustomBlockEntityTag(BlockPos, Level, Player, ItemStack, BlockState)/var8", """
                    // Paper start - moved in ItemStack use handler for events cancellation
                    /*BlockEntity var8 = world.getBlockEntity(pos);
        """);
        source.replace("after HangingSignItem/updateCustomBlockEntityTag(BlockPos, Level, Player, ItemStack, BlockState)/call openTextEdit", "after HangingSignItem/updateCustomBlockEntityTag(BlockPos, Level, Player, ItemStack, BlockState)/if [2/2]", """
                    }*/
                    SignItem.openSign = pos;
                    // Paper end
        """);
    }
}
