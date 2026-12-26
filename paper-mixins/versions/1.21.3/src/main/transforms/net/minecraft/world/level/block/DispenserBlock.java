package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DispenserBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                        if (player.openMenu(tileentitydispenser).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("after DispenserBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use Stats", """
                        } // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call levelEvent", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(world, pos)) { // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("after DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call of", """
                        } // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/assignment", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(world, pos, itemstack, i)) return; // Paper - Add BlockPreDispenseEvent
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
