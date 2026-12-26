package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.20.6 {
            "after BlockItem/place(BlockPlaceContext)/if [3/9]",
            //?} else {
            /*"after BlockItem/place(BlockPlaceContext)/if [3/10]",
            *///?}
            """
                        final org.bukkit.block.BlockState oldBlockstate = blockstate != null ? blockstate : org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(blockactioncontext1.getLevel(), blockactioncontext1.getClickedPos()); // Paper - Reset placed block on exception
        """);
        source.insert("after BlockItem/place(BlockPlaceContext)/call updateBlockStateFromTag", """
                                // Paper start - Reset placed block on exception
                                try {
        """);
        source.insert("before BlockItem/place(BlockPlaceContext)/call setPlacedBy", """
                                } catch (Exception e) {
                                    oldBlockstate.update(true, false);
                                    if (entityhuman instanceof ServerPlayer player) {
                                        org.apache.logging.log4j.LogManager.getLogger().error("Player {} tried placing invalid block", player.getScoreboardName(), e);
                                        player.getBukkitEntity().kickPlayer("Packet processing error");
                                        return InteractionResult.FAIL;
                                    }
                                    throw e; // Rethrow exception if not placed by a player
                                }
                                // Paper end - Reset placed block on exception
        """);
        source.replace(
            //? if >= 1.20.6 {
            "before BlockItem/place(BlockPlaceContext)/if [10/11]", "before BlockItem/place(BlockPlaceContext)/call updateInventory",
            //?} else {
            /*"before BlockItem/place(BlockPlaceContext)/if [10/12]", "before BlockItem/place(BlockPlaceContext)/call updateInventory",
            *///?}
            """
                                        if (true) { // Paper - if the event is called here, the inventory should be updated
        """);
        source.replace("after BlockItem/place(BlockPlaceContext)/soundeffecttype", "before BlockItem/place(BlockPlaceContext)/call of", """

                            if (entityhuman == null) world.playSound(entityhuman, blockposition, this.getPlaceSound(iblockdata1), net.minecraft.sounds.SoundSource.BLOCKS, (soundeffecttype.getVolume() + 1.0F) / 2.0F, soundeffecttype.getPitch() * 0.8F); // Paper - Fix block place logic; reintroduce this for the dispenser (i.e the shulker)
        """);
        source.replace("before BlockItem/canPlace(BlockPlaceContext, BlockState)/defaultReturn", "before BlockItem/canPlace(BlockPlaceContext, BlockState)/player", """
                Level world = context.getLevel(); // Paper - Cancel hit for vanished players
                boolean defaultReturn = (!this.mustSurvive() || state.canSurvive(context.getLevel(), context.getClickedPos())) && world.checkEntityCollision(state, entityhuman, voxelshapecollision, context.getClickedPos(), true); // Paper - Cancel hit for vanished players
        """);
        source.replace("BlockItem/canPlace(BlockPlaceContext, BlockState)/event", """
                BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(context.getLevel(), context.getClickedPos()), player, CraftBlockData.fromData(state), defaultReturn, org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(context.getHand())); // Paper - Expose hand in BlockCanBuildEvent
        """);
    }
}
