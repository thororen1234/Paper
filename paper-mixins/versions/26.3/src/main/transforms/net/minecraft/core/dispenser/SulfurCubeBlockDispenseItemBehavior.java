package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SulfurCubeBlockDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SulfurCubeBlockDispenseItemBehavior/execute(BlockSource, ItemStack)/call pos", """
                return dispenseBlock(source.level(), source.pos().relative(source.state().getValue(DispenserBlock.FACING)), dispensed, source, this) // Paper - Call BlockDispenseEvent
        """);
        source.replace("SulfurCubeBlockDispenseItemBehavior/dispenseBlock(ServerLevel, BlockPos, ItemStack)/pos", """
            public static boolean dispenseBlock(final ServerLevel level, final BlockPos pos, final ItemStack dispensed, final BlockSource source, final @org.jspecify.annotations.Nullable DispenseItemBehavior currentBehavior) { // Paper - Call BlockDispenseEvent
        """);
        source.replace("SulfurCubeBlockDispenseItemBehavior/dispenseBlock(ServerLevel, BlockPos, ItemStack)/call equipItem", """
                    // Paper start - Call BlockDispenseEvent
                    if (entity.canEquipItem(dispensed)) {
                        final io.papermc.paper.event.block.PaperBlockDispenseEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEventInspectable(source, pos, dispensed, currentBehavior);
                        if (event.result.preventBehaviour()) return true; // Pretend that we succeeded this so we do not call the normal flow.
                        entity.equipItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                    // Paper end - Call BlockDispenseEvent
        """);
    }
}
