package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BeehiveBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/destroyedWith", """
                , boolean includeDrops, boolean dropExp // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("BeehiveBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call playerDestroy", """
                super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("BeehiveBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call trigger", """
                    // CriteriaTriggers.BEE_NEST_DESTROYED.trigger(player, state, destroyedWith, beehiveBlockEntity.getOccupantCount()); // Paper - Trigger bee_nest_destroyed trigger in the correct place; moved until after items are dropped
        """);
        source.replace("BeehiveBlock/angerNearbyBees(Level, BlockPos)/call setTarget", """
                            bee.setTarget(angerTarget, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER); // CraftBukkit
        """);
        source.replace("BeehiveBlock/dropHoneycomb(ServerLevel, ItemStack, BlockState, BlockEntity, Entity, BlockPos)/call popResource", """
                    level, BuiltInLootTables.HARVEST_BEEHIVE, pos, blockState, blockEntity, tool, entity, (serverLevel, stack) -> popResource(serverLevel, pos, stack) // Paper - diff on change - copied below
        """);
        source.replace("BeehiveBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call dropHoneycomb", """
                        // Paper start - Add PlayerShearBlockEvent
                        List<org.bukkit.inventory.ItemStack> drops = new java.util.ArrayList<>();
                        dropFromBlockInteractLootTable(
                            serverLevel, BuiltInLootTables.HARVEST_BEEHIVE, pos, state, level.getBlockEntity(pos), itemStack, player, (_, stack) -> drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(stack))
                        );
                        io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), drops);
                        if (!event.callEvent()) {
                            return InteractionResult.PASS;
                        }
                        for (org.bukkit.inventory.ItemStack stack : event.getDrops()) {
                            popResource(serverLevel, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(stack));
                        }
                        // Paper end - Add PlayerShearBlockEvent
        """);
    }
}
