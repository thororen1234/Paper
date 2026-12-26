package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrowPlantDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GrowPlantDispenseBehavior/execute(BlockSource, ItemStack)/call growCrop", """
                // Paper start - Call BlockDispenseEvent
                DispenseResult result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                if (result != null) return result;
                // Paper end - Call BlockDispenseEvent
                java.util.List<org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates; // Paper
                org.bukkit.TreeType treeType; // Paper
                level.captureTreeGeneration = true; // CraftBukkit
                try { // Paper
        """);
        source.insert("after GrowPlantDispenseBehavior/execute(BlockSource, ItemStack)/if", """
                // Paper start
                } finally {
                    level.captureTreeGeneration = false;

                    capturedBlockStates = new java.util.ArrayList<>(level.capturedBlockStates.values());
                    level.capturedBlockStates.clear();

                    treeType = net.minecraft.world.level.block.SaplingBlock.treeType;
                    net.minecraft.world.level.block.SaplingBlock.treeType = null;
                }
                // Paper end
                // CraftBukkit start
                if (!capturedBlockStates.isEmpty()) {
                    org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(target, level);
                    org.bukkit.event.world.StructureGrowEvent structureEvent = null;
                    if (treeType != null) {
                        structureEvent = new org.bukkit.event.world.StructureGrowEvent(
                            location, treeType, false, null,
                            (java.util.List<org.bukkit.block.BlockState>) (java.util.List<? extends org.bukkit.block.BlockState>) capturedBlockStates
                        );
                        org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                    }

                    org.bukkit.event.block.BlockFertilizeEvent fertilizeEvent = new org.bukkit.event.block.BlockFertilizeEvent(
                        location.getBlock(), null, (java.util.List<org.bukkit.block.BlockState>) (java.util.List<? extends org.bukkit.block.BlockState>) capturedBlockStates
                    );
                    fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                    org.bukkit.Bukkit.getPluginManager().callEvent(fertilizeEvent);

                    if (!fertilizeEvent.isCancelled()) {
                        for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                            snapshot.place(snapshot.getFlags());
                            source.level().checkCapturedTreeStateForObserverNotify(target, snapshot); // Paper - notify observers even if grow failed
                        }
                    }
                }
                // CraftBukkit end
        """);
    }
}
