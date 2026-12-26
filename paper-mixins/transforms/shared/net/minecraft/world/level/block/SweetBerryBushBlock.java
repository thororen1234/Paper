package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SweetBerryBushBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("SweetBerryBushBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (age < 3 && random.nextFloat() < (level.spigotConfig.sweetBerryModifier / (100.0F * 5)) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("SweetBerryBushBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (age < 3 && random.nextFloat() < (level.paperConfig().growthModifiers.sweetBerry / (100.0F * 5)) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("SweetBerryBushBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, newState, Block.UPDATE_CLIENTS)) return; // CraftBukkit
        """);
        source.insert("before SweetBerryBushBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call is", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("SweetBerryBushBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call hurtServer", """
                                entity.hurtServer(serverLevel, level.damageSources().sweetBerryBush().eventBlockDamager(level, pos), 1.0F); // CraftBukkit
        """);
        source.insert("before SweetBerryBushBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call dropFromBlockInteractLootTable", """
                        java.util.List<net.minecraft.world.item.ItemStack> drops = new java.util.ArrayList<>(); // Paper
        """);
        source.replace("SweetBerryBushBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call popResource", """
                            (serverlvl, itemStack) -> drops.add(itemStack) // Paper
        """);
        source.insert("before SweetBerryBushBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call playSound", """
                        // CraftBukkit start - useWithoutItem is always MAIN_HAND
                        org.bukkit.event.player.PlayerHarvestBlockEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerHarvestBlockEvent(level, pos, player, InteractionHand.MAIN_HAND, drops);
                        if (event.isCancelled()) {
                            return InteractionResult.SUCCESS; // We need to return a success either way, because making it PASS or FAIL will result in a bug where cancelling while harvesting w/ block in hand places block
                        }
                        for (org.bukkit.inventory.ItemStack itemStack : event.getItemsHarvested()) {
                            popResource(level, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(itemStack));
                        }
                        // CraftBukkit end
        """);
    }
}
