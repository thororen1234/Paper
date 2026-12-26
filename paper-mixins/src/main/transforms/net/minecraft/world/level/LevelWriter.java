package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelWriter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.4.1")) {
            source.insert("before LevelWriter/addFreshEntity(Entity)", """
                // Paper start - Add BlockBreakBlockEvent
                default boolean destroyBlock(final BlockPos pos, final boolean dropResources, final @Nullable Entity breaker, final int updateLimit, final @Nullable BlockPos source) {
                    return this.destroyBlock(pos, dropResources, breaker, updateLimit);
                }
                // Paper end - Add BlockBreakBlockEvent

            """);
        }
        source.insert("after LevelWriter/addFreshEntity(Entity)", """

            // CraftBukkit start
            default boolean addFreshEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.@Nullable SpawnReason reason) {
                return false;
            }
            // CraftBukkit end
        """);
    }
}
