package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CropBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/divide", "after CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                        // Spigot start
                        int modifier = 100;
                        if (this == Blocks.BEETROOTS) {
                            modifier = level.spigotConfig.beetrootModifier;
                        } else if (this == Blocks.CARROTS) {
                            modifier = level.spigotConfig.carrotModifier;
                        } else if (this == Blocks.POTATOES) {
                            modifier = level.spigotConfig.potatoModifier;
                        // Paper start - Fix Spigot growth modifiers
                        } else if (this == Blocks.TORCHFLOWER_CROP) {
                            modifier = level.spigotConfig.torchFlowerModifier;
                        // Paper end - Fix Spigot growth modifiers
                        } else if (this == Blocks.WHEAT) {
                            modifier = level.spigotConfig.wheatModifier;
                        }

                        if (random.nextFloat() < (modifier / (100.0f * (Math.floor((25.0F / growthSpeed) + 1))))) { // Spigot - SPIGOT-7159: Better modifier resolution
                            // Spigot end
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(age + 1), 2); // CraftBukkit
        """);
        source.replace("before CropBlock/growCrops(Level, BlockPos, BlockState)/use pos", "tail CropBlock/growCrops(Level, BlockPos, BlockState)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(i), 2); // CraftBukkit
        """);
        source.replace("before CropBlock/entityInside(BlockState, Level, BlockPos, Entity)/if", "after CropBlock/entityInside(BlockState, Level, BlockPos, Entity)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
                if (level instanceof ServerLevel serverLevel && entity instanceof Ravager && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, Blocks.AIR.defaultBlockState(), !serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit
        """);
    }
}
