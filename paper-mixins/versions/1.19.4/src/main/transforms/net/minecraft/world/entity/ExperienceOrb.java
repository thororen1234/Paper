package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ExperienceOrb/followingPlayer", """
            // Paper start
            public java.util.UUID sourceEntityId;
            public java.util.UUID triggerEntityId;
            public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
        """);
        source.insert("before ExperienceOrb/<init>(Level, double, double, double, int)", """
            private void loadPaperNBT(CompoundTag nbttagcompound) {
                if (!nbttagcompound.contains("Paper.ExpData", 10)) { // 10 = compound
                    return;
                }
                CompoundTag comp = nbttagcompound.getCompound("Paper.ExpData");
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
                        this.level.getCraftServer().getLogger().warning("Invalid spawnReason set for experience orb: " + e.getMessage() + " - " + reason);
                    }
                }
            }
            private void savePaperNBT(CompoundTag nbttagcompound) {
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
                nbttagcompound.put("Paper.ExpData", comp);
            }

            @io.papermc.paper.annotation.DoNotUse
            @Deprecated
        """);
        source.insert("head ExperienceOrb/<init>(Level, double, double, double, int)", """
                this(world, x, y, z, amount, null, null);
            }

            public ExperienceOrb(Level world, double d0, double d1, double d2, int i, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId) {
                this(world, d0, d1, d2, i, reason, triggerId, null);
            }

            public ExperienceOrb(Level world, double d0, double d1, double d2, int i, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId, Entity sourceId) {
        """);
        source.replace("after ExperienceOrb/<init>(Level, double, double, double, int)/call this", "before ExperienceOrb/<init>(Level, double, double, double, int)/type_cast", """
                this.sourceEntityId = sourceId != null ? sourceId.getUUID() : null;
                this.triggerEntityId = triggerId != null ? triggerId.getUUID() : null;
                this.spawnReason = reason != null ? reason : org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
                // Paper end
                this.setPos(d0, d1, d2);
        """);
        source.replace("after ExperienceOrb/<init>(Level, double, double, double, int)/minus", "tail ExperienceOrb/<init>(Level, double, double, double, int)", """
                this.value = i;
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
        source.replace("after ExperienceOrb/playerTouch(Player)/logical_complement", "before ExperienceOrb/playerTouch(Player)/assignment", """
                    if (player.takeXpDelay == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper
        """);
        source.replace("after ExperienceOrb/playerTouch(Player)/greater_than", "after ExperienceOrb/playerTouch(Player)/call getAmount", """
                            player.giveExperiencePoints(CraftEventFactory.callPlayerExpChangeEvent(player, this).getAmount()); // CraftBukkit - this.value -> event.getAmount() // Paper - supply experience orb object
        """);
        source.replace("ExperienceOrb/repairPlayerItems(Player, int)/event", """
                    org.bukkit.event.player.PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(player, this, itemstack, entry.getKey(), j, this::durabilityToXp); // Paper
        """);
        source.replace("ExperienceOrb/repairPlayerItems(Player, int)/k", """
                    int k = amount - event.getDurabilityToXpOperation().applyAsInt(j); // Paper
        """);
        source.insert("after ExperienceOrb/repairPlayerItems(Player, int)/assignment [2/2]", """
                    // Paper start
                    if (j == 0 && amount == k) { // if repair amount is 0 and no xp was removed, don't do recursion; treat as cancelled
                        return k;
                    }
                    // Paper end
        """);
    }
}
