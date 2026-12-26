package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CropBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("before CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", "after CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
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

                            if (random.nextFloat() < (modifier / (100.0F * (Math.floor((25.0F / growthSpeed) + 1))))) { // Spigot - SPIGOT-7159: Better modifier resolution
                                // Spigot end
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(age + 1), Block.UPDATE_CLIENTS); // CraftBukkit
            """);
        } else {
            source.replace("before CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", "after CropBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                            // Spigot start
                            int modifier = 100;
                            if (this == Blocks.BEETROOTS) {
                                modifier = level.paperConfig().growthModifiers.beetroot;
                            } else if (this == Blocks.CARROTS) {
                                modifier = level.paperConfig().growthModifiers.carrot;
                            } else if (this == Blocks.POTATOES) {
                                modifier = level.paperConfig().growthModifiers.potato;
                            // Paper start - Fix Spigot growth modifiers
                            } else if (this == Blocks.TORCHFLOWER_CROP) {
                                modifier = level.paperConfig().growthModifiers.torchFlower;
                            // Paper end - Fix Spigot growth modifiers
                            } else if (this == Blocks.WHEAT) {
                                modifier = level.paperConfig().growthModifiers.wheat;
                            }

                            if (random.nextFloat() < (modifier / (100.0F * (Math.floor((25.0F / growthSpeed) + 1))))) { // Spigot - SPIGOT-7159: Better modifier resolution
                                // Spigot end
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(age + 1), Block.UPDATE_CLIENTS); // CraftBukkit
            """);
        }
        source.replace("CropBlock/growCrops(Level, BlockPos, BlockState)/call setBlock", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(age), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("CropBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call get", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
                if (level instanceof ServerLevel serverLevel && entity instanceof Ravager && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, Blocks.AIR.defaultBlockState(), !serverLevel.getGameRules().get(GameRules.MOB_GRIEFING))) { // CraftBukkit
        """);
    }
}
