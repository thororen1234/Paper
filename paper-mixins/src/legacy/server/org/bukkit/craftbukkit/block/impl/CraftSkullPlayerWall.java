/**
 * Automatically generated file, changes will be lost.
 */
package org.bukkit.craftbukkit.block.impl;

public final class CraftSkullPlayerWall extends org.bukkit.craftbukkit.block.data.CraftBlockData implements org.bukkit.block.data.Directional {

    public CraftSkullPlayerWall() {
        super();
    }

    public CraftSkullPlayerWall(net.minecraft.world.level.block.state.BlockState state) {
        super(state);
    }

    // org.bukkit.craftbukkit.block.data.CraftDirectional

    private static final net.minecraft.world.level.block.state.properties.EnumProperty<?> FACING = getEnum(net.minecraft.world.level.block.PlayerWallHeadBlock.class, "facing");

    @Override
    public org.bukkit.block.BlockFace getFacing() {
        //? if >= 1.20.4 {
        return this.get(CraftSkullPlayerWall.FACING, org.bukkit.block.BlockFace.class);
        //?} else {
        /*return get(CraftSkullPlayerWall.FACING, org.bukkit.block.BlockFace.class);
        *///?}
    }

    @Override
    public void setFacing(org.bukkit.block.BlockFace facing) {
        //? if >= 1.20.4 {
        this.set(CraftSkullPlayerWall.FACING, facing);
        //?} else {
        /*set(CraftSkullPlayerWall.FACING, facing);
        *///?}
    }

    @Override
    public java.util.Set<org.bukkit.block.BlockFace> getFaces() {
        //? if >= 1.20.4 {
        return this.getValues(CraftSkullPlayerWall.FACING, org.bukkit.block.BlockFace.class);
        //?} else {
        /*return getValues(CraftSkullPlayerWall.FACING, org.bukkit.block.BlockFace.class);
        *///?}
    }
}
