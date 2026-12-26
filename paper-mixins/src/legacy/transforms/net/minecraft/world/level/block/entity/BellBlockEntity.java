package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BellBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/assignment [2/4]",
            //?} else {
            /*"after BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/assignment [1/4]",
            *///?}
            """
                    // Paper start - Fix bell block entity memory leak
                    if (!blockEntity.resonating) {
                        blockEntity.nearbyEntities.clear();
                    }
                    // Paper end - Fix bell block entity memory leak
        """);
        source.insert("after BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/call run", """
                        blockEntity.nearbyEntities.clear(); // Paper - Fix bell block entity memory leak
        """);
        source.insert("tail BellBlockEntity/updateEntities()", """
                this.nearbyEntities.removeIf(e -> !e.isAlive()); // Paper - Fix bell block entity memory leak
        """);
        source.replace(
            //? if >= 1.21.3 {
            "BellBlockEntity/makeRaidersGlow(Level, BlockPos, List<LivingEntity>)/use world",
            //?} else {
            /*"BellBlockEntity/makeRaidersGlow(Level, BlockPos, List<LivingEntity>)/call forEach",
            *///?}
            """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBellResonateEvent(world, pos, entities).forEach(entity -> glow(entity, pos)); // Paper - Add BellRevealRaiderEvent
        """);
        source.insert("head BellBlockEntity/glow(LivingEntity)", """
                // Paper start - Add BellRevealRaiderEvent
                glow(entity, null);
            }

            private static void glow(LivingEntity entity, @javax.annotation.Nullable BlockPos pos) {
                if (pos != null && !new io.papermc.paper.event.block.BellRevealRaiderEvent(org.bukkit.craftbukkit.block.CraftBlock.at(entity.level(), pos), (org.bukkit.entity.Raider) entity.getBukkitEntity()).callEvent()) return;
                // Paper end - Add BellRevealRaiderEvent
        """);
    }
}
