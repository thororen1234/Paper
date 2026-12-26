/**
 * Automatically generated file, changes will be lost.
 */
package org.bukkit.craftbukkit.block.impl;

public final class CraftPiglinWallSkull extends org.bukkit.craftbukkit.block.data.CraftBlockData implements org.bukkit.block.data.Directional {

    public CraftPiglinWallSkull() {
        super();
    }

    public CraftPiglinWallSkull(net.minecraft.world.level.block.state.BlockState state) {
        super(state);
    }

    // org.bukkit.craftbukkit.block.data.CraftDirectional

    private static final net.minecraft.world.level.block.state.properties.EnumProperty<?> FACING = getEnum(net.minecraft.world.level.block.PiglinWallSkullBlock.class, "facing");

    @Override
    public org.bukkit.block.BlockFace getFacing() {
        //? if >= 1.20.4 {
        return this.get(CraftPiglinWallSkull.FACING, org.bukkit.block.BlockFace.class);
        //?} else {
        /*return get(CraftPiglinWallSkull.FACING, org.bukkit.block.BlockFace.class);
        *///?}
    }

    @Override
    public void setFacing(org.bukkit.block.BlockFace facing) {
        //? if >= 1.20.4 {
        this.set(CraftPiglinWallSkull.FACING, facing);
        //?} else {
        /*set(CraftPiglinWallSkull.FACING, facing);
        *///?}
    }

    @Override
    public java.util.Set<org.bukkit.block.BlockFace> getFaces() {
        //? if >= 1.20.4 {
        return this.getValues(CraftPiglinWallSkull.FACING, org.bukkit.block.BlockFace.class);
        //?} else {
        /*return getValues(CraftPiglinWallSkull.FACING, org.bukkit.block.BlockFace.class);
        *///?}
    }
}
