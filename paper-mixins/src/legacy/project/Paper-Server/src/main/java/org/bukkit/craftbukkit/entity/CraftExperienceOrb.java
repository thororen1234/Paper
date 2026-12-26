package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
//? if < 1.20.4 {
/*import org.bukkit.entity.EntityType;
*///?}
import org.bukkit.entity.ExperienceOrb;

public class CraftExperienceOrb extends CraftEntity implements ExperienceOrb {
    public CraftExperienceOrb(CraftServer server, net.minecraft.world.entity.ExperienceOrb entity) {
        super(server, entity);
    }

    @Override
    public int getExperience() {
        return this.getHandle().value;
    }

    @Override
    public void setExperience(int value) {
        this.getHandle().value = value;
    }

    // Paper start
    public java.util.UUID getTriggerEntityId() {
        return getHandle().triggerEntityId;
    }
    public java.util.UUID getSourceEntityId() {
        return getHandle().sourceEntityId;
    }
    public SpawnReason getSpawnReason() {
        return getHandle().spawnReason;
    }
    // Paper end

    @Override
    public net.minecraft.world.entity.ExperienceOrb getHandle() {
        //? if >= 1.20.4 {
        return (net.minecraft.world.entity.ExperienceOrb) this.entity;
        //?} else {
        /*return (net.minecraft.world.entity.ExperienceOrb) entity;
        *///?}
    }

    @Override
    public String toString() {
        return "CraftExperienceOrb";
    }
    //? if < 1.20.4 {
    /*@Override
    public EntityType getType() {
        return EntityType.EXPERIENCE_ORB;
    }
    *///?}
}
