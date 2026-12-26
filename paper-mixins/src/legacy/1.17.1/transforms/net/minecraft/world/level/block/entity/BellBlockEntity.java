package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BellBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/assignment [1/4]", """
                    // Paper start
                    if (!blockEntity.resonating) {
                        blockEntity.nearbyEntities.clear();
                    }
                    // Paper end
        """);
        source.insert("after BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/call run", """
                        blockEntity.nearbyEntities.clear(); // Paper
        """);
        source.insert("tail BellBlockEntity/updateEntities()", """
                this.nearbyEntities.removeIf(e -> !e.isAlive()); // Paper
        """);
        source.replace("after BellBlockEntity/makeRaidersGlow(Level, BlockPos, List<LivingEntity>)/return", "tail BellBlockEntity/makeRaidersGlow(Level, BlockPos, List<LivingEntity>)", """
                }).forEach(entity -> glow(entity, pos)); // Paper - pass BlockPos
        """);
        source.replace("before BellBlockEntity/glow(LivingEntity)", "head BellBlockEntity/glow(LivingEntity)",
        //? if >= 1.18.2 {
            """
            // Paper start
            private static void glow(LivingEntity entity) { glow(entity, null); }
            private static void glow(LivingEntity entity, @javax.annotation.Nullable BlockPos pos) {
                if (pos != null && !new io.papermc.paper.event.block.BellRevealRaiderEvent(entity.level.getWorld().getBlockAt(net.minecraft.server.MCUtil.toLocation(entity.level, pos)), entity.getBukkitEntity()).callEvent()) return;
                // Paper end
        """);
        //?} else {
        /*    """
            // Paper start
            private static void glow(LivingEntity entity) { glow(entity, null); }
            private static void glow(LivingEntity entity, BlockPos pos) {
                if (pos != null && !new io.papermc.paper.event.block.BellRevealRaiderEvent(entity.level.getWorld().getBlockAt(net.minecraft.server.MCUtil.toLocation(entity.level, pos)), entity.getBukkitEntity()).callEvent()) return;
                // Paper end
        """);
        *///?}
    }
}
