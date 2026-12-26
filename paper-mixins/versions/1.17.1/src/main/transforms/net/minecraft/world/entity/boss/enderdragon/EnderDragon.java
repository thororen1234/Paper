package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnderDragon/checkWalls(AABB)/call wasExploded", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = level.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        if(!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getSourceMob().getBukkitEntity()).callEvent())
                            continue;
                        // Paper end
        """);
        source.replace("after EnderDragon/tickDeath()/remainder", "tail EnderDragon/tickDeath()/block [6/13]", """
                        ExperienceOrb.award((ServerLevel) this.level, this.position(), Mth.floor((float) short0 * 0.08F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("before EnderDragon/tickDeath()/viewDistance", "after EnderDragon/tickDeath()/player", """
                        //int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16; // Paper - updated to use worlds actual view distance incase we have to uncomment this due to removal of player view distance API
                        for (net.minecraft.server.level.ServerPlayer player : (List<net.minecraft.server.level.ServerPlayer>) ((ServerLevel)level).players()) {
                            final int viewDistance = player.getViewDistance(); // TODO apply view distance api patch
        """);
        source.replace("head EnderDragon/tickDeath()/block [12/13]", "tail EnderDragon/tickDeath()/block [12/13]", """
                        ExperienceOrb.award((ServerLevel) this.level, this.position(), Mth.floor((float) short0 * 0.2F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
    }
}
