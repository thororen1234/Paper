package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComposterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ComposterBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call addLayer", """
                        // Paper start - call compost events
                        BlockState newState = addLayer(player, state, serverLevel, pos, compostable, itemStack);
                        if (newState == null) {
                            return InteractionResult.PASS;
                        }
                        // Paper end - call compost events
        """);
        source.replace("ComposterBlock/insertItem(Entity, BlockState, ServerLevel, ItemStack, BlockPos)/call addLayer", """
                    // Paper start - call compost events
                    BlockState newState = addLayer(sourceEntity, state, level, pos, compostable, itemStack);
                    if (newState == null) return state;
                    // Paper end - call compost events
        """);
        source.insert("before ComposterBlock/extractProduce(Entity, BlockState, Level, BlockPos)/call isClientSide", """
                // CraftBukkit start
                if (!(sourceEntity instanceof Player)) {
                    BlockState emptyState = ComposterBlock.empty(sourceEntity, state, org.bukkit.craftbukkit.util.DummyLevelAccessor.INSTANCE, pos);
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(sourceEntity, pos, emptyState)) {
                        return state;
                    }
                }
                // CraftBukkit end
        """);
        source.replace("before ComposterBlock/addLayer(Entity, BlockState, ServerLevel, BlockPos, Compostable)", "after ComposterBlock/addLayer(Entity, BlockState, ServerLevel, BlockPos, Compostable)/pos", """
            private static @Nullable BlockState addLayer( // Paper - compost event - nullable return for canceled events
                final @Nullable Entity sourceEntity, final BlockState state, final ServerLevel level, final BlockPos pos, final Compostable compostable, final ItemStack addedStack // Paper - compost event - pass source stack
        """);
        source.insert("before ComposterBlock/addLayer(Entity, BlockState, ServerLevel, BlockPos, Compostable)/greater_than", """
                // Paper start - call compost events
                final io.papermc.paper.event.block.CompostItemEvent event;
                if (sourceEntity == null) {
                    event = new io.papermc.paper.event.block.CompostItemEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(addedStack), layersToAdd);
                } else {
                    event = new io.papermc.paper.event.entity.EntityCompostItemEvent(sourceEntity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(addedStack), layersToAdd);
                }
                if (!event.callEvent()) { // check for cancellation of entity event (non entity event can't be cancelled cause of hoppers)
                    return null;
                }
                layersToAdd = event.getLevelsToRaise();
                // Paper end - call compost events
        """);
        source.insert("before ComposterBlock/addLayer(Entity, BlockState, ServerLevel, BlockPos, Compostable)/call setBlockAndUpdate", """
                    // Paper start - call EntityChangeBlockEvent
                    if (sourceEntity != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(sourceEntity, pos, newState)) {
                        return null;
                    }
                    // Paper end - call EntityChangeBlockEvent
        """);
        source.replace("ComposterBlock/getContainer(BlockState, LevelAccessor, BlockPos)/less_than", """
                    return contentLevel < 7 ? new ComposterBlock.InputContainer(state, level, pos) : new ComposterBlock.EmptyContainer(level, pos); // CraftBukkit - empty levelAccessor, blockPos
        """);
        source.replace("ComposterBlock/EmptyContainer/<init>()/modifiers", """
                public EmptyContainer(LevelAccessor levelAccessor, BlockPos blockPos) { // CraftBukkit
        """);
        source.insert("after ComposterBlock/EmptyContainer/<init>()/call super", """
                    this.bukkitOwner = new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(levelAccessor, blockPos, this); // CraftBukkit
        """);
        source.insert("before ComposterBlock/InputContainer/<init>(BlockState, LevelAccessor, BlockPos)/use state", """
                    this.bukkitOwner = new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(level, pos, this); // CraftBukkit
        """);
        source.replace("ComposterBlock/InputContainer/setChanged()/call addLayer", """
                        // Paper start - call compost events
                        BlockState newState = ComposterBlock.addLayer(null, this.state, serverLevel, this.pos, compostable, contents);
                        if (newState == null) {
                            return;
                        }
                        // Paper end - call compost events
        """);
        source.insert("before ComposterBlock/OutputContainer/<init>(BlockState, LevelAccessor, BlockPos, ItemStack)/use state", """
                    this.bukkitOwner = new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(level, pos, this); // Paper
        """);
        source.insert("before ComposterBlock/OutputContainer/setChanged()/call empty", """
                    // CraftBukkit start - allow putting items back (eg cancelled InventoryMoveItemEvent)
                    if (this.isEmpty()) {
        """);
        source.insert("after ComposterBlock/OutputContainer/setChanged()/access changed", """
                    } else {
                        this.level.setBlock(this.pos, this.state, Block.UPDATE_ALL);
                        this.changed = false;
                    }
                    // CraftBukkit end
        """);
    }
}
