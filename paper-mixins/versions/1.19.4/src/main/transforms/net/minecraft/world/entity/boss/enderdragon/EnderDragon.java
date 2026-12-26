package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnderDragon/explosionSource", """
            // Paper start - add var for save custom podium
            @Nullable
            private BlockPos podium;
            // Paper end
        """);
        source.insert("after EnderDragon/createAttributes()", """

            // Paper start
            public BlockPos getPodium() {
                if (this.podium == null) {
                    return EndPodiumFeature.END_PODIUM_LOCATION;
                }
                return this.podium;
            }

            public void setPodium(@Nullable BlockPos blockPos) {
                this.podium = blockPos;
            }
            // Paper end
        """);
        source.replace("EnderDragon/knockBack(List<Entity>)/call push", """
                        entity.push(d2 / d4 * 4.0D, 0.20000000298023224D, d3 / d4 * 4.0D, this); // Paper
        """);
        source.insert("before EnderDragon/checkWalls(AABB)/call wasExploded", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = level.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        if(!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getIndirectSourceEntity().getBukkitEntity()).callEvent())
                            continue;
                        // Paper end
        """);
        source.replace("after EnderDragon/tickDeath()/remainder", "tail EnderDragon/tickDeath()/block [5/12]", """
                        ExperienceOrb.award((ServerLevel) this.level, this.position(), Mth.floor((float) short0 * 0.08F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("EnderDragon/tickDeath()/player", """
                        for (net.minecraft.server.level.ServerPlayer player : level.spigotConfig.dragonDeathSoundRadius > 0 ? ((ServerLevel) level).players() : level.getServer().getPlayerList().players) { // Paper
        """);
        source.replace("head EnderDragon/tickDeath()/block [11/12]", "tail EnderDragon/tickDeath()/block [11/12]", """
                        ExperienceOrb.award((ServerLevel) this.level, this.position(), Mth.floor((float) short0 * 0.2F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("before EnderDragon/getHeadPartYOffset(int, double[], double[])/blockposition", "before EnderDragon/getHeadPartYOffset(int, double[], double[])/d1", """
                    BlockPos blockposition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium()); // Paper - use custom podium
        """);
        source.replace("EnderDragon/getHeadLookVector(float)/blockposition", """
                    BlockPos blockposition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium()); // Paper - use custom podium
        """);
    }
}
