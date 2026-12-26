package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/call trigger", """
                    // CriteriaTriggers.BEE_NEST_DESTROYED.trigger((ServerPlayer) player, state, tool, tileentitybeehive.getOccupantCount()); // Paper - moved until after items are dropped
        """);
        source.insert("before BeehiveBlock/angerNearbyBees(Level, BlockPos)/i", """
                    // Paper start - if there are no players nearby, then nextInt() will throw
                    if (list1.isEmpty()) {
                        return;
                    }
                    // Paper end - if there are no players nearby, then nextInt() will throw
        """);
        source.replace("head BeehiveBlock/dropHoneycomb(Level, BlockPos)", "tail BeehiveBlock/dropHoneycomb(Level, BlockPos)", """
                popResource(world, pos, new ItemStack(Items.HONEYCOMB, 3)); // Paper - conflict on change, item needs to be set below
        """);
        source.insert("after BeehiveBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SHEARS", """
                        // Paper start - Add PlayerShearBlockEvent
                        io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent((org.bukkit.entity.Player) player.getBukkitEntity(), io.papermc.paper.util.MCUtil.toBukkitBlock(world, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (hand == InteractionHand.OFF_HAND ? org.bukkit.inventory.EquipmentSlot.OFF_HAND : org.bukkit.inventory.EquipmentSlot.HAND), new java.util.ArrayList<>());
                        event.getDrops().add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(new ItemStack(Items.HONEYCOMB, 3)));
                        if (!event.callEvent()) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("before BeehiveBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call dropHoneycomb", "before BeehiveBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/entityhuman1", """
                        // Paper start - Add PlayerShearBlockEvent
                        for (org.bukkit.inventory.ItemStack itemDrop : event.getDrops()) {
                            popResource(world, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(itemDrop));
                        }
                        // Paper end
        """);
    }
}
