package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "after BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/use super", """
            public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity te, ItemStack stack, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(level, player, pos, state, te, stack, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/type_cast", """
                    // CriteriaTriggers.BEE_NEST_DESTROYED.trigger((ServerPlayer)player, state, stack, beehiveBlockEntity.getOccupantCount()); // Paper - Trigger bee_nest_destroyed trigger in the correct place; moved until after items are dropped
        """);
        source.replace("BeehiveBlock/angerNearbyBees(Level, BlockPos)/use player", """
                            bee.setTarget(player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit
        """);
        source.replace("head BeehiveBlock/dropHoneycomb(Level, BlockPos)", "tail BeehiveBlock/dropHoneycomb(Level, BlockPos)", """
                popResource(level, pos, new ItemStack(Items.HONEYCOMB, 3)); // Paper - Add PlayerShearBlockEvent; conflict on change, item needs to be set below
        """);
        source.insert("before BeehiveBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access BEEHIVE_SHEAR", """
                        // Paper start - Add PlayerShearBlockEvent
                        io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), new java.util.ArrayList<>());
                        event.getDrops().add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(new ItemStack(Items.HONEYCOMB, 3)));
                        if (!event.callEvent()) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("BeehiveBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/use dropHoneycomb", """
                        // Paper start - Add PlayerShearBlockEvent
                        for (org.bukkit.inventory.ItemStack itemDrop : event.getDrops()) {
                            popResource(level, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(itemDrop));
                        }
                        // Paper end - Add PlayerShearBlockEvent
        """);
    }
}
