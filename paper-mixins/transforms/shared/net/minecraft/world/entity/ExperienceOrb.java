package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("after ExperienceOrb/annotation", "before ExperienceOrb/<init>(Level, double, double, double, int)", """
                // Paper start
                public java.util.@Nullable UUID sourceEntityId;
                public java.util.@Nullable UUID triggerEntityId;
                public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;

                private void loadPaperNBT(ValueInput input) {
                    input.read("Paper.ExpData", net.minecraft.nbt.CompoundTag.CODEC).ifPresent(expData -> {
                        this.sourceEntityId = expData.read("source", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
                        this.triggerEntityId = expData.read("trigger", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
                        expData.getString("reason").ifPresent(reason -> {
                            try {
                                this.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.valueOf(reason);
                            } catch (Exception e) {
                                this.level().getCraftServer().getLogger().warning("Invalid spawnReason set for experience orb: " + e.getMessage() + " - " + reason);
                            }
                        });
                    });
                }
                private void savePaperNBT(ValueOutput output) {
                    net.minecraft.nbt.CompoundTag expData = new net.minecraft.nbt.CompoundTag();
                    expData.storeNullable("source", net.minecraft.core.UUIDUtil.CODEC, this.sourceEntityId);
                    expData.storeNullable("trigger", net.minecraft.core.UUIDUtil.CODEC, this.triggerEntityId);
                    if (this.spawnReason != org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN) {
                        expData.putString("reason", this.spawnReason.name());
                    }
                    output.store("Paper.ExpData", net.minecraft.nbt.CompoundTag.CODEC, expData);
                }
                // Paper end
                @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - overload ctor
            """);
        } else {
            source.insert("before ExperienceOrb/<init>(Level, double, double, double, int)", """
                // Paper start
                public java.util.@Nullable UUID sourceEntityId;
                public java.util.@Nullable UUID triggerEntityId;
                public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;

                private void loadPaperNBT(ValueInput input) {
                    input.read("Paper.ExpData", net.minecraft.nbt.CompoundTag.CODEC).ifPresent(expData -> {
                        this.sourceEntityId = expData.read("source", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
                        this.triggerEntityId = expData.read("trigger", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
                        expData.getString("reason").ifPresent(reason -> {
                            try {
                                this.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.valueOf(reason);
                            } catch (Exception e) {
                                this.level().getCraftServer().getLogger().warning("Invalid spawnReason set for experience orb: " + e.getMessage() + " - " + reason);
                            }
                        });
                    });
                }
                private void savePaperNBT(ValueOutput output) {
                    net.minecraft.nbt.CompoundTag expData = new net.minecraft.nbt.CompoundTag();
                    expData.storeNullable("source", net.minecraft.core.UUIDUtil.CODEC, this.sourceEntityId);
                    expData.storeNullable("trigger", net.minecraft.core.UUIDUtil.CODEC, this.triggerEntityId);
                    if (this.spawnReason != org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN) {
                        expData.putString("reason", this.spawnReason.name());
                    }
                    output.store("Paper.ExpData", net.minecraft.nbt.CompoundTag.CODEC, expData);
                }
                // Paper end
                @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - overload ctor
            """);
        }
        source.replace("ExperienceOrb/<init>(Level, double, double, double, int)/call this", """
            // Paper start - add reasons for orbs
                this(level, x, y, z, value, null, null, null);
            }
            public ExperienceOrb(final Level level, final double x, final double y, final double z, final int value, org.bukkit.entity.ExperienceOrb.@Nullable SpawnReason reason, final @Nullable Entity triggerId, final @Nullable Entity sourceId) {
                this(level, new Vec3(x, y, z), Vec3.ZERO, value, reason, triggerId, sourceId);
            // Paper end - add reasons for orbs
        """);
        source.insert("before ExperienceOrb/<init>(Level, Vec3, Vec3, int)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - overload ctor\n");
        source.insert("before ExperienceOrb/<init>(Level, Vec3, Vec3, int)/call this", """
            // Paper start - add reasons for orbs
                this(level, pos, roughly, value, null, null, null);
            }
            public ExperienceOrb(final Level level, final Vec3 pos, final Vec3 roughly, final int value, org.bukkit.entity.ExperienceOrb.@Nullable SpawnReason reason, final @Nullable Entity triggerId, final @Nullable Entity sourceId) {
            // Paper end - add reasons for orbs
        """);
        source.insert("after ExperienceOrb/<init>(Level, Vec3, Vec3, int)/call this", """
                // Paper start - add reasons for orbs
                this.sourceEntityId = sourceId != null ? sourceId.getUUID() : null;
                this.triggerEntityId = triggerId != null ? triggerId.getUUID() : null;
                this.spawnReason = reason != null ? reason : org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
                // Paper end - add reasons for orbs
        """);
        source.replace("ExperienceOrb/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ExperienceOrb/followNearbyPlayer()/call distanceToSqr", """
                    Player prevTarget = this.followingPlayer; // CraftBukkit - store old target
            """);
        } else {
            source.insert("before ExperienceOrb/followNearbyPlayer()/equal_to", "        Player prevTarget = this.followingPlayer; // CraftBukkit - store old target\n");
        }
        source.replace("ExperienceOrb/followNearbyPlayer()/not_equal_to [2/2]", """
                // CraftBukkit start
                boolean cancelled = false;
                if (this.followingPlayer != prevTarget) {
                    org.bukkit.event.entity.EntityTargetLivingEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(
                        this, this.followingPlayer, (this.followingPlayer != null) ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET
                    );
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
        source.insert("before ExperienceOrb/awardWithDirection(ServerLevel, Vec3, Vec3, int)/while_loop", """
            // Paper start - add reason to orbs
                awardWithDirection(level, pos, roughDirection, amount, null, null, null);
            }
            public static void awardWithDirection(final ServerLevel level, final Vec3 pos, final Vec3 roughDirection, int amount, org.bukkit.entity.ExperienceOrb.@Nullable SpawnReason reason, final @Nullable Entity triggerId, final @Nullable Entity sourceId) {
            // Paper end - add reason to orbs
        """);
        source.replace("ExperienceOrb/awardWithDirection(ServerLevel, Vec3, Vec3, int)/call addFreshEntity", """
                        level.addFreshEntity(new ExperienceOrb(level, pos, roughDirection, newCount, reason, triggerId, sourceId)); // Paper - add reason to orbs
        """);
        source.insert("before ExperienceOrb/tryMergeToExisting(ServerLevel, Vec3, int)/call ofSize", """
                // Paper - TODO some other event for this kind of merge
        """);
        source.replace("ExperienceOrb/tryMergeToExisting(ServerLevel, Vec3, int)/call nextInt", """
                int id = level.getRandom().nextInt(io.papermc.paper.configuration.GlobalConfiguration.get().misc.xpOrbGroupsPerArea.or(ORB_GROUPS_PER_AREA)); // Paper - Configure how many orb groups per area
        """);
        source.replace("ExperienceOrb/canMerge(ExperienceOrb, int, int)/call getId", """
                return !orb.isRemoved() && (orb.getId() - id) % io.papermc.paper.configuration.GlobalConfiguration.get().misc.xpOrbGroupsPerArea.or(ORB_GROUPS_PER_AREA) == 0 && orb.getValue() == value; // Paper - Configure how many orbs will merge together
        """);
        source.insert("before ExperienceOrb/merge(ExperienceOrb)/plus", """
                // Paper start - call orb merge event
                if (!new com.destroystokyo.paper.event.entity.ExperienceOrbMergeEvent((org.bukkit.entity.ExperienceOrb) this.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) orb.getBukkitEntity()).callEvent()) {
                    return;
                }
                // Paper end - call orb merge event
        """);
        source.replace("ExperienceOrb/merge(ExperienceOrb)/call discard", """
                orb.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.MERGE); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ExperienceOrb/hurtServer(ServerLevel, DamageSource, float)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ExperienceOrb/addAdditionalSaveData(ValueOutput)/call getValue", """
                output.putInt("Value", this.getValue()); // Paper - save as Integer
        """);
        source.insert("after ExperienceOrb/addAdditionalSaveData(ValueOutput)/call putInt", "        this.savePaperNBT(output); // Paper\n");
        source.replace("ExperienceOrb/readAdditionalSaveData(ValueInput)/call setValue", """
                this.setValue(input.getIntOr("Value", 0)); // Paper - load as Integer
        """);
        source.insert("after ExperienceOrb/readAdditionalSaveData(ValueInput)/call read", "        this.loadPaperNBT(input); // Paper\n");
        source.replace("after ExperienceOrb/playerTouch(Player)/instance_of", "after ExperienceOrb/playerTouch(Player)/assignment", """
                    if (player.takeXpDelay == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper - PlayerPickupExperienceEvent
                        player.takeXpDelay = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerXpCooldownEvent(player, 2, org.bukkit.event.player.PlayerExpCooldownChangeEvent.ChangeReason.PICKUP_ORB).getNewCooldown(); // CraftBukkit - entity.takeXpDelay = 2;
        """);
        source.replace("ExperienceOrb/playerTouch(Player)/call giveExperiencePoints", """
                            player.giveExperiencePoints(org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerExpChangeEvent(player, this, remaining).getAmount()); // CraftBukkit - remaining -> event.getAmount() // Paper - supply experience orb
        """);
        source.replace("ExperienceOrb/playerTouch(Player)/call discard", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ExperienceOrb/repairPlayerItems(ServerPlayer, int)/call setDamageValue", """
                    // CraftBukkit start
                    // Paper start - mending event
                    final int consumedExperience = repair > 0 ? repair * amount / toRepairFromXpAmount : 0;
                    org.bukkit.event.player.PlayerItemMendEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerItemMendEvent(player, this, itemStack, selected.get().inSlot(), repair, consumedExperience);
                    // Paper end - mending event
                    repair = event.getRepairAmount();
                    if (event.isCancelled()) {
                        return amount;
                    }
                    // CraftBukkit end
        """);
        source.replace("ExperienceOrb/repairPlayerItems(ServerPlayer, int)/divide", """
                        int remaining = amount - repair * amount / toRepairFromXpAmount; // Paper - diff on change - expand PlayerMendEvents
        """);
        source.insert("after ExperienceOrb/getExperienceValue(int)/maxValue", """
                // CraftBukkit start
                if (maxValue > 162670129) return maxValue - 100000;
                if (maxValue > 81335063) return 81335063;
                if (maxValue > 40667527) return 40667527;
                if (maxValue > 20333759) return 20333759;
                if (maxValue > 10166857) return 10166857;
                if (maxValue > 5083423) return 5083423;
                if (maxValue > 2541701) return 2541701;
                if (maxValue > 1270849) return 1270849;
                if (maxValue > 635413) return 635413;
                if (maxValue > 317701) return 317701;
                if (maxValue > 158849) return 158849;
                if (maxValue > 79423) return 79423;
                if (maxValue > 39709) return 39709;
                if (maxValue > 19853) return 19853;
                if (maxValue > 9923) return 9923;
                if (maxValue > 4957) return 4957;
                // CraftBukkit end
        """);
    }
}
