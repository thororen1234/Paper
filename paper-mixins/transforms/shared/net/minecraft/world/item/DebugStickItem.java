package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DebugStickItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DebugStickItem/handleInteraction(ServerPlayer, BlockState, LevelAccessor, BlockPos, boolean, ItemStack)/call canUseGameMasterBlocks", """
                if (!player.canUseGameMasterBlocks() && !(player.getAbilities().instabuild && player.getBukkitEntity().hasPermission("minecraft.debugstick")) && !player.getBukkitEntity().hasPermission("minecraft.debugstick.always")) { // Spigot
        """);
    }
}
