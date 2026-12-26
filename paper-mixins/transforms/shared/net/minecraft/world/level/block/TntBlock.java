package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TntBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TntBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call prime", """
                    if (level.hasNeighborSignal(pos) && prime(level, pos, () -> org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.REDSTONE, null, null))) { // CraftBukkit - TNTPrimeEvent
        """);
        source.replace("TntBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call prime", """
                if (level.hasNeighborSignal(pos) && prime(level, pos, () -> org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.REDSTONE, null, null))) { // CraftBukkit - TNTPrimeEvent
        """);
        source.replace("TntBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/call prime", """
                    prime(level, pos, () -> org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.BLOCK_BREAK, player, null)); // CraftBukkit - TNTPrimeEvent
        """);
        source.insert("before TntBlock/prime(Level, BlockPos, LivingEntity, ItemStack)/call get", """
                // Paper start
                return prime(level, pos, source, itemStack, () -> true);
            }

            public static boolean prime(final Level level, final BlockPos pos, final java.util.function.BooleanSupplier event) {
                return prime(level, pos, null, ItemStack.EMPTY, event);
            }

            public static boolean prime(final Level level, final BlockPos pos, final ItemStack itemStack, final java.util.function.BooleanSupplier event) {
                return prime(level, pos, null, itemStack, event);
            }

            public static boolean prime(final Level level, final BlockPos pos, final @Nullable LivingEntity source, final ItemStack itemStack, final java.util.function.BooleanSupplier event) {
                // Paper end
        """);
        source.insert("before TntBlock/prime(Level, BlockPos, LivingEntity, ItemStack)/block [4/4]", """
                } else if (!event.getAsBoolean()) { // Paper - event supplier
                    return false; // Paper - event supplier
        """);
        source.replace("after TntBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/if [1/4]", "after TntBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call prime", """
                if (prime(level, pos, player, itemStack, () -> org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.PLAYER, player, null))) { // Paper
        """);
        source.replace("TntBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call getPickupItemStackOrigin", """
                            projectile instanceof AbstractArrow arr ? arr.getPickupItemStackOrigin() : ItemStack.EMPTY,
                            () -> org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, pos, state.getFluidState().createLegacyBlock()) && org.bukkit.craftbukkit.event.CraftEventFactory.callTNTPrimeEvent(level, pos, org.bukkit.event.block.TNTPrimeEvent.PrimeCause.PROJECTILE, projectile, null) // Paper
        """);
    }
}
