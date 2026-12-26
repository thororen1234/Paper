package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.19.4 {
        source.insert("after NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setPortalCooldown", """
                            entity.fromNetherPortal = true; // Paper
                            if (world.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) ((net.minecraft.world.entity.Mob) entity).aware = false; // Paper
        """);
        //?} else {
        /*source.insert("after NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/call setPortalCooldown", """
                            entity.fromNetherPortal = true; // Paper
                            if (world.paperConfig.nerfNetherPortalPigmen) ((net.minecraft.world.entity.Mob) entity).aware = false; // Paper
        """);
        *///?}
        source.insert("after NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
    }
}
