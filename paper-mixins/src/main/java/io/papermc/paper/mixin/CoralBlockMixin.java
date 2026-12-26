package io.papermc.paper.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CoralBlock;
import net.minecraft.world.level.block.CoralFanBlock;
import net.minecraft.world.level.block.CoralPlantBlock;
import net.minecraft.world.level.block.CoralWallFanBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({CoralBlock.class, CoralFanBlock.class, CoralPlantBlock.class, CoralWallFanBlock.class})
abstract class CoralBlockMixin {

    @Redirect(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"),
        require = 1,
        allow = 1
    )
    private boolean onCoralFade(final ServerLevel level, final BlockPos pos, final BlockState deadCoral, final int flags) {
        return !CraftEventFactory.callBlockFadeEvent(level, pos, deadCoral).isCancelled() && level.setBlock(pos, deadCoral, flags);
    }
}
