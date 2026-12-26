package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IgniteDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IgniteDispenseBehavior/execute(BlockSource, ItemStack)/call tryIgnite", """
                // Paper start - Call BlockDispenseEvent
                final DispenseResult[] res = new DispenseResult[]{null};
                final boolean ignitionResult = tryIgnite(dispensed, level, targetPos, facing, target, source, this, res);
                if (res[0] != null) return res[0];
                if (ignitionResult) {
                // Paper end - Call BlockDispenseEvent
        """);
        source.insert("after IgniteDispenseBehavior/tryIgnite(ItemStack, ServerLevel, BlockPos, Direction, BlockState)/level", """
                , final BlockSource source, final DispenseBehavior dispenseBehavior, final DispenseResult[] res // Paper - Call BlockDispenseEvent
        """);
        source.replace("IgniteDispenseBehavior/tryIgnite(ItemStack, ServerLevel, BlockPos, Direction, BlockState)/call tryIgniteExplosiveEntities", """
                if (tryIgniteExplosiveEntities(level, targetPos, () -> (res[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, dispenseBehavior)) == null)) { // Paper - Call BlockDispenseEvent
        """);
        source.insert("before IgniteDispenseBehavior/tryIgnite(ItemStack, ServerLevel, BlockPos, Direction, BlockState)/call getState", """
                    // Paper start - Call BlockDispenseEvent
                    res[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, dispenseBehavior);
                    if (res[0] != null) return false;
                    // Paper end - Call BlockDispenseEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, targetPos, source.pos()).isCancelled()) { // Paper - Ignition by dispensing flint and steel
        """);
        source.insert("after IgniteDispenseBehavior/tryIgnite(ItemStack, ServerLevel, BlockPos, Direction, BlockState)/access BLOCK_PLACE", """
                    } // Paper - Ignition by dispensing flint and steel
        """);
        source.insert("before IgniteDispenseBehavior/tryIgnite(ItemStack, ServerLevel, BlockPos, Direction, BlockState)/call setValue", """
                    // Paper start - Call BlockDispenseEvent
                    res[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, dispenseBehavior);
                    if (res[0] != null) return false;
                    // Paper end - Call BlockDispenseEvent
        """);
        source.replace("IgniteDispenseBehavior/tryIgnite(ItemStack, ServerLevel, BlockPos, Direction, BlockState)/call prime", """
                // Paper start - Call BlockDispenseEvent / TNTPrimeEvent
                } else if (target.getBlock() instanceof TntBlock && TntBlock.prime(level, targetPos, null, dispensed, () -> (
                    (res[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, targetPos, dispensed, dispenseBehavior)) == null
                    && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, targetPos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.DISPENSER, null, source.pos())
                ))) {
                // Paper end - Call BlockDispenseEvent / TNTPrimeEvent
        """);
        source.replace("IgniteDispenseBehavior/tryIgniteExplosiveEntities(ServerLevel, BlockPos)/pos", """
            private static boolean tryIgniteExplosiveEntities(final ServerLevel level, final BlockPos pos, final java.util.function.BooleanSupplier eventSupplier) { // Paper - call BlockDispenseEvent
        """);
        source.replace("IgniteDispenseBehavior/tryIgniteExplosiveEntities(ServerLevel, BlockPos)/call isEmpty", """
                // Paper start - call BlockDispenseEvent
                if (entities.isEmpty()) return false;
                // If the event was canceled, we return true and stop further event calls.
                // Vanilla would only consider other flint and steel dispense behaviors if no sulfur cube was in the AABB
                // that could explode, which was not the case.
                if (!eventSupplier.getAsBoolean()) return true;
                return entities.getFirst().primeTime(false);
                // Paper end - call BlockDispenseEvent
        """);
    }
}
