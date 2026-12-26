package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Slime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Slime/wasOnGround", """
            private boolean canWander = true; // Paper - Slime pathfinder events
        """);
        source.insert("tail Slime/addAdditionalSaveData(CompoundTag)", """
                compound.putBoolean("Paper.canWander", this.canWander); // Paper
        """);
        source.insert("tail Slime/readAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (compound.contains("Paper.canWander")) {
                    this.canWander = compound.getBoolean("Paper.canWander");
                }
                // Paper end
        """);
        source.insert("before Slime/remove(Entity.RemovalReason)/size", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            @Override
            public void remove(Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.Cause eventCause) {
                // CraftBukkit end
        """);
        source.insert("after Slime/remove(Entity.RemovalReason)/team", """
                    // CraftBukkit start
                    org.bukkit.event.entity.SlimeSplitEvent event = new org.bukkit.event.entity.SlimeSplitEvent((org.bukkit.entity.Slime) this.getBukkitEntity(), i1);
                    this.level().getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled() && event.getCount() > 0) {
                        i1 = event.getCount();
                    } else {
                        super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
                        return;
                    }
                    java.util.List<net.minecraft.world.entity.LivingEntity> slimes = new java.util.ArrayList<>(i1);
                    // CraftBukkit end
        """);
        source.replace("Slime/remove(Entity.RemovalReason)/mob", """
                        Slime converted = this.convertTo(this.getType(), new ConversionParams(ConversionType.SPLIT_ON_DEATH, false, false, team), EntitySpawnReason.TRIGGERED, (mob) -> { // CraftBukkit
                            mob.aware = this.aware; // Paper - Fix nerfed slime when splitting
        """);
        source.replace("after Slime/remove(Entity.RemovalReason)/use f1", "after Slime/remove(Entity.RemovalReason)/call convertTo", """
                        // CraftBukkit start
                        }, null, null);
                        if (converted != null) {
                            slimes.add(converted);
                        }
                        // CraftBukkit end
                    }
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTransformEvent(this, slimes, org.bukkit.event.entity.EntityTransformEvent.TransformReason.SPLIT).isCancelled()) {
                        super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
                        return;
                    }
                    for (LivingEntity living : slimes) {
                        this.level().addFreshEntity(living, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SLIME_SPLIT); // CraftBukkit - SpawnReason
        """);
        source.insert("after Slime/remove(Entity.RemovalReason)/for_loop", """
                    // CraftBukkit end
        """);
        source.replace("before Slime/remove(Entity.RemovalReason)/use super", "tail Slime/remove(Entity.RemovalReason)", """
                super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call is", """
                    // Paper start - Replace rules for Height in Swamp Biome
                    final double maxHeightSwamp = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.maximum;
                    final double minHeightSwamp = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.minimum;
                    // Paper end
        """);
        source.replace("before Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/greater_than", "before Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/float_literal", """
                        && pos.getY() > minHeightSwamp // Paper - Replace rules for Height in Swamp Biome
                        && pos.getY() < maxHeightSwamp // Paper - Replace rules for Height in Swamp Biome
        """);
        source.replace("before Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/flag", "after Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/use flag", """
                    boolean flag = level.getMinecraftWorld().paperConfig().entities.spawning.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(chunkPos.x, chunkPos.z, ((WorldGenLevel) level).getSeed(), level.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
                        // Paper start - Replace rules for Height in Slime Chunks
                        final double maxHeightSlimeChunk = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.slimeChunk.maximum;
                        if (random.nextInt(10) == 0 && flag && pos.getY() < maxHeightSlimeChunk) {
                        // Paper end - Replace rules for Height in Slime Chunks
        """);
        source.insert("before Slime/SlimeAttackGoal", """
            // Paper start - Slime pathfinder events
            public boolean canWander() {
                return this.canWander;
            }

            public void setWander(boolean canWander) {
                this.canWander = canWander;
            }
            // Paper end - Slime pathfinder events

        """);
        source.replace("before Slime/SlimeAttackGoal/canUse()/return", "tail Slime/SlimeAttackGoal/canUse()", """

                    // Paper start - Slime pathfinder events
                    if (target == null || !target.isAlive()) {
                        return false;
                    }
                    if (!this.slime.canAttack(target)) {
                        return false;
                    }
                    return this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity) target.getBukkitEntity()).callEvent();
                    // Paper end - Slime pathfinder events
        """);
        source.replace("before Slime/SlimeAttackGoal/canContinueToUse()/return", "tail Slime/SlimeAttackGoal/canContinueToUse()", """

                    // Paper start - Slime pathfinder events
                    if (target == null || !target.isAlive()) {
                        return false;
                    }
                    if (!this.slime.canAttack(target)) {
                        return false;
                    }
                    return --this.growTiredTimer > 0 && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity) target.getBukkitEntity()).callEvent();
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
        source.replace("head Slime/SlimeFloatGoal/canUse()/block", "tail Slime/SlimeFloatGoal/canUse()", """
                    return (this.slime.isInWater() || this.slime.isInLava()) && this.slime.getMoveControl() instanceof Slime.SlimeMoveControl && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeSwimEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity()).callEvent(); // Paper - Slime pathfinder events
        """);
        source.replace("head Slime/SlimeKeepOnJumpingGoal/canUse()/block", "tail Slime/SlimeKeepOnJumpingGoal/canUse()", """
                    return !this.slime.isPassenger() && this.slime.canWander && new com.destroystokyo.paper.event.entity.SlimeWanderEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity()).callEvent(); // Paper - Slime pathfinder events
        """);
        source.replace("head Slime/SlimeRandomDirectionGoal/canUse()/block", "after Slime/SlimeRandomDirectionGoal/canUse()/equal_to", """
                    return this.slime.getTarget() == null && this.slime.canWander // Paper - Slime pathfinder events
        """);
        source.insert("tail Slime/SlimeRandomDirectionGoal/tick()/block [2/3]", """
                        // Paper start - Slime pathfinder events
                        com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent event = new com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent((org.bukkit.entity.Slime) this.slime.getBukkitEntity(), this.chosenDegrees);
                        if (!this.slime.canWander || !event.callEvent()) return;
                        this.chosenDegrees = event.getNewYaw();
                        // Paper end - Slime pathfinder events
        """);
    }
}
