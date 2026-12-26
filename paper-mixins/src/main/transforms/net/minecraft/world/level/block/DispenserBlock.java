package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DispenserBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call isClientSide", "after DispenserBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser && player.openMenu(dispenser).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/source", """
                        BlockSource source = new BlockSource(level, pos, state, blockEntity, l -> this.getDispenseMethods(level, l)); // Paper - Dispense events
            """);
        }
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call levelEvent", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(level, pos)) { // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("after DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call of", "                } // Paper - Add BlockFailedDispenseEvent\n");
        if (source.version().equals("26.3")) {
            source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call setItem", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(level, pos, itemStack, slot)) return; // Paper - Add BlockPreDispenseEvent
            """);
            source.insert("before DispenserBlock/getDispenseMethod(Level, ItemStack)", """
                // Paper start - Fix NPE with equippable and items without behavior
                public static DispenseItemBehavior getDispenseBehavior(BlockSource pointer, ItemStack stack) {
                    return ((DispenserBlock) pointer.state().getBlock()).getDispenseMethod(pointer.level(), stack);
                }
                // Paper end - Fix NPE with equippable and items without behavior

            """);
        } else {
            source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call setItem", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(level, pos, itemStack, slot)) return; // Paper - Add BlockPreDispenseEvent
            """);
        }
    }
}
