package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityExperienceOrb/targetTime", """
            // Paper start
            public java.util.UUID sourceEntityId;
            public java.util.UUID triggerEntityId;
            public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;

            private void loadPaperNBT(NBTTagCompound nbttagcompound) {
                if (!nbttagcompound.hasKeyOfType("Paper.ExpData", 10)) { // 10 = compound
                    return;
                }
                NBTTagCompound comp = nbttagcompound.getCompound("Paper.ExpData");
                if (comp.hasUUID("source")) {
                    this.sourceEntityId = comp.getUUID("source");
                }
                if (comp.hasUUID("trigger")) {
                    this.triggerEntityId = comp.getUUID("trigger");
                }
                if (comp.hasKey("reason")) {
                    String reason = comp.getString("reason");
                    try {
                        this.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.valueOf(reason);
                    } catch (Exception e) {
                        this.world.getServer().getLogger().warning("Invalid spawnReason set for experience orb: " + e.getMessage() + " - " + reason);
                    }
                }
            }
            private void savePaperNBT(NBTTagCompound nbttagcompound) {
                NBTTagCompound comp = new NBTTagCompound();
                if (this.sourceEntityId != null) {
                    comp.setUUID("source", this.sourceEntityId);
                }
                if (this.triggerEntityId != null) {
                    comp.setUUID("trigger", triggerEntityId);
                }
                if (this.spawnReason != null && this.spawnReason != org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN) {
                    comp.setString("reason", this.spawnReason.name());
                }
                nbttagcompound.set("Paper.ExpData", comp);
            }
        """);
        source.insert("head EntityExperienceOrb/<init>(World, double, double, double, int)", """
                this(world, d0, d1, d2, i, null, null);
            }

            public EntityExperienceOrb(World world, double d0, double d1, double d2, int i, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId) {
                this(world, d0, d1, d2, i, reason, triggerId, null);
            }

            public EntityExperienceOrb(World world, double d0, double d1, double d2, int i, org.bukkit.entity.ExperienceOrb.SpawnReason reason, Entity triggerId, Entity sourceId) {
        """);
        source.insert("after EntityExperienceOrb/<init>(World, double, double, double, int)/call this", """
                this.sourceEntityId = sourceId != null ? sourceId.getUniqueID() : null;
                this.triggerEntityId = triggerId != null ? triggerId.getUniqueID() : null;
                this.spawnReason = reason != null ? reason : org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
                // Paper end
        """);
        source.insert("after EntityExperienceOrb/tick()/call tick", """
                EntityHuman prevTarget = this.targetPlayer;// CraftBukkit - store old target
        """);
        source.replace("before EntityExperienceOrb/tick()/if [9/13]", "before EntityExperienceOrb/tick()/vec3d", """
                // CraftBukkit start
                boolean cancelled = false;
                if (this.targetPlayer != prevTarget) {
                    EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this, targetPlayer, (targetPlayer != null) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.FORGOT_TARGET);
                    EntityLiving target = (event.getTarget() == null) ? null : ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                    cancelled = event.isCancelled();

                    if (cancelled) {
                        targetPlayer = prevTarget;
                    } else {
                        targetPlayer = (target instanceof EntityHuman) ? (EntityHuman) target : null;
                    }
                }

                if (this.targetPlayer != null && !cancelled) {
                    // CraftBukkit end
        """);
        source.replace("head EntityExperienceOrb/burn(int)", "after EntityExperienceOrb/burn(int)/i", """
            protected void burn(float i) { // CraftBukkit - int -> float
        """);
        source.replace("after EntityExperienceOrb/b(NBTTagCompound)/access c", "tail EntityExperienceOrb/b(NBTTagCompound)", """
                nbttagcompound.setInt("Value", this.value); // Paper - save as Integer
                this.savePaperNBT(nbttagcompound); // Paper
        """);
        source.replace("after EntityExperienceOrb/a(NBTTagCompound)/access c", "tail EntityExperienceOrb/a(NBTTagCompound)", """
                this.value = nbttagcompound.getInt("Value"); // Paper - load as Integer
                this.loadPaperNBT(nbttagcompound); // Paper
        """);
        source.replace("EntityExperienceOrb/pickup(EntityHuman)/equal_to",
        //? if >= 1.15.2 {
            """
                    if (this.d == 0 && entityhuman.bC == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(((EntityPlayer) entityhuman).getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper
        """);
        //?} else {
        /*    """
                    if (this.d == 0 && entityhuman.bF == 0 && new com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent(((EntityPlayer) entityhuman).getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) this.getBukkitEntity()).callEvent()) { // Paper
        """);
        *///?}
        source.replace("before EntityExperienceOrb/pickup(EntityHuman)/minus_assignment", "after EntityExperienceOrb/pickup(EntityHuman)/minus", """
                                // CraftBukkit start
                                org.bukkit.event.player.PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(entityhuman, this, itemstack, i);
                                i = event.getRepairAmount();
                                if (!event.isCancelled()) {
                                    this.value -= this.b(i);
                                    itemstack.setDamage(itemstack.getDamage() - i);
                                }
                                // CraftBukkit end
        """);
        source.replace("after EntityExperienceOrb/pickup(EntityHuman)/greater_than", "after EntityExperienceOrb/pickup(EntityHuman)/call giveExp", """
                            entityhuman.giveExp(CraftEventFactory.callPlayerExpChangeEvent(entityhuman, this).getAmount()); // CraftBukkit - this.value -> event.getAmount() // Paper - supply experience orb object
        """);
        source.insert("before EntityExperienceOrb/b(int)", """
            public int durToXp(int i) { return b(i); } // Paper OBFHELPER
        """);
        source.insert("before EntityExperienceOrb/c(int)", """
            public int xpToDur(int i) { return c(i); } // Paper OBFHELPER
        """);
        source.insert("head EntityExperienceOrb/getOrbValue(int)", """
                // CraftBukkit start
                if (i > 162670129) return i - 100000;
                if (i > 81335063) return 81335063;
                if (i > 40667527) return 40667527;
                if (i > 20333759) return 20333759;
                if (i > 10166857) return 10166857;
                if (i > 5083423) return 5083423;
                if (i > 2541701) return 2541701;
                if (i > 1270849) return 1270849;
                if (i > 635413) return 635413;
                if (i > 317701) return 317701;
                if (i > 158849) return 158849;
                if (i > 79423) return 79423;
                if (i > 39709) return 39709;
                if (i > 19853) return 19853;
                if (i > 9923) return 9923;
                if (i > 4957) return 4957;
                // CraftBukkit end
        """);
    }
}
