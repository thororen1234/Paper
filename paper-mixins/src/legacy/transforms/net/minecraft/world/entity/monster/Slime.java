package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Slime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Slime/addAdditionalSaveData(CompoundTag)/minus", """
                nbt.putBoolean("Paper.canWander", this.canWander); // Paper
        """);
        source.insert("before Slime/readAdditionalSaveData(CompoundTag)/assignment", """
                // Paper start
                if (nbt.contains("Paper.canWander")) {
                    this.canWander = nbt.getBoolean("Paper.canWander");
                }
                // Paper end
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before Slime/remove(Entity.RemovalReason, EntityRemoveEvent.Cause)/call setSize",
            //?} else {
            /*"before Slime/remove(Entity.RemovalReason, EntityRemoveEvent.Cause)/call setCustomName",
            *///?}
            """
                            entityslime.aware = this.aware; // Paper - Fix nerfed slime when splitting
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call is",
            //?} else {
            /*"Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/call is",
            *///?}
            """
                        // Paper start - Replace rules for Height in Swamp Biome
                        final double maxHeightSwamp = world.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.maximum;
                        final double minHeightSwamp = world.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.minimum;
                        if (world.getBiome(pos).is(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS) && pos.getY() > minHeightSwamp && pos.getY() < maxHeightSwamp && random.nextFloat() < 0.5F && random.nextFloat() < world.getMoonBrightness() && world.getMaxLocalRawBrightness(pos) <= random.nextInt(8)) {
                        // Paper end - Replace rules for Height in Swamp Biome
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/flag",
            //?} else {
            /*"Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/flag",
            *///?}
            """
                        boolean flag = world.getMinecraftWorld().paperConfig().entities.spawning.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(chunkcoordintpair.x, chunkcoordintpair.z, ((WorldGenLevel) world).getSeed(), world.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/use flag",
            //?} else {
            /*"Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/use flag",
            *///?}
            """
                        // Paper start - Replace rules for Height in Slime Chunks
                        final double maxHeightSlimeChunk = world.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.slimeChunk.maximum;
                        if (random.nextInt(10) == 0 && flag && pos.getY() < maxHeightSlimeChunk) {
                        // Paper end - Replace rules for Height in Slime Chunks
        """);
        source.replace("head Slime/SlimeFloatGoal/canUse()/block", "tail Slime/SlimeFloatGoal/canUse()", """
                    return (this.slime.isInWater() || this.slime.isInLava()) && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeSwimEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity()).callEvent(); // Paper - Slime pathfinder events
        """);
        source.replace("before Slime/SlimeAttackGoal/canUse()/return", "tail Slime/SlimeAttackGoal/canUse()", """
                    // Paper start - Slime pathfinder events
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (!this.slime.canAttack(entityliving)) {
                        return false;
                    }
                    return this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end - Slime pathfinder events
        """);
        source.replace("before Slime/SlimeAttackGoal/canContinueToUse()/return", "tail Slime/SlimeAttackGoal/canContinueToUse()", """
                    // Paper start - Slime pathfinder events
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (!this.slime.canAttack(entityliving)) {
                        return false;
                    }
                    return --this.growTiredTimer > 0 && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end - Slime pathfinder events
        """);
        source.insert("tail Slime/SlimeAttackGoal", """

                // Paper start - Slime pathfinder events; clear timer and target when goal resets
                public void stop() {
                    this.growTiredTimer = 0;
                    this.slime.setTarget(null);
                }
                // Paper end - Slime pathfinder events
        """);
        source.replace("head Slime/SlimeRandomDirectionGoal/canUse()/block", "tail Slime/SlimeRandomDirectionGoal/canUse()", """
                    return this.slime.getTarget() == null && (this.slime.onGround() || this.slime.isInWater() || this.slime.isInLava() || this.slime.hasEffect(MobEffects.LEVITATION)) && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander; // Paper - Slime pathfinder events
        """);
        source.insert(
            //? if >= 1.20.6 {
            "after Slime/SlimeRandomDirectionGoal/tick()/type_cast",
            //?} else {
            /*"tail Slime/SlimeRandomDirectionGoal/tick()/block [2/3]",
            *///?}
            """
                        // Paper start - Slime pathfinder events
                        com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent event = new com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), this.chosenDegrees);
                        if (!this.slime.canWander || !event.callEvent()) return;
                        this.chosenDegrees = event.getNewYaw();
                        // Paper end - Slime pathfinder events
        """);
        source.replace("head Slime/SlimeKeepOnJumpingGoal/canUse()/block", "tail Slime/SlimeKeepOnJumpingGoal/canUse()", """
                    return !this.slime.isPassenger() && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeWanderEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity()).callEvent(); // Paper - Slime pathfinder events
        """);
        source.insert("tail Slime", """

            // Paper start - Slime pathfinder events
            private boolean canWander = true;
            public boolean canWander() {
                return canWander;
            }

            public void setWander(boolean canWander) {
                this.canWander = canWander;
            }
            // Paper end - Slime pathfinder events
        """);
    }
}
