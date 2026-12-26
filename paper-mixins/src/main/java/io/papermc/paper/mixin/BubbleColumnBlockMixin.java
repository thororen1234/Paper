package io.papermc.paper.mixin;

import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
//? if >= 26.3 {
import net.minecraft.world.entity.InsideBlockEffectApplier;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BubbleColumnBlock.class)
abstract class BubbleColumnBlockMixin {

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void onEntityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity,
                                //? if >= 26.3 {
                                final InsideBlockEffectApplier effects, final boolean precise,
                                //?}
                                final CallbackInfo callback) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            callback.cancel();
        }
    }
}
