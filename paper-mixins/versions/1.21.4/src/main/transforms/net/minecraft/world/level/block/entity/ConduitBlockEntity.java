package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConduitBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundEvent", """
        import net.minecraft.server.level.ServerLevel;
        """);
        source.insert("head ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)", """
                // CraftBukkit start
                ConduitBlockEntity.applyEffects(level, pos, ConduitBlockEntity.getRange(positions));
            }

            public static int getRange(List<BlockPos> positions) {
                // CraftBukkit end
        """);
        source.insert("before ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/x", """
                // CraftBukkit start
                return i;
            }

            private static void applyEffects(Level level, BlockPos pos, int i) { // i = effect range in blocks
                // CraftBukkit end
        """);
        source.replace("ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/call addEffect", """
                            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONDUIT); // CraftBukkit
        """);
        source.insert("head ConduitBlockEntity/updateDestroyTarget(Level, BlockPos, BlockState, List<BlockPos>, ConduitBlockEntity)", """
                // CraftBukkit start - add "damageTarget" boolean
                ConduitBlockEntity.updateDestroyTarget(level, pos, state, positions, blockEntity, true);
            }

            public static void updateDestroyTarget(Level level, BlockPos pos, BlockState state, List<BlockPos> positions, ConduitBlockEntity blockEntity, boolean damageTarget) {
                // CraftBukkit end
        """);
        source.replace("before ConduitBlockEntity/updateDestroyTarget(Level, BlockPos, BlockState, List<BlockPos>, ConduitBlockEntity)/if [6/7]", "before ConduitBlockEntity/updateDestroyTarget(Level, BlockPos, BlockState, List<BlockPos>, ConduitBlockEntity)/call playSound", """
                if (damageTarget && blockEntity.destroyTarget != null) { // CraftBukkit
                    if (blockEntity.destroyTarget.hurtServer((net.minecraft.server.level.ServerLevel) level, level.damageSources().magic().directBlock(level, pos), 4.0F)) // CraftBukkit
        """);
        source.replace("ConduitBlockEntity/updateDestroyTarget(Level, BlockPos, BlockState, List<BlockPos>, ConduitBlockEntity)/call hurt", "");
    }
}
