package org.bukkit.craftbukkit.entity;

//? if >= 1.16.5 {
import net.minecraft.world.entity.animal.EntityTurtle;
//?} else {
/*import net.minecraft.server.EntityTurtle;
import net.minecraft.server.MCUtil;
import org.bukkit.Location;
*///?}
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Turtle;

public class CraftTurtle extends CraftAnimals implements Turtle {

    public CraftTurtle(CraftServer server, EntityTurtle entity) {
        super(server, entity);
    }

    @Override
    public EntityTurtle getHandle() {
        return (EntityTurtle) super.getHandle();
    }

    @Override
    public String toString() {
        return "CraftTurtle";
    }

    @Override
    public EntityType getType() {
        return EntityType.TURTLE;
    }

    // Paper start
    @Override
    //? if >= 1.16.5 {
    public org.bukkit.Location getHome() {
        return net.minecraft.server.MCUtil.toLocation(getHandle().world, getHandle().getHomePos());
    //?} else {
    /*public Location getHome() {
        return MCUtil.toLocation(getHandle().world, getHandle().getHome());
    *///?}
    }

    @Override
    //? if >= 1.16.5 {
    public void setHome(org.bukkit.Location location) {
        getHandle().setHomePos(net.minecraft.server.MCUtil.toBlockPosition(location));
    //?} else {
    /*public void setHome(Location location) {
        getHandle().setHome(MCUtil.toBlockPosition(location));
    *///?}
    }

    @Override
    public boolean isGoingHome() {
        return getHandle().isGoingHome();
    }

    @Override
    public boolean isDigging() {
        return getHandle().isDigging();
    }

    @Override
    public boolean hasEgg() {
        return getHandle().hasEgg();
    }

    @Override
    public void setHasEgg(boolean hasEgg) {
        getHandle().setHasEgg(hasEgg);
    }
    // Paper end
}
