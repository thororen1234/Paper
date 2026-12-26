package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnTNTDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SpawnTNTDispenseBehavior/execute(BlockSource, ItemStack)/tnt", """
                // CraftBukkit start
                ItemStack singleItemStack = dispensed.copyWithCount(1); // Paper - shrink at end and single item in event
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector((double) target.getX() + 0.5D, (double) target.getY(), (double) target.getZ() + 0.5D));
                level.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return DispenseResult.stoppingFailure();

                boolean shrink = true;
                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                }
                // CraftBukkit end

                PrimedTnt tnt = new PrimedTnt(level, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), null); // CraftBukkit
        """);
        source.replace("before SpawnTNTDispenseBehavior/execute(BlockSource, ItemStack)/call gameEvent", "after SpawnTNTDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", """
                level.gameEvent(null, GameEvent.ENTITY_PLACE, org.bukkit.craftbukkit.util.CraftVector.toBlockPos(event.getVelocity())); // Paper - update game event position
                if (shrink) dispensed.shrink(1); // Paper
        """);
    }
}
