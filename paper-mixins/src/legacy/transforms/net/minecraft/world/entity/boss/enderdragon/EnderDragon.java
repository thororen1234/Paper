package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnderDragon/explosionSource", """
            // Paper start - Allow changing the EnderDragon podium
            @Nullable
            private BlockPos podium;
            // Paper end - Allow changing the EnderDragon podium
        """);
        source.insert("after EnderDragon/createAttributes()", """

            // Paper start - Allow changing the EnderDragon podium
            public BlockPos getPodium() {
                if (this.podium == null) {
                    return EndPodiumFeature.getLocation(this.getFightOrigin());
                }
                return this.podium;
            }

            public void setPodium(@Nullable BlockPos blockPos) {
                this.podium = blockPos;
            }
            // Paper end - Allow changing the EnderDragon podium
        """);
        source.replace(
            //? if >= 1.21.1 {
            "EnderDragon/knockBack(ServerLevel, List<Entity>)/call push",
            //?} else {
            /*"EnderDragon/knockBack(List<Entity>)/call push",
            *///?}
            """
                        entity.push(d2 / d4 * 4.0D, 0.20000000298023224D, d3 / d4 * 4.0D, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.insert("before EnderDragon/checkWalls(AABB)/call wasExploded", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = CraftBlock.at(this.level(), blockposition);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getIndirectSourceEntity().getBukkitEntity()).callEvent())
                            continue;
                        // Paper end - TNTPrimeEvent
        """);
        source.insert("after EnderDragon/kill()/modifiers",
        //? if >= 1.20.6 {
            """
                // Paper start - Fire entity death event
                this.silentDeath = true;
                org.bukkit.event.entity.EntityDeathEvent deathEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, this.damageSources().genericKill());
                if (deathEvent.isCancelled()) {
                    this.silentDeath = false; // Reset to default if event was cancelled
                    return;
                }
                // Paper end - Fire entity death event

        """);
        //?} else {
        /*    """
                // Paper start - Fire entity death event
                this.silentDeath = true;
                org.bukkit.event.entity.EntityDeathEvent deathEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this);
                if (deathEvent.isCancelled()) {
                    this.silentDeath = false; // Reset to default if event was cancelled
                    return;
                }
                // Paper end - Fire entity death event

        """);
        *///?}
        source.replace("after EnderDragon/tickDeath()/remainder", "tail EnderDragon/tickDeath()/block [5/12]", """
                        ExperienceOrb.award((ServerLevel) this.level(), this.position(), Mth.floor((float) short0 * 0.08F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("EnderDragon/tickDeath()/player", """
                        for (net.minecraft.server.level.ServerPlayer player : this.level().getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
        """);
        source.replace("EnderDragon/tickDeath()/continue", """
                            final double soundRadiusSquared = this.level().getGlobalSoundRangeSquared(config -> config.dragonDeathSoundRadius); // Paper - respect global sound events gamerule
                            if ( !this.level().getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared ) continue; // Spigot // Paper - respect global sound events gamerule
        """);
        source.replace("head EnderDragon/tickDeath()/block [11/12]", "tail EnderDragon/tickDeath()/block [11/12]", """
                        ExperienceOrb.award((ServerLevel) this.level(), this.position(), Mth.floor((float) short0 * 0.2F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("before EnderDragon/getHeadPartYOffset(int, double[], double[])/call level", "before EnderDragon/getHeadPartYOffset(int, double[], double[])/d1", """
                    BlockPos blockposition = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
        source.replace("EnderDragon/getHeadLookVector(float)/call level", """
                    BlockPos blockposition = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
    }
}
