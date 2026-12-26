package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComposterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComposterBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/not_equal_to", """
                        // Paper start - handle cancelled events
                        if (blockState == null) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/use pos", """
                    // CraftBukkit start
                    double rand = level.getRandom().nextDouble();
                    BlockState blockState = null; // Paper
                    if (false && (state == blockState || !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, blockState))) { // Paper - move event call into addItem
                        return state;
                    }
                    blockState = ComposterBlock.addItem(entity, state, level, pos, stack, rand);
                    // Paper start - handle cancelled events
                    if (blockState == null) {
                        return state;
                    }
                    // Paper end
                    // CraftBukkit end
        """);
        source.insert("head ComposterBlock/extractProduce(Entity, BlockState, Level, BlockPos)", """
                // CraftBukkit start
                if (entity != null && !(entity instanceof Player)) {
                    BlockState iblockdata1 = ComposterBlock.empty(entity, state, org.bukkit.craftbukkit.util.DummyGeneratorAccess.INSTANCE, pos);
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, iblockdata1)) {
                        return state;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack)", """
            @Nullable // Paper
        """);
        source.insert("head ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack)", """
                // CraftBukkit start
                return ComposterBlock.addItem(entity, state, level, pos, stack, level.getRandom().nextDouble());
            }
            @Nullable // Paper - make it nullable
            static BlockState addItem(@Nullable Entity entity, BlockState state, LevelAccessor level, BlockPos pos, ItemStack stack, double rand) {
        """);
        source.replace("ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack)/less_than", """
                // Paper start - Add CompostItemEvent and EntityCompostItemEvent
                boolean willRaiseLevel = !((levelValue != 0 || _float <= 0.0F) && rand >= (double) _float);
                final io.papermc.paper.event.block.CompostItemEvent event;
                if (entity == null) {
                    event = new io.papermc.paper.event.block.CompostItemEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), stack.getBukkitStack(), willRaiseLevel);
                } else {
                    event = new io.papermc.paper.event.entity.EntityCompostItemEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), stack.getBukkitStack(), willRaiseLevel);
                }
                if (!event.callEvent()) { // check for cancellation of entity event (non entity event can't be cancelled cause of hoppers)
                    return null;
                }
                willRaiseLevel = event.willRaiseLevel();

                if (!willRaiseLevel) {
                    // Paper end - Add CompostItemEvent and EntityCompostItemEvent
        """);
        source.insert("before ComposterBlock/addItem(Entity, BlockState, LevelAccessor, BlockPos, ItemStack)/call setBlock", """
                    // Paper start - move the EntityChangeBlockEvent here to avoid conflict later for the compost events
                    if (entity != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, blockState)) {
                        return null;
                    }
                    // Paper end
        """);
        source.replace("ComposterBlock/getContainer(BlockState, LevelAccessor, BlockPos)/less_than", """
                    return (WorldlyContainer)(levelValue < 7 ? new ComposterBlock.InputContainer(state, level, pos) : new ComposterBlock.EmptyContainer(level, pos)); // CraftBukkit - empty generatoraccess, blockposition
        """);
        source.replace("head ComposterBlock/EmptyContainer", "after ComposterBlock/EmptyContainer/<init>()/modifiers", """
                public EmptyContainer(LevelAccessor generatoraccess, BlockPos blockposition) { // CraftBukkit
        """);
        source.insert("tail ComposterBlock/EmptyContainer/<init>()", """
                    this.bukkitOwner = new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(generatoraccess, blockposition, this); // CraftBukkit
        """);
        source.insert("before ComposterBlock/InputContainer/<init>(BlockState, LevelAccessor, BlockPos)/use state", """
                    this.bukkitOwner = new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(level, pos, this); // CraftBukkit
        """);
        source.insert("tail ComposterBlock/InputContainer/<init>(BlockState, LevelAccessor, BlockPos)", """
                    this.bukkitOwner = new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(level, pos, this); // CraftBukkit
        """);
        source.insert("before ComposterBlock/InputContainer/setChanged()/not_equal_to", """
                        // Paper start - Add CompostItemEvent and EntityCompostItemEvent
                        if (blockState == null) {
                            return;
                        }
                        // Paper end - Add CompostItemEvent and EntityCompostItemEvent
        """);
        source.insert("head ComposterBlock/OutputContainer/setChanged()/block", """
                    // CraftBukkit start - allow putting items back (eg cancelled InventoryMoveItemEvent)
                    if (this.isEmpty()) {
        """);
        source.insert("tail ComposterBlock/OutputContainer/setChanged()", """
                    } else {
                        this.level.setBlock(this.pos, this.state, 3);
                        this.changed = false;
                    }
                    // CraftBukkit end
        """);
    }
}
