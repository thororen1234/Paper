package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComposterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.insert("after ComposterBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/iblockdata1", """
                        // Paper start - handle cancelled events
                        if (iblockdata1 == null) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("before ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/iblockdata1", "after ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/use org",
        //?} else if >= 1.20.6 {
        /*source.insert("after ComposterBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/iblockdata1", """
                        // Paper start - handle cancelled events
                        if (iblockdata1 == null) {
                            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
                        }
                        // Paper end
        """);
        source.replace("after ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/rand", "after ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/equal_to",
        *///?} else {
        /*source.insert("after ComposterBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/iblockdata1", """
                        // Paper start - handle cancelled events
                        if (iblockdata1 == null) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("after ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/rand", "after ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/equal_to",
        *///?}
            """
                    BlockState iblockdata1 = null; // Paper
                    if (false && (state == iblockdata1 || !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(user, pos, iblockdata1))) { // Paper - move event call into addItem
        """);
        source.insert("after ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/assignment", """
                    // Paper start - handle cancelled events
                    if (iblockdata1 == null) {
                        return state;
                    }
                    // Paper end
        """);
        source.insert("before ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack)", """
            @Nullable // Paper
        """);
        source.insert("before ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack, double)", """
            @Nullable // Paper - make it nullable
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack, double)/use f",
            //?} else {
            /*"ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack, double)/not_equal_to",
            *///?}
            """
                // Paper start - Add CompostItemEvent and EntityCompostItemEvent
                boolean willRaiseLevel = !((i != 0 || f <= 0.0F) && rand >= (double) f);
                final io.papermc.paper.event.block.CompostItemEvent event;
                if (entity == null) {
                    event = new io.papermc.paper.event.block.CompostItemEvent(org.bukkit.craftbukkit.block.CraftBlock.at(generatoraccess, blockposition), itemstack.getBukkitStack(), willRaiseLevel);
                } else {
                    event = new io.papermc.paper.event.entity.EntityCompostItemEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(generatoraccess, blockposition), itemstack.getBukkitStack(), willRaiseLevel);
                }
                if (!event.callEvent()) { // check for cancellation of entity event (non entity event can't be cancelled cause of hoppers)
                    return null;
                }
                willRaiseLevel = event.willRaiseLevel();

                if (!willRaiseLevel) {
                    // Paper end - Add CompostItemEvent and EntityCompostItemEvent
        """);
        source.insert("after ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack, double)/iblockdata1", """
                    // Paper start - move the EntityChangeBlockEvent here to avoid conflict later for the compost events
                    if (entity != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, iblockdata1)) {
                        return null;
                    }
                    // Paper end
        """);
        source.insert("after ComposterBlock/InputContainer/setChanged()/type_cast", """
                        // Paper start - Add CompostItemEvent and EntityCompostItemEvent
                        if (iblockdata == null) {
                            return;
                        }
                        // Paper end - Add CompostItemEvent and EntityCompostItemEvent
        """);
    }
}
