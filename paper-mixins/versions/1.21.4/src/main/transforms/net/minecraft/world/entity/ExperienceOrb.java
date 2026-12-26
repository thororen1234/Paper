package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ExperienceOrb", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.player.PlayerExpCooldownChangeEvent;
        // CraftBukkit end

        """);
        source.insert("after ExperienceOrb/use Player", """
            // Paper start
            @javax.annotation.Nullable
            public java.util.UUID sourceEntityId;
            @javax.annotation.Nullable
            public java.util.UUID triggerEntityId;
            public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;

            private void loadPaperNBT(CompoundTag tag) {
                if (!tag.contains("Paper.ExpData", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                    return;
                }
                CompoundTag comp = tag.getCompound("Paper.ExpData");
                if (comp.hasUUID("source")) {
                    this.sourceEntityId = comp.getUUID("source");
                }
                if (comp.hasUUID("trigger")) {
                    this.triggerEntityId = comp.getUUID("trigger");
                }
                if (comp.contains("reason")) {
                    String reason = comp.getString("reason");
                    try {
                        this.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.valueOf(reason);
                    } catch (Exception e) {
                        this.level().getCraftServer().getLogger().warning("Invalid spawnReason set for experience orb: " + e.getMessage() + " - " + reason);
                    }
                }
            }
            private void savePaperNBT(CompoundTag tag) {
                CompoundTag comp = new CompoundTag();
                if (this.sourceEntityId != null) {
                    comp.putUUID("source", this.sourceEntityId);
                }
                if (this.triggerEntityId != null) {
                    comp.putUUID("trigger", triggerEntityId);
                }
                if (this.spawnReason != null && this.spawnReason != org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN) {
                    comp.putString("reason", this.spawnReason.name());
                }
                tag.put("Paper.ExpData", comp);
            }
        """);
        source.insert("before ExperienceOrb/<init>(Level, double, double, double, int)", """
            @io.papermc.paper.annotation.DoNotUse
            @Deprecated
        """);
        source.insert("head ExperienceOrb/<init>(Level, double, double, double, int)", """
                this(level, x, y, z, value, null, null);
            }

            public ExperienceOrb(Level level, double x, double y, double z, int value, @javax.annotation.Nullable org.bukkit.entity.ExperienceOrb.SpawnReason reason, @javax.annotation.Nullable Entity triggerId) {
                this(level, x, y, z, value, reason, triggerId, null);
            }

            public ExperienceOrb(Level level, double x, double y, double z, int value, @javax.annotation.Nullable org.bukkit.entity.ExperienceOrb.SpawnReason reason, @javax.annotation.Nullable Entity triggerId, @javax.annotation.Nullable Entity sourceId) {
        """);
        source.insert("before ExperienceOrb/<init>(Level, double, double, double, int)/use x", """
                this.sourceEntityId = sourceId != null ? sourceId.getUUID() : null;
                this.triggerEntityId = triggerId != null ? triggerId.getUUID() : null;
                this.spawnReason = reason != null ? reason : org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
                // Paper end
        """);
        source.insert("before ExperienceOrb/tick()/access xo", """
                Player prevTarget = this.followingPlayer;// CraftBukkit - store old target
        """);
        source.replace("before ExperienceOrb/tick()/if [6/10]", "before ExperienceOrb/tick()/vec3", """
                // CraftBukkit start
                boolean cancelled = false;
                if (this.followingPlayer != prevTarget) {
                    EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this, this.followingPlayer, (this.followingPlayer != null) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.FORGOT_TARGET);
                    LivingEntity target = (event.getTarget() == null) ? null : ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                    cancelled = event.isCancelled();

                    if (cancelled) {
                        this.followingPlayer = prevTarget;
                    } else {
                        this.followingPlayer = (target instanceof Player) ? (Player) target : null;
                    }
                }

                if (this.followingPlayer != null && !cancelled) {
                    // CraftBukkit end
        """);
        source.replace("ExperienceOrb/tick()/call discard", """
                    this.discard(EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("head ExperienceOrb/award(ServerLevel, Vec3, int)", """
                // Paper start - add reasons for orbs
                award(level, pos, amount, null, null, null);
            }
            public static void award(ServerLevel level, Vec3 pos, int amount, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId) {
                award(level, pos, amount, reason, triggerId, null);
            }
            public static void award(ServerLevel level, Vec3 pos, int amount, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId, Entity sourceId) {
                // Paper end - add reasons for orbs
        """);
        source.replace("ExperienceOrb/award(ServerLevel, Vec3, int)/call x", """
                        level.addFreshEntity(new ExperienceOrb(level, pos.x(), pos.y(), pos.z(), experienceValue, reason, triggerId, sourceId)); // Paper - add reason
        """);
        source.insert("head ExperienceOrb/tryMergeToExisting(ServerLevel, Vec3, int)", """
                // Paper - TODO some other event for this kind of merge
        """);
        source.insert("head ExperienceOrb/merge(ExperienceOrb)", """
                // Paper start - call orb merge event
                if (!new com.destroystokyo.paper.event.entity.ExperienceOrbMergeEvent((org.bukkit.entity.ExperienceOrb) this.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) orb.getBukkitEntity()).callEvent()) {
                    return;
                }
                // Paper end - call orb merge event
        """);
        source.replace("before ExperienceOrb/merge(ExperienceOrb)/call discard", "tail ExperienceOrb/merge(ExperienceOrb)", """
                orb.discard(EntityRemoveEvent.Cause.MERGE); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ExperienceOrb/hurtServer(ServerLevel, DamageSource, float)/call discard", """
                        this.discard(EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ExperienceOrb/addAdditionalSaveData(CompoundTag)/access value", """
                compound.putInt("Value", this.value); // Paper - save as Integer
        """);
        source.insert("tail ExperienceOrb/addAdditionalSaveData(CompoundTag)", """
                this.savePaperNBT(compound); // Paper
        """);
        source.replace("ExperienceOrb/readAdditionalSaveData(CompoundTag)/access value", """
                this.value = compound.getInt("Value"); // Paper - load as Integer
        """);
        source.insert("tail ExperienceOrb/readAdditionalSaveData(CompoundTag)", """
                this.loadPaperNBT(compound); // Paper
        """);
        source.replace("after ExperienceOrb/playerTouch(Player)/instance_of", "after ExperienceOrb/playerTouch(Player)/assignment", """
                    if (entity.takeXpDelay == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper - PlayerPickupExperienceEvent
                        entity.takeXpDelay = CraftEventFactory.callPlayerXpCooldownEvent(entity, 2, PlayerExpCooldownChangeEvent.ChangeReason.PICKUP_ORB).getNewCooldown(); // CraftBukkit - entityhuman.takeXpDelay = 2;
        """);
        source.replace("ExperienceOrb/playerTouch(Player)/call giveExperiencePoints", """
                            entity.giveExperiencePoints(CraftEventFactory.callPlayerExpChangeEvent(entity, this).getAmount()); // CraftBukkit - this.value -> event.getAmount() // Paper - supply experience orb object
        """);
        source.replace("ExperienceOrb/playerTouch(Player)/call discard", """
                            this.discard(EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ExperienceOrb/repairPlayerItems(ServerPlayer, int)/call setDamageValue", """
                    // CraftBukkit start
                    // Paper start - mending event
                    final int consumedExperience = min > 0 ? min * value / i : 0;
                    org.bukkit.event.player.PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(player, this, itemStack, randomItemWith.get().inSlot(), min, consumedExperience);
                    // Paper end - mending event
                    min = event.getRepairAmount();
                    if (event.isCancelled()) {
                        return value;
                    }
                    // CraftBukkit end
        """);
        source.replace("ExperienceOrb/repairPlayerItems(ServerPlayer, int)/i1", """
                        int i1 = value - min * value / i; // Paper - diff on change - expand PlayerMendEvents
        """);
        source.insert("before ExperienceOrb/repairPlayerItems(ServerPlayer, int)/use this", """
                            // this.value = l; // CraftBukkit - update exp value of orb for PlayerItemMendEvent calls // Paper - the value field should not be mutated here because it doesn't take "count" into account
        """);
        source.insert("head ExperienceOrb/getExperienceValue(int)", """
                // CraftBukkit start
                if (expValue > 162670129) return expValue - 100000;
                if (expValue > 81335063) return 81335063;
                if (expValue > 40667527) return 40667527;
                if (expValue > 20333759) return 20333759;
                if (expValue > 10166857) return 10166857;
                if (expValue > 5083423) return 5083423;
                if (expValue > 2541701) return 2541701;
                if (expValue > 1270849) return 1270849;
                if (expValue > 635413) return 635413;
                if (expValue > 317701) return 317701;
                if (expValue > 158849) return 158849;
                if (expValue > 79423) return 79423;
                if (expValue > 39709) return 39709;
                if (expValue > 19853) return 19853;
                if (expValue > 9923) return 9923;
                if (expValue > 4957) return 4957;
                // CraftBukkit end
        """);
    }
}
