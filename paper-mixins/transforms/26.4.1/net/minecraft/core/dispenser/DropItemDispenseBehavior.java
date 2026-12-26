package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropItemDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DropItemDispenseBehavior/execute(BlockSource, ItemStack)/call split", "after DropItemDispenseBehavior/execute(BlockSource, ItemStack)/call spawnItem", """
                // Paper start - BlockDispenseEvent
                // Copied from net.minecraft.core.dispenser.DropItemDispenseBehavior.spawnItem(net.minecraft.core.dispenser.BlockSource, net.minecraft.world.item.ItemStack)
                Direction direction = source.state().getValue(DispenserBlock.FACING);
                Position position = DispenserBlock.getDispensePosition(source);

                final ItemStack singleStack = dispensed.copyWithCount(1);
                final ItemEntity itemEntity = prepareItem(source.level(), singleStack, DEFAULT_ACCURACY, direction, position);
                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(
                    org.bukkit.craftbukkit.block.CraftBlock.at(source.level(), source.pos()),
                    org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(singleStack),
                    org.bukkit.craftbukkit.util.CraftVector.toBukkit(itemEntity.getDeltaMovement())
                );
                if (!event.callEvent()) {
                    return DispenseResult.stoppingFailure();
                }

                final ItemStack updatedItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                if (source.behaviourLookup().changedDispenseBehaviour(singleStack, updatedItem)) {
                    return DispenseResult.redispense(updatedItem);
                }

                dispensed.shrink(1);
                itemEntity.setItem(updatedItem);
                itemEntity.setDeltaMovement(org.bukkit.craftbukkit.util.CraftVector.toVec3(event.getVelocity()));
                source.level().addFreshEntity(itemEntity);
                // Paper end - BlockDispenseEvent
        """);
        source.insert("before DropItemDispenseBehavior/spawnItem(Level, ItemStack, int, Direction, Position)/call x", """
            // Paper start - BlockDispenseEvent
                level.addFreshEntity(prepareItem(level, itemStack, accuracy, direction, position));
            }
            private static ItemEntity prepareItem(final Level level, final ItemStack itemStack, final int accuracy, final Direction direction, final Position position) {
            // Paper end - BlockDispenseEvent
        """);
        source.replace("DropItemDispenseBehavior/spawnItem(Level, ItemStack, int, Direction, Position)/call addFreshEntity", """
                return itemEntity; // Paper - BlockDispenseEvent
        """);
    }
}
