package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Slime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Vec3", """
        // Paper start
        import com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent;
        import com.destroystokyo.paper.event.entity.SlimeSwimEvent;
        import com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent;
        import com.destroystokyo.paper.event.entity.SlimeWanderEvent;
        // Paper end
        """);
        source.insert("before Slime/addAdditionalSaveData(CompoundTag)/minus", """
                nbt.putBoolean("Paper.canWander", this.canWander); // Paper
        """);
        source.insert("before Slime/readAdditionalSaveData(CompoundTag)/assignment", """
                // Paper start - check exists before loading or this will be loaded as false
                if (nbt.contains("Paper.canWander")) {
                    this.canWander = nbt.getBoolean("Paper.canWander");
                }
                // Paper end
        """);
        source.insert("before Slime/remove(Entity.RemovalReason)/call setCustomName", """
                        entityslime.aware = this.aware; // Paper
        """);
        //? if >= 1.19.4 {
        source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/call is", """
                    // Paper start - fix slime spawners; Fixes MC-50647
                    if (spawnReason == MobSpawnType.SPAWNER) {
                        return random.nextInt(10) == 0;
                    }
                    // Paper end
                    // Paper start - Replace rules for Height in Swamp Biome
                    final double maxHeightSwamp = world.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.maximum;
                    final double minHeightSwamp = world.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.minimum;
                    if (world.getBiome(pos).is(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS) && pos.getY() > minHeightSwamp && pos.getY() < maxHeightSwamp && random.nextFloat() < 0.5F && random.nextFloat() < world.getMoonBrightness() && world.getMaxLocalRawBrightness(pos) <= random.nextInt(8)) {
                        // Paper end
        """);
        source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/flag", """
                    boolean flag = world.getMinecraftWorld().paperConfig().entities.spawning.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(chunkcoordintpair.x, chunkcoordintpair.z, ((WorldGenLevel) world).getSeed(), world.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
        """);
        source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/use flag", """
                    // Paper start - Replace rules for Height in Slime Chunks
                    final double maxHeightSlimeChunk = world.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.slimeChunk.maximum;
                    if (random.nextInt(10) == 0 && flag && pos.getY() < maxHeightSlimeChunk) {
                    // Paper end
        """);
        //?} else {
        /*source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, Random)/call is", """
                    // Paper start - fix slime spawners; Fixes MC-50647
                    if (spawnReason == MobSpawnType.SPAWNER) {
                        return random.nextInt(10) == 0;
                    }
                    // Paper end
                    // Paper start - Replace rules for Height in Swamp Biome
                    final double maxHeightSwamp = world.getMinecraftWorld().paperConfig.slimeMaxSpawnHeightInSwamp;
                    final double minHeightSwamp = world.getMinecraftWorld().paperConfig.slimeMinSpawnHeightInSwamp;
                    if (world.getBiome(pos).is(Biomes.SWAMP) && pos.getY() > minHeightSwamp && pos.getY() < maxHeightSwamp && random.nextFloat() < 0.5F && random.nextFloat() < world.getMoonBrightness() && world.getMaxLocalRawBrightness(pos) <= random.nextInt(8)) {
                    // Paper end
        """);
        source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, Random)/flag", """
                    boolean flag = world.getMinecraftWorld().paperConfig.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(chunkcoordintpair.x, chunkcoordintpair.z, ((WorldGenLevel) world).getSeed(), world.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
        """);
        source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, MobSpawnType, BlockPos, Random)/use flag", """
                    // Paper start - Replace rules for Height in Slime Chunks
                    final double maxHeightSlimeChunk = world.getMinecraftWorld().paperConfig.slimeMaxSpawnHeightInSlimeChunks;
                    if (random.nextInt(10) == 0 && flag && pos.getY() < maxHeightSlimeChunk) {
                    // Paper end
        """);
        *///?}
        source.replace("head Slime/SlimeFloatGoal/canUse()/block", "tail Slime/SlimeFloatGoal/canUse()", """
                    return (this.slime.isInWater() || this.slime.isInLava()) && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander && new SlimeSwimEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("before Slime/SlimeAttackGoal/canUse()/return", "tail Slime/SlimeAttackGoal/canUse()", """
                    // Paper start
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (!this.slime.canAttack(entityliving)) {
                        return false;
                    }
                    return this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander && new SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end
        """);
        source.replace("before Slime/SlimeAttackGoal/canContinueToUse()/return", "tail Slime/SlimeAttackGoal/canContinueToUse()", """
                    // Paper start
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (!this.slime.canAttack(entityliving)) {
                        return false;
                    }
                    return --this.growTiredTimer > 0 && this.slime.canWander && new SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end
        """);
        source.insert("tail Slime/SlimeAttackGoal", """

                // Paper start - clear timer and target when goal resets
                public void stop() {
                    this.growTiredTimer = 0;
                    this.slime.setTarget(null);
                }
                // Paper end
        """);
        source.replace("head Slime/SlimeRandomDirectionGoal/canUse()/block", "tail Slime/SlimeRandomDirectionGoal/canUse()", """
                    return this.slime.getTarget() == null && (this.slime.onGround || this.slime.isInWater() || this.slime.isInLava() || this.slime.hasEffect(MobEffects.LEVITATION)) && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander; // Paper - add canWander
        """);
        source.insert(
            //? if >= 1.19.4 {
            "tail Slime/SlimeRandomDirectionGoal/tick()/block [2/3]",
            //?} else {
            /*"tail Slime/SlimeRandomDirectionGoal/tick()/block [2/2]",
            *///?}
            """
                        // Paper start
                        SlimeChangeDirectionEvent event = new SlimeChangeDirectionEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), this.chosenDegrees);
                        if (!this.slime.canWander || !event.callEvent()) return;
                        this.chosenDegrees = event.getNewYaw();
                        // Paper end
        """);
        source.replace("head Slime/SlimeKeepOnJumpingGoal/canUse()/block", "tail Slime/SlimeKeepOnJumpingGoal/canUse()", """
                    return !this.slime.isPassenger() && this.slime.canWander && new SlimeWanderEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity()).callEvent(); // Paper
        """);
        source.insert("tail Slime", """

            // Paper start
            private boolean canWander = true;
            public boolean canWander() {
                return canWander;
            }

            public void setWander(boolean canWander) {
                this.canWander = canWander;
            }
            // Paper end
        """);
    }
}
