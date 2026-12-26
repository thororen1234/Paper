package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
//? if < 1.20.4 {
/*import org.bukkit.entity.EntityType;
*///?}
import org.bukkit.entity.SpectralArrow;

public class CraftSpectralArrow extends CraftArrow implements SpectralArrow {

    public CraftSpectralArrow(CraftServer server, net.minecraft.world.entity.projectile.SpectralArrow entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.projectile.SpectralArrow getHandle() {
        //? if >= 1.20.4 {
        return (net.minecraft.world.entity.projectile.SpectralArrow) this.entity;
        //?} else {
        /*return (net.minecraft.world.entity.projectile.SpectralArrow) entity;
        *///?}
    }

    @Override
    public String toString() {
        return "CraftSpectralArrow";
    //? if < 1.20.4 {
    /*}

    @Override
    public EntityType getType() {
        return EntityType.SPECTRAL_ARROW;
    *///?}
    }

    @Override
    public int getGlowingTicks() {
        return this.getHandle().duration;
    }

    @Override
    public void setGlowingTicks(int duration) {
        this.getHandle().duration = duration;
    }
}
