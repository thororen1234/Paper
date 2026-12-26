package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "before BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/instance_of", """
            public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(world, player, pos, state, blockEntity, tool, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace(
            //? if >= 1.20.6 {
            "BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/type_cast",
            //?} else {
            /*"BeehiveBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/call trigger",
            *///?}
            """
                    // CriteriaTriggers.BEE_NEST_DESTROYED.trigger((ServerPlayer) player, state, tool, tileentitybeehive.getOccupantCount()); // Paper - Trigger bee_nest_destroyed trigger in the correct place; moved until after items are dropped
        """);
        source.replace("head BeehiveBlock/dropHoneycomb(Level, BlockPos)", "tail BeehiveBlock/dropHoneycomb(Level, BlockPos)", """
                popResource(world, pos, new ItemStack(Items.HONEYCOMB, 3)); // Paper - Add PlayerShearBlockEvent; conflict on change, item needs to be set below
        """);
        //? if >= 1.20.6 {
        source.insert("after BeehiveBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SHEARS", """
                        // Paper start - Add PlayerShearBlockEvent
                        io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), new java.util.ArrayList<>());
                        event.getDrops().add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(new ItemStack(Items.HONEYCOMB, 3)));
                        if (!event.callEvent()) {
                            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
                        }
                        // Paper end
        """);
        source.replace("BeehiveBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call dropHoneycomb",
        //?} else {
        /*source.insert("after BeehiveBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SHEARS", """
                        // Paper start - Add PlayerShearBlockEvent
                        io.papermc.paper.event.block.PlayerShearBlockEvent event = new io.papermc.paper.event.block.PlayerShearBlockEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), new java.util.ArrayList<>());
                        event.getDrops().add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(new ItemStack(Items.HONEYCOMB, 3)));
                        if (!event.callEvent()) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("before BeehiveBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call dropHoneycomb", "before BeehiveBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/entityhuman1",
        *///?}
            """
                        // Paper start - Add PlayerShearBlockEvent
                        for (org.bukkit.inventory.ItemStack itemDrop : event.getDrops()) {
                            popResource(world, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(itemDrop));
                        }
                        // Paper end - Add PlayerShearBlockEvent
        """);
    }
}
