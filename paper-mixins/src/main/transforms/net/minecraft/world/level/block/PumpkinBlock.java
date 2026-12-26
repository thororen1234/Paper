package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PumpkinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PumpkinBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call dropFromBlockInteractLootTable", """
                    java.util.List<org.bukkit.inventory.ItemStack> drops = new java.util.ArrayList<>(); // Paper
        """);
        source.replace("before PumpkinBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/entity", "after PumpkinBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call addFreshEntity", """
                            drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(pumpkinSeeds)); // Paper - move spawn logic after event call
        """);
        source.insert("before PumpkinBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call playSound", """
                    // Paper start - Add PlayerShearBlockEvent
                    io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent(
                        (org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), drops);
                    if (!event.callEvent()) {
                        return InteractionResult.PASS;
                    }
                    for (org.bukkit.inventory.ItemStack stack : event.getDrops()) {
                        // moved from above
                        ItemEntity entity = new ItemEntity(
                            level, pos.getX() + 0.5 + direction.getStepX() * 0.65, pos.getY() + 0.1, pos.getZ() + 0.5 + direction.getStepZ() * 0.65, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(stack)
                        );
                        RandomSource random = level.getRandom();
                        entity.setDeltaMovement(
                            0.05 * direction.getStepX() + random.nextDouble() * 0.02, 0.05, 0.05 * direction.getStepZ() + random.nextDouble() * 0.02
                        );
                        level.addFreshEntity(entity);
                    }
                    // Paper end - Add PlayerShearBlockEvent
        """);
    }
}
