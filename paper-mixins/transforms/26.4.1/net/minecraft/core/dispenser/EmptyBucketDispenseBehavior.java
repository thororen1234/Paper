package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyBucketDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EmptyBucketDispenseBehavior/execute(BlockSource, ItemStack)/call pos", """
                    BlockPos var6 = source.pos().relative(source.state().getValue(DispenserBlock.FACING)); final BlockPos target = var6; // Paper - OBFHELPER
        """);
        source.insert("before EmptyBucketDispenseBehavior/execute(BlockSource, ItemStack)/call emptyContents", """
                    // Paper start - dispense events
                    ItemStack dispenseItem = dispensed;
                    net.minecraft.world.level.block.state.BlockState state = level.getBlockState(target);
                    /* Taken from SolidBucketItem#emptyContents */
                    boolean willEmptyContentsSolidBucketItem = bucket instanceof net.minecraft.world.item.SolidBucketItem
                        && level.isInWorldBounds(target)
                        && state.isAir();
                    /* Taken from BucketItem#emptyContents */
                    boolean willEmptyBucketItem = bucket instanceof final net.minecraft.world.item.BucketItem bucketItem
                        && bucketItem.getContent() instanceof net.minecraft.world.level.material.FlowingFluid
                        && (
                        state.isAir() || state.canBeReplaced(bucketItem.getContent()) || (
                            state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlockContainer liquidBlockContainer
                                && liquidBlockContainer.canPlaceLiquid(null, level, target, state, bucketItem.getContent().defaultFluidState())
                        )
                    );
                    if (willEmptyContentsSolidBucketItem || willEmptyBucketItem) {
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                        org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed.copyWithCount(1)); // Paper - single item in event

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(target));
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) return DispenseResult.stoppingFailure();

                        final ItemStack newItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // unwrap is safe here as the stack isn't mutated
                        if (!event.getItem().equals(craftItem)) {
                            if (source.behaviourLookup().changedDispenseBehaviour(dispensed, newItemStack)) return DispenseResult.redispense(newItemStack.copy());
                        }

                        if (!(newItemStack.getItem() instanceof final DispensibleContainerItem newBucket)) {
                            return DispenseResult.redispense(newItemStack.copy());
                        }
                        dispenseItem = newItemStack;
                        bucket = newBucket;
                    }
                    // Paper end - dispense events
        """);
        source.replace("EmptyBucketDispenseBehavior/execute(BlockSource, ItemStack)/call checkExtraContent", """
                        bucket.checkExtraContent(null, level, dispenseItem, var6); // Paper - dispense events
        """);
    }
}
