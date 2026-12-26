package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlaceBoatDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlaceBoatDispenseBehavior/execute(BlockSource, ItemStack)/call create", """
                // CraftBukkit start
                ItemStack singleItemStack = dispensed.copyWithCount(1);
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(spawnX, spawnY + yOffset, spawnZ));
                level.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return DispenseResult.stoppingFailure();

                boolean shrink = true;
                ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    // Chain to handler for new item
                    if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                }

                type = TypedEntityData.getType(eventStack);
                if (type == null) return DispenseResult.redispense(eventStack);
                // CraftBukkit end
        """);
        source.replace("before PlaceBoatDispenseBehavior/execute(BlockSource, ItemStack)/call setInitialPos", "after PlaceBoatDispenseBehavior/execute(BlockSource, ItemStack)/call apply", """
                    boat.setInitialPos(event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ()); // CraftBukkit
                    EntityType.<AbstractBoat>createDefaultStackConfig(level, eventStack, null).apply(boat); // CraftBukkit
        """);
        source.replace("before PlaceBoatDispenseBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "after PlaceBoatDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    if (level.addFreshEntity(boat) && shrink) dispensed.shrink(1); // Paper - if entity add was successful and supposed to shrink
        """);
    }
}
