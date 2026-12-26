package io.papermc.paper.transforms.net.minecraft.world.entity.monster.cubemob;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCubeMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractCubeMob/wasOnGround", "    private boolean canWander = true; // Paper - Slime pathfinder events\n");
        source.insert("after AbstractCubeMob/addAdditionalSaveData(ValueOutput)/call putBoolean", """
                output.putBoolean("Paper.canWander", this.canWander); // Paper
        """);
        source.insert("after AbstractCubeMob/readAdditionalSaveData(ValueInput)/call getBooleanOr", """
                this.canWander = input.getBooleanOr("Paper.canWander", true); // Paper
        """);
        source.replace("AbstractCubeMob/remove(Entity.RemovalReason)/reason", """
            public void remove(final Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause eventCause) { // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after AbstractCubeMob/remove(Entity.RemovalReason)/call getTeam", """
                    // CraftBukkit start
                    org.bukkit.event.entity.SlimeSplitEvent event = new org.bukkit.event.entity.SlimeSplitEvent((org.bukkit.entity.AbstractCubeMob) this.getBukkitEntity(), count);
                    if (event.callEvent() && event.getCount() > 0) {
                        count = event.getCount();
                    } else {
                        super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
                        return;
                    }

                    java.util.List<LivingEntity> cubeMobs = new java.util.ArrayList<>(count);
                    // CraftBukkit end
        """);
        source.replace("AbstractCubeMob/remove(Entity.RemovalReason)/access convertTo", "                AbstractCubeMob converted = this.convertTo( // CraftBukkit\n");
        source.replace("AbstractCubeMob/remove(Entity.RemovalReason)/call setUpSplitCube", """
                            cubeMob -> { this.setUpSplitCube(cubeMob, halfSize, xd, zd); } // Paper - fix convertTo method not being resolved
                        // CraftBukkit start
                            , null, null
        """);
        source.insert("after AbstractCubeMob/remove(Entity.RemovalReason)/call convertTo", """
                        if (converted != null) {
                            cubeMobs.add(converted);
                        }
                        // CraftBukkit end
                    }
                    // CraftBukkit start
                    if (!cubeMobs.isEmpty() && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTransformEvent(this, cubeMobs, org.bukkit.event.entity.EntityTransformEvent.TransformReason.SPLIT).isCancelled()) { // check for empty converted entities or cancel event
                        super.remove(reason, eventCause); // add Bukkit remove cause
                        return;
        """);
        source.insert("after AbstractCubeMob/remove(Entity.RemovalReason)/for_loop", """
                    for (LivingEntity cubeMob : cubeMobs) {
                        this.level().addFreshEntity(cubeMob, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SLIME_SPLIT);
                    }
                    // CraftBukkit end
        """);
        source.replace("AbstractCubeMob/remove(Entity.RemovalReason)/call remove", """
                super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before AbstractCubeMob/jumpFromGround()", """
            // Paper start - Slime pathfinder events
            public boolean canWander() {
                return this.canWander;
            }

            public void setWander(boolean canWander) {
                this.canWander = canWander;
            }
            // Paper end - Slime pathfinder events

        """);
        source.replace("AbstractCubeMob/CubeMobAttackGoal/canUse()/call canAttack", """

                    // Paper start - Slime pathfinder events
                    if (target == null || !target.isAlive()) {
                        return false;
                    }
                    if (!this.cubeMob.canAttack(target)) {
                        return false;
                    }
                    return this.cubeMob.getMoveControl() instanceof AbstractCubeMob.CubeMobMoveControl && this.cubeMob.canWander && new com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent((org.bukkit.entity.AbstractCubeMob) this.cubeMob.getBukkitEntity(), target.getBukkitEntity()).callEvent();
                    // Paper end - Slime pathfinder events
        """);
        source.replace("AbstractCubeMob/CubeMobAttackGoal/canContinueToUse()/call canAttack", """

                    // Paper start - Slime pathfinder events
                    if (target == null || !target.isAlive()) {
                        return false;
                    }
                    if (!this.cubeMob.canAttack(target)) {
                        return false;
                    }
                    return --this.growTiredTimer > 0 && this.cubeMob.canWander && new com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent((org.bukkit.entity.AbstractCubeMob) this.cubeMob.getBukkitEntity(), target.getBukkitEntity()).callEvent();
                    // Paper end - Slime pathfinder events
        """);
        source.insert("after AbstractCubeMob/CubeMobAttackGoal/tick()", """

                // Paper start - Slime pathfinder events; clear timer and target when goal resets
                public void stop() {
                    this.growTiredTimer = 0;
                    this.cubeMob.setTarget(null);
                }
                // Paper end - Slime pathfinder events
        """);
        source.replace("AbstractCubeMob/CubeMobFloatGoal/canUse()/call isInLiquid", """
                    return this.cubeMob.isInLiquid() && this.cubeMob.getMoveControl() instanceof AbstractCubeMob.CubeMobMoveControl && this.cubeMob.canWander && new com.destroystokyo.paper.event.entity.SlimeSwimEvent((org.bukkit.entity.AbstractCubeMob) this.cubeMob.getBukkitEntity()).callEvent(); // Paper - Slime pathfinder events
        """);
        source.replace("AbstractCubeMob/CubeMobKeepOnJumpingGoal/canUse()/call isPassenger", """
                    return !this.cubeMob.isPassenger() && this.cubeMob.canWander && new com.destroystokyo.paper.event.entity.SlimeWanderEvent((org.bukkit.entity.AbstractCubeMob) this.cubeMob.getBukkitEntity()).callEvent(); // Paper - Slime pathfinder events
        """);
        source.replace("AbstractCubeMob/CubeMobRandomDirectionGoal/canUse()/call getTarget", """
                    return this.cubeMob.getTarget() == null && this.cubeMob.canWander // Paper - Slime pathfinder events
        """);
        source.insert("after AbstractCubeMob/CubeMobRandomDirectionGoal/tick()/call nextInt [2/2]", """
                        // Paper start - Slime pathfinder events
                        com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent event = new com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent((org.bukkit.entity.AbstractCubeMob) this.cubeMob.getBukkitEntity(), this.chosenDegrees);
                        if (!this.cubeMob.canWander || !event.callEvent()) return;
                        this.chosenDegrees = event.getNewYaw();
                        // Paper end - Slime pathfinder events
        """);
    }
}
