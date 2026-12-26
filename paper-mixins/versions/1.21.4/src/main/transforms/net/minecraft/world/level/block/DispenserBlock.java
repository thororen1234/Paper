package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DispenserBlock/int_literal", """
            public static boolean eventFired = false; // CraftBukkit
        """);
        source.replace("before DispenserBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if", "after DispenserBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                if (!level.isClientSide && level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenserBlockEntity && player.openMenu(dispenserBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call levelEvent", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(level, pos)) { // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("after DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call of", """
                        } // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call setItem", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(level, pos, item, randomSlot)) return; // Paper - Add BlockPreDispenseEvent
                            DispenserBlock.eventFired = false; // CraftBukkit - reset event status
        """);
        source.insert("before DispenserBlock/getDispenseMethod(Level, ItemStack)", """
            // Paper start - Fix NPE with equippable and items without behavior
            public static DispenseItemBehavior getDispenseBehavior(BlockSource pointer, ItemStack stack) {
                return ((DispenserBlock) pointer.state().getBlock()).getDispenseMethod(pointer.level(), stack);
            }
            // Paper end - Fix NPE with equippable and items without behavior
        """);
    }
}
