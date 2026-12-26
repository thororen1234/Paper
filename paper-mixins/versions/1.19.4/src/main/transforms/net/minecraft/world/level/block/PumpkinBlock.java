package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PumpkinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PumpkinBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/direction", """
                        // Paper start - Add PlayerShearBlockEvent
                        io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent((org.bukkit.entity.Player) player.getBukkitEntity(), io.papermc.paper.util.MCUtil.toBukkitBlock(world, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (hand == InteractionHand.OFF_HAND ? org.bukkit.inventory.EquipmentSlot.OFF_HAND : org.bukkit.inventory.EquipmentSlot.HAND), new java.util.ArrayList<>());
                        event.getDrops().add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(new ItemStack(Items.PUMPKIN_SEEDS, 4)));
                        if (!event.callEvent()) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("PumpkinBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call getX", """
                        // Paper start - Add PlayerShearBlockEvent
                        for (org.bukkit.inventory.ItemStack item : event.getDrops()) {
                        ItemEntity itemEntity = new ItemEntity(world, (double) pos.getX() + 0.5D + (double) direction2.getStepX() * 0.65D, (double) pos.getY() + 0.1D, (double) pos.getZ() + 0.5D + (double) direction2.getStepZ() * 0.65D, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(item));
                        // Paper end
        """);
        source.insert("before PumpkinBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/playerx", """
                        } // Paper - Add PlayerShearBlockEvent
        """);
    }
}
