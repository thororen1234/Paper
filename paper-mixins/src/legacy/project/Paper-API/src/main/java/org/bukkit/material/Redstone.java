package org.bukkit.material;

/**
 * Indicated a Material that may carry or create a Redstone current
 */
//? if >= 1.19.4 {
@Deprecated // Paper
//?}
public interface Redstone {

    /**
     * Gets the current state of this Material, indicating if it's powered or
     * unpowered
     *
     * @return true if powered, otherwise false
     */
    public boolean isPowered();
}
