package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Vindicator;

public class CraftVindicator extends CraftIllager implements Vindicator {

    public CraftVindicator(CraftServer server, net.minecraft.world.entity.monster.Vindicator entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.monster.Vindicator getHandle() {
        return (net.minecraft.world.entity.monster.Vindicator) super.getHandle();
    }

    @Override
    public String toString() {
        return "CraftVindicator";
    }

    @Override
    public EntityType getType() {
        return EntityType.VINDICATOR;
    }

    //? if >= 1.18.2 {
    @Override
    //?} else {
    /*// Paper start
    *///?}
    public boolean isJohnny() {
        //? if >= 1.18.2 {
        return this.getHandle().isJohnny;
        //?} else {
        /*return getHandle().isJohnny;
        *///?}
    }

    //? if >= 1.18.2 {
    @Override
    //?}
    public void setJohnny(boolean johnny) {
        //? if >= 1.18.2 {
        this.getHandle().isJohnny = johnny;
        //?} else {
        /*getHandle().isJohnny = johnny;
        *///?}
    }
    //? if < 1.18.2 {
    /*// Paper end
    *///?}
}
