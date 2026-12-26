package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CropBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/access potatoModifier", """
                        // Paper start - Fix Spigot growth modifiers
                        } else if (this == Blocks.TORCHFLOWER_CROP) {
                            modifier = world.spigotConfig.torchFlowerModifier;
                        // Paper end - Fix Spigot growth modifiers
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before CropBlock/entityInside(BlockState, Level, BlockPos, Entity)/worldserver",
            //?} else {
            /*"after CropBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
            *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
