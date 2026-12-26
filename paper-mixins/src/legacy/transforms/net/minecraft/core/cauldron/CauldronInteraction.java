package io.papermc.paper.transforms.net.minecraft.core.cauldron;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronInteraction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronInteraction/bootStrap()/call defaultBlockState", """
                            if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, Blocks.WATER_CAULDRON.defaultBlockState(), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronInteraction/bootStrap()/call cycle",
        //? if >= 1.20.6 {
            """
                                if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, iblockdata.cycle(LayeredCauldronBlock.LEVEL), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        //?} else {
        /*    """
                            if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, iblockdata.cycle(LayeredCauldronBlock.LEVEL), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        *///?}
        source.replace("CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/call changeLevel", """
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.CAULDRON.defaultBlockState(), player, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/call changeLevel", """
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, state, player, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
    }
}
