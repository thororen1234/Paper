package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)", """
            // CraftBukkit start
            private Direction direction; // Paper - cache facing direction
            private boolean dropper;

            public DefaultDispenseItemBehavior(boolean dropper) {
                this.dropper = dropper;
            }

            public DefaultDispenseItemBehavior() {}
            // CraftBukkit end

        """);
        source.insert("head DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)/block", """
                this.direction = blockSource.state().getValue(DispenserBlock.FACING); // Paper - cache facing direction
        """);
        source.replace("DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)/call state", """
                this.playAnimation(blockSource, this.direction); // Paper - cache facing direction
        """);
        source.replace("head DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)", "after DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)/direction", """
                // Paper - cache facing direction
        """);
        source.replace("DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)/call level", """
                // CraftBukkit start
                if (!DefaultDispenseItemBehavior.spawnItem(blockSource.level(), itemStack, 6, this.direction, dispensePosition, blockSource, this.dropper)) {
                    item.grow(1);
                }
                // CraftBukkit end
        """);
        source.insert("head DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, Position)", """
                // CraftBukkit start
                ItemEntity itemEntity = prepareItem(level, stack, speed, facing, position);
                level.addFreshEntity(itemEntity);
            }

            private static ItemEntity prepareItem(Level level, ItemStack stack, int speed, Direction facing, Position position) {
                // CraftBukkit end
        """);
        source.insert("before DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, Position)/call addFreshEntity", """
                return itemEntity; // CraftBukkit
            }

            // CraftBukkit - void -> boolean return, IPosition -> ISourceBlock last argument, dropper
            public static boolean spawnItem(Level level, ItemStack stack, int speed, Direction facing, Position dispensePosition, BlockSource blockSource, boolean dropper) {
                if (stack.isEmpty()) return true;
                ItemEntity itemEntity = DefaultDispenseItemBehavior.prepareItem(level, stack, speed, facing, dispensePosition);

                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockSource.pos());
                org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(itemEntity.getDeltaMovement()));
                if (!DispenserBlock.eventFired) {
                    level.getCraftServer().getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    return false;
                }

                itemEntity.setItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                itemEntity.setDeltaMovement(org.bukkit.craftbukkit.util.CraftVector.toNMS(event.getVelocity()));

                if (!dropper && !event.getItem().getType().equals(craftItem.getType())) {
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior.getClass() != DefaultDispenseItemBehavior.class) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                    } else {
                        level.addFreshEntity(itemEntity);
                    }
                    return false;
                }

        """);
        source.insert("tail DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, Position)", """

                return true;
                // CraftBukkit end
        """);
    }
}
