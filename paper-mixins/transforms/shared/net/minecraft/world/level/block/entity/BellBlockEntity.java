package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BellBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/use entity [5/12]", """
                        // Paper start - Fix bell block entity memory leak
                        if (!entity.resonating) {
                            entity.nearbyEntities.clear();
                        }
                        // Paper end - Fix bell block entity memory leak
            """);
            source.insert("after BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/call run", """
                            entity.nearbyEntities.clear(); // Paper - Fix bell block entity memory leak
            """);
        } else {
            source.insert("before BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/use entity [5/12]", """
                        // Paper start - Fix bell block entity memory leak
                        if (!entity.resonating) {
                            entity.nearbyEntities = null;
                        }
                        // Paper end - Fix bell block entity memory leak
            """);
            source.insert("after BellBlockEntity/tick(Level, BlockPos, BlockState, BellBlockEntity, BellBlockEntity.ResonationEndAction)/call run", """
                            entity.nearbyEntities = null; // Paper - Fix bell block entity memory leak
            """);
        }
        source.insert("tail BellBlockEntity/updateEntities()", """

                this.nearbyEntities.removeIf(e -> !e.isAlive()); // Paper - Fix bell block entity memory leak
        """);
        source.replace("BellBlockEntity/makeRaidersGlow(Level, BlockPos, List<LivingEntity>)/call filter", """
                // Paper start - call bell resonate event and bell reveal raider event
                final List<org.bukkit.entity.LivingEntity> inRangeRaiders = nearbyEntities.stream().filter(e -> isRaiderWithinRange(blockPos, e)).map(e -> (org.bukkit.entity.LivingEntity) e.getBukkitEntity()).toList();
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBellResonateEvent(level, blockPos, inRangeRaiders).forEach(e -> glow(e, blockPos));
                // Paper end - call bell resonate event and bell reveal raider event
        """);
        source.insert("before BellBlockEntity/glow(LivingEntity)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Add BellRevealRaiderEvent\n");
        source.insert("before BellBlockEntity/glow(LivingEntity)/call addEffect", """
                // Paper start - Add BellRevealRaiderEvent
                glow(raider, null);
            }

            private static void glow(LivingEntity raider, @org.jspecify.annotations.Nullable BlockPos pos) {
                if (pos != null && !new io.papermc.paper.event.block.BellRevealRaiderEvent(org.bukkit.craftbukkit.block.CraftBlock.at(raider.level(), pos), (org.bukkit.entity.Raider) raider.getBukkitEntity()).callEvent())
                    return;
                // Paper end - Add BellRevealRaiderEvent
        """);
    }
}
