package com.destroystokyo.paper;

//? if >= 1.19.4 {
import org.jetbrains.annotations.ApiStatus;
//?} else {
/*import org.bukkit.*;
*///?}

//? if >= 1.19.4 {
/**
 * Enumeration of different heightmap types maintained by the server. Generally using these maps is much faster
 * than using an iterative search for a block in a given x, z coordinate.
 *
 * @deprecated Upstream has added their own API for using the game heightmaps. See {@link org.bukkit.HeightMap} and the
 * non-deprecated getHighestBlock methods on World such as {@link org.bukkit.World#getHighestBlockAt(org.bukkit.Location, org.bukkit.HeightMap)}.
 */
@Deprecated(forRemoval = true) @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
//?} else {
/*/^*
 * Enumeration of different heightmap types maintained by the server. Generally using these maps is much faster
 * than using an iterative search for a block in a given x, z coordinate.
 *
 * @deprecated Upstream has added their own API for using the game heightmaps. See {@link org.bukkit.HeightMap} and the
 * non-deprecated getHighestBlock methods on World such as {@link org.bukkit.World#getHighestBlockAt(Location, HeightMap)}.
 ^/
@Deprecated
*///?}
public enum HeightmapType {

    //? if >= 1.19.4 {
    /**
     * The highest block used for lighting in the world. Also the block returned by {@link org.bukkit.World#getHighestBlockYAt(int, int)}}
     */
    LIGHT_BLOCKING,
    //?} else {
    /*/^*
     * The highest block used for lighting in the world. Also the block returned by {@link World#getHighestBlockYAt(int, int)}}
     ^/
    LIGHT_BLOCKING,
    *///?}

    /**
     * References the highest block in the world.
     */
    ANY,

    /**
     * References the highest solid block in a world.
     */
    SOLID,

    /**
     * References the highest solid or liquid block in a world.
     */
    SOLID_OR_LIQUID,

    /**
     * References the highest solid or liquid block in a world, excluding leaves.
     */
    SOLID_OR_LIQUID_NO_LEAVES;
}
