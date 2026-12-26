package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemChorusFruit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        *///?}
        source.insert("before ItemChorusFruit/a(ItemStack, World, EntityLiving)/call isPassenger", """
                        // CraftBukkit start
                        if (entityliving instanceof EntityPlayer) {
                            Player player = ((EntityPlayer) entityliving).getBukkitEntity();
                            PlayerTeleportEvent teleEvent = new PlayerTeleportEvent(player, player.getLocation(), new Location(player.getWorld(), d3, d4, d5), PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT);
                            world.getServer().getPluginManager().callEvent(teleEvent);
                            if (teleEvent.isCancelled()) {
                                break;
                            }
                            d3 = teleEvent.getTo().getX();
                            d4 = teleEvent.getTo().getY();
                            d5 = teleEvent.getTo().getZ();
                        }
                        // CraftBukkit end

        """);
    }
}
