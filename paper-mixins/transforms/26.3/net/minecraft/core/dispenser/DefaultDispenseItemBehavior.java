package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DefaultDispenseItemBehavior/DEFAULT_ACCURACY", "    private Direction direction; // Paper - cache facing direction\n");
        source.insert("before DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)/call execute", """
                this.direction = source.state().getValue(DispenserBlock.FACING); // Paper - cache facing direction
        """);
        source.replace("DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)/call state", """
                this.playAnimation(source, this.direction); // Paper - cache facing direction
        """);
        source.replace("DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)/call state", "        // Paper - cache facing direction\n");
        source.replace("DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)/call level", """
                // CraftBukkit start
                if (!DefaultDispenseItemBehavior.spawnItem(source.level(), itemStack, 6, this.direction, position, source)) {
                    dispensed.grow(1);
                }
                // CraftBukkit end
        """);
        source.insert("before DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, Position)/call x", """
                // CraftBukkit start
                ItemEntity itemEntity = prepareItem(level, itemStack, accuracy, direction, position);
                level.addFreshEntity(itemEntity);
            }

            private static ItemEntity prepareItem(final Level level, final ItemStack itemStack, final int accuracy, final Direction direction, final Position position) {
                // CraftBukkit end
        """);
        source.insert("before DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, Position)/call addFreshEntity", """
                return itemEntity; // CraftBukkit
            }

            // CraftBukkit start - void -> boolean return
            public static boolean spawnItem(Level level, ItemStack itemStack, int accuracy, Direction direction, Position position, BlockSource source) {
                if (itemStack.isEmpty()) return true;
                ItemEntity itemEntity = DefaultDispenseItemBehavior.prepareItem(level, itemStack, accuracy, direction, position);

                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(itemEntity.getDeltaMovement()));
                level.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return false;
                }

                itemEntity.setItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                itemEntity.setDeltaMovement(org.bukkit.craftbukkit.util.CraftVector.toVec3(event.getVelocity()));

                if (source.state().is(net.minecraft.world.level.block.Blocks.DISPENSER) && event.getItem().getType() != craftItem.getType()) {
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior.getClass() != DefaultDispenseItemBehavior.class) {
                        dispenseBehavior.dispense(source, eventStack);
                    } else {
                        level.addFreshEntity(itemEntity);
                    }
                    return false;
                }

        """);
        source.insert("after DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, Position)/call addFreshEntity", """

                return true;
                // CraftBukkit end
        """);
    }
}
