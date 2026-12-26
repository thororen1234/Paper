package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlintAndSteelDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FlintAndSteelDispenseItemBehavior/execute(BlockSource, ItemStack)/call tryIgniteExplosiveEntities", """
                // Paper start - Call BlockDispenseEvent
                final @org.jspecify.annotations.Nullable ItemStack[] blockDispenseEventResult = new ItemStack[1];
                if (!tryIgniteExplosiveEntities(level, targetPos, () ->
                    (blockDispenseEventResult[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, this)) == null)
                ) {
                // Paper end - Call BlockDispenseEvent
        """);
        source.insert("before FlintAndSteelDispenseItemBehavior/execute(BlockSource, ItemStack)/call getState", """
                        // Paper start - Call BlockDispenseEvent
                        ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, this);
                        if (result != null) {
                            this.setSuccess(false);
                            return result;
                        }
                        // Paper end - Call BlockDispenseEvent
                        // CraftBukkit start - Ignition by dispensing flint and steel
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, targetPos, source.pos()).isCancelled()) {
        """);
        source.insert("before FlintAndSteelDispenseItemBehavior/execute(BlockSource, ItemStack)/call canLight", """
                        }
                        // CraftBukkit end
        """);
        source.insert("before FlintAndSteelDispenseItemBehavior/execute(BlockSource, ItemStack)/call setValue", """
                        // Paper start - Call BlockDispenseEvent
                        ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, this);
                        if (result != null) {
                            this.setSuccess(false);
                            return result;
                        }
                        // Paper end - Call BlockDispenseEvent
        """);
        source.replace("FlintAndSteelDispenseItemBehavior/execute(BlockSource, ItemStack)/call prime", """
                        // Paper start - Call BlockDispenseEvent / TNTPrimeEvent
                        final java.util.function.BooleanSupplier tntPrimedEvents = () -> (
                            blockDispenseEventResult[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, this)) == null
                            && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, targetPos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.DISPENSER, null, source.pos());
                        if (TntBlock.prime(level, targetPos, null, dispensed, tntPrimedEvents)) {
                        // Paper end - Call BlockDispenseEvent / TNTPrimeEvent
        """);
        source.insert("after FlintAndSteelDispenseItemBehavior/execute(BlockSource, ItemStack)/if [1/4]", """
                // Paper start - Call BlockDispenseEvent - yield back possibly changed result stack from sulfur or tnt dispense events
                if (blockDispenseEventResult[0] != null) {
                    this.setSuccess(false);
                    return blockDispenseEventResult[0];
                }
                // Paper end - Call BlockDispenseEvent - yield back possibly changed result stack from sulfur or tnt dispense events
        """);
        source.replace("FlintAndSteelDispenseItemBehavior/tryIgniteExplosiveEntities(ServerLevel, BlockPos)/pos", """
            private static boolean tryIgniteExplosiveEntities(final ServerLevel level, final BlockPos pos, final java.util.function.BooleanSupplier eventSupplier) { // Paper - call BlockDispenseEvent
        """);
        source.insert("before FlintAndSteelDispenseItemBehavior/tryIgniteExplosiveEntities(ServerLevel, BlockPos)/call getFirst", """
                // Paper start - call BlockDispenseEvent
                // If the event was canceled, we return true and stop further event calls.
                // Vanilla would only consider other flint and steel dispense behaviors if no sulfur cube was in the AABB
                // that could explode, which was not the case.
                if (!eventSupplier.getAsBoolean()) return true;
                // Paper end - call BlockDispenseEvent

        """);
    }
}
