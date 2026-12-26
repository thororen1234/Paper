package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SweetBerryBushBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SweetBerryBushBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if", "after SweetBerryBushBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (ageValue < 3 && random.nextFloat() < (level.spigotConfig.sweetBerryModifier / (100.0f * 5)) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("SweetBerryBushBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, blockState, 2)) return; // CraftBukkit
        """);
        source.insert("before SweetBerryBushBlock/entityInside(BlockState, Level, BlockPos, Entity)/access BEE", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("SweetBerryBushBlock/entityInside(BlockState, Level, BlockPos, Entity)/call hurtServer", """
                                entity.hurtServer(serverLevel, level.damageSources().sweetBerryBush().directBlock(level, pos), 1.0F); // CraftBukkit
        """);
        source.replace("SweetBerryBushBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use i", """
                    // CraftBukkit start - useWithoutItem is always MAIN_HAND
                    org.bukkit.event.player.PlayerHarvestBlockEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerHarvestBlockEvent(level, pos, player, InteractionHand.MAIN_HAND, java.util.Collections.singletonList(new ItemStack(Items.SWEET_BERRIES, i + (flag ? 1 : 0))));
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
