package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ExperienceOrb/followingPlayer", """
            // Paper start
            @javax.annotation.Nullable
            public java.util.UUID sourceEntityId;
            @javax.annotation.Nullable
            public java.util.UUID triggerEntityId;
            public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
        """);
        source.insert("before ExperienceOrb/<init>(Level, double, double, double, int)", """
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

            @io.papermc.paper.annotation.DoNotUse
            @Deprecated
        """);
        source.insert("head ExperienceOrb/<init>(Level, double, double, double, int)", """
                this(world, x, y, z, amount, null, null);
            }

            public ExperienceOrb(Level world, double x, double y, double z, int amount, @javax.annotation.Nullable org.bukkit.entity.ExperienceOrb.SpawnReason reason, @javax.annotation.Nullable Entity triggerId) {
                this(world, x, y, z, amount, reason, triggerId, null);
            }

            public ExperienceOrb(Level world, double x, double y, double z, int amount, @javax.annotation.Nullable org.bukkit.entity.ExperienceOrb.SpawnReason reason, @javax.annotation.Nullable Entity triggerId, @javax.annotation.Nullable Entity sourceId) {
        """);
        source.insert("after ExperienceOrb/<init>(Level, double, double, double, int)/call this", """
                this.sourceEntityId = sourceId != null ? sourceId.getUUID() : null;
                this.triggerEntityId = triggerId != null ? triggerId.getUUID() : null;
                this.spawnReason = reason != null ? reason : org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
                // Paper end
        """);
        source.insert("head ExperienceOrb/award(ServerLevel, Vec3, int)", """
                // Paper start - add reasons for orbs
                award(world, pos, amount, null, null, null);
            }
            public static void award(ServerLevel world, Vec3 pos, int amount, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId) {
                award(world, pos, amount, reason, triggerId, null);
            }
            public static void award(ServerLevel world, Vec3 pos, int amount, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId, Entity sourceId) {
                // Paper end - add reasons for orbs
        """);
        source.replace("ExperienceOrb/award(ServerLevel, Vec3, int)/call x", """
                        world.addFreshEntity(new ExperienceOrb(world, pos.x(), pos.y(), pos.z(), j, reason, triggerId, sourceId)); // Paper - add reason
        """);
        //? if >= 1.20.6 {
        source.insert("head ExperienceOrb/tryMergeToExisting(ServerLevel, Vec3, int)", """
                // Paper - TODO some other event for this kind of merge
        """);
        source.insert("head ExperienceOrb/merge(ExperienceOrb)", """
                // Paper start - call orb merge event
                if (!new com.destroystokyo.paper.event.entity.ExperienceOrbMergeEvent((org.bukkit.entity.ExperienceOrb) this.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) other.getBukkitEntity()).callEvent()) {
                    return;
                }
                // Paper end - call orb merge event
        """);
        //?}
        source.replace("after ExperienceOrb/addAdditionalSaveData(CompoundTag)/access age", "before ExperienceOrb/addAdditionalSaveData(CompoundTag)/call putInt", """
                nbt.putInt("Value", this.value); // Paper - save as Integer
        """);
        source.insert("tail ExperienceOrb/addAdditionalSaveData(CompoundTag)", """
                this.savePaperNBT(nbt); // Paper
        """);
        source.replace("after ExperienceOrb/readAdditionalSaveData(CompoundTag)/access age", "before ExperienceOrb/readAdditionalSaveData(CompoundTag)/call max", """
                this.value = nbt.getInt("Value"); // Paper - load as Integer
        """);
        source.insert("tail ExperienceOrb/readAdditionalSaveData(CompoundTag)", """
                this.loadPaperNBT(nbt); // Paper
        """);
        //? if >= 1.21.1 {
        source.replace("after ExperienceOrb/playerTouch(Player)/instance_of", "before ExperienceOrb/playerTouch(Player)/assignment", """
                    if (player.takeXpDelay == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(entityplayer.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper - PlayerPickupExperienceEvent
        """);
        //?} else {
        /*source.replace("after ExperienceOrb/playerTouch(Player)/call level", "before ExperienceOrb/playerTouch(Player)/assignment", """
                    if (player.takeXpDelay == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper - PlayerPickupExperienceEvent
        """);
        *///?}
        source.replace("after ExperienceOrb/playerTouch(Player)/greater_than", "after ExperienceOrb/playerTouch(Player)/call getAmount", """
                            player.giveExperiencePoints(CraftEventFactory.callPlayerExpChangeEvent(player, this).getAmount()); // CraftBukkit - this.value -> event.getAmount() // Paper - supply experience orb object
        """);
        //? if >= 1.21.1 {
        source.replace("ExperienceOrb/repairPlayerItems(ServerPlayer, int)/event", """
                    // Paper start - mending event
                    final int consumedExperience = k > 0 ? k * amount / j : 0;
                    org.bukkit.event.player.PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(player, this, itemstack, optional.get().inSlot(), k, consumedExperience);
                    // Paper end - mending event
        """);
        source.replace("ExperienceOrb/repairPlayerItems(ServerPlayer, int)/l", """
                        int l = amount - k * amount / j; // Paper - diff on change - expand PlayerMendEvents
        """);
        source.replace("before ExperienceOrb/repairPlayerItems(ServerPlayer, int)/access value", "before ExperienceOrb/repairPlayerItems(ServerPlayer, int)/call repairPlayerItems", """
                            // this.value = l; // CraftBukkit - update exp value of orb for PlayerItemMendEvent calls // Paper - the value field should not be mutated here because it doesn't take "count" into account
        """);
        //?} else if >= 1.20.6 {
        /*source.replace("ExperienceOrb/repairPlayerItems(Player, int)/event", """
                    org.bukkit.event.player.PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(player, this, itemstack, entry.getKey(), j, this::durabilityToXp); // Paper - Expand PlayerItemMendEvent
        """);
        source.replace("before ExperienceOrb/repairPlayerItems(Player, int)/k", "after ExperienceOrb/repairPlayerItems(Player, int)/access value", """
                    int k = amount - event.getDurabilityToXpOperation().applyAsInt(j); // Paper - Expand PlayerItemMendEvent
                    // this.value = k; // CraftBukkit - update exp value of orb for PlayerItemMendEvent calls // Paper - the value field should not be mutated here because it doesn't take "count" into account
                    // Paper start - Expand PlayerItemMendEvent
                    if (j == 0 && amount == k) { // if repair amount is 0 and no xp was removed, don't do recursion; treat as cancelled
                        return k;
                    }
                    // Paper end - Expand PlayerItemMendEvent
        """);
        *///?} else {
        /*source.replace("ExperienceOrb/repairPlayerItems(Player, int)/event", """
                    org.bukkit.event.player.PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(player, this, itemstack, entry.getKey(), j, this::durabilityToXp); // Paper - Expand PlayerItemMendEvent
        """);
        source.replace("ExperienceOrb/repairPlayerItems(Player, int)/k", """
                    int k = amount - event.getDurabilityToXpOperation().applyAsInt(j); // Paper - Expand PlayerItemMendEvent
        """);
        source.insert("after ExperienceOrb/repairPlayerItems(Player, int)/access value", """
                    // Paper start - Expand PlayerItemMendEvent
                    if (j == 0 && amount == k) { // if repair amount is 0 and no xp was removed, don't do recursion; treat as cancelled
                        return k;
                    }
                    // Paper end - Expand PlayerItemMendEvent
        """);
        *///?}
    }
}
