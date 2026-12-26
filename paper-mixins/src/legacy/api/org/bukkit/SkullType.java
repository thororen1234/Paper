package org.bukkit;

/**
 * Represents the different types of skulls.
 * @deprecated check {@link Material} instead
 */
//? if >= 1.21.1 {
@Deprecated(forRemoval = true, since = "1.13")
//?} else {
/*@Deprecated
*///?}
public enum SkullType {
    SKELETON,
    WITHER,
    ZOMBIE,
    PLAYER,
    CREEPER,
    //? if >= 1.19.4 {
    DRAGON,
    PIGLIN;
    //?} else {
    /*DRAGON;
    *///?}
}
