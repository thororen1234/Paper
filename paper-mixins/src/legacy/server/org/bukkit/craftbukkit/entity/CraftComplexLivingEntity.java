package org.bukkit.craftbukkit.entity;

//? if >= 1.16.5 {
import net.minecraft.world.entity.EntityInsentient; // Paper
import net.minecraft.world.entity.EntityLiving;
//?} else if >= 1.13.2 {
/*import net.minecraft.server.EntityInsentient;
import net.minecraft.server.EntityLiving;
*///?} else {
/*import com.destroystokyo.paper.entity.CraftSentientNPC;
import net.minecraft.server.EntityInsentient;
import net.minecraft.server.EntityLiving;
*///?}
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ComplexLivingEntity;

//? if >= 1.13.2 {
public abstract class CraftComplexLivingEntity extends CraftMob implements ComplexLivingEntity { // Paper
    public CraftComplexLivingEntity(CraftServer server, EntityInsentient entity) { // Paper
//?} else {
/*public abstract class CraftComplexLivingEntity extends CraftLivingEntity implements ComplexLivingEntity, CraftSentientNPC { // Paper
    public CraftComplexLivingEntity(CraftServer server, EntityLiving entity) {
*///?}
        super(server, entity);
    }

    @Override
    public EntityInsentient getHandle() { // Paper
        return (EntityInsentient) entity; // Paper
    }

    @Override
    public String toString() {
        return "CraftComplexLivingEntity";
    }
}
