package io.papermc.paper.adventure;

//? if >= 1.18.2 {
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
//?}
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.entity.CraftPlayer;

public final class DisplayNames {
    private DisplayNames() {
    }

    public static String getLegacy(final CraftPlayer player) {
        return getLegacy(player.getHandle());
    }

    public static String getLegacy(final ServerPlayer player) {
        final String legacy = player.displayName;
        if (legacy != null) {
            //? if >= 1.18.2 {
            // thank you for being worse than wet socks, Bukkit
            return LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName) + ChatColor.getLastColors(player.displayName);
            //?} else {
            /*return PaperAdventure.LEGACY_SECTION_UXRC.serialize(player.adventure$displayName) + ChatColor.getLastColors(player.displayName);
            *///?}
        }
        //? if >= 1.18.2 {
        return LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName);
        //?} else {
        /*return PaperAdventure.LEGACY_SECTION_UXRC.serialize(player.adventure$displayName);
        *///?}
    }
}
