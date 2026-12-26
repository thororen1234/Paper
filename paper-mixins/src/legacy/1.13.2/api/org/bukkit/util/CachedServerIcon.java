package org.bukkit.util;

import org.bukkit.Server;
import org.bukkit.event.server.ServerListPingEvent;
//? if >= 1.13.2 {
import org.jetbrains.annotations.Nullable;
//?}

/**
 * This is a cached version of a server-icon. It's internal representation
 * and implementation is undefined.
 *
 * @see Server#getServerIcon()
 * @see Server#loadServerIcon(java.awt.image.BufferedImage)
 * @see Server#loadServerIcon(java.io.File)
 * @see ServerListPingEvent#setServerIcon(CachedServerIcon)
 */
public interface CachedServerIcon {
    //? if >= 1.13.2 {
    @Nullable
    public String getData(); // Paper
    //?} else {
    /*public String getData(); // Spigot
    *///?}

    // Paper start
    default boolean isEmpty() {
        return getData() == null;
    }
    // Paper end
}
