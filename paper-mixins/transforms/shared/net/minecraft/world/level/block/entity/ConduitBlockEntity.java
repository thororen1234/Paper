package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConduitBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/call size", """
                // CraftBukkit start
                ConduitBlockEntity.applyEffects(level, worldPosition, ConduitBlockEntity.getRange(effectBlocks));
            }

            public static int getRange(List<BlockPos> effectBlocks) {
                // CraftBukkit end
        """);
        source.insert("before ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/call getX", """
                // CraftBukkit start
                return effectRange;
            }

            private static void applyEffects(Level level, BlockPos worldPosition, int effectRange) { // i = effect range in blocks
                // CraftBukkit end
        """);
        source.replace("ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/call addEffect", """
                            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONDUIT); // CraftBukkit
        """);
        source.insert("before ConduitBlockEntity/updateAndAttackTarget(ServerLevel, BlockPos, BlockState, ConduitBlockEntity, boolean)/call updateDestroyTarget", """
                // CraftBukkit start - add "damageTarget" boolean
                updateAndAttackTarget(level, worldPosition, blockState, entity, isActive, true);
            }

            public static void updateAndAttackTarget(ServerLevel level, BlockPos worldPosition, BlockState blockState, ConduitBlockEntity entity, boolean isActive, boolean damageTarget) {
                // CraftBukkit end - add "damageTarget" boolean
        """);
        source.replace("ConduitBlockEntity/updateAndAttackTarget(ServerLevel, BlockPos, BlockState, ConduitBlockEntity, boolean)/not_equal_to", """
                if (damageTarget && targetEntity != null) { // CraftBukkit
                    if (targetEntity.hurtServer(level, level.damageSources().magic().eventBlockDamager(level, worldPosition), 4.0F)) // CraftBukkit - move up
        """);
        source.replace("ConduitBlockEntity/updateAndAttackTarget(ServerLevel, BlockPos, BlockState, ConduitBlockEntity, boolean)/call magic", "");
    }
}
