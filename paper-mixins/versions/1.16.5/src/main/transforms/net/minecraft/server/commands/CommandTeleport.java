package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandTeleport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Vec3D", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end
        """);
        source.insert("after CommandTeleport/a(CommandListenerWrapper, Entity, WorldServer, double, double, double, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>, float, float, CommandTeleport.a)/blockposition", """
                // Paper start - Don't allow teleport command to invalid locations
                if (d0 <= -30000000 || d2 <= -30000000 || d0 > 30000000 || d2 > 30000000 || d1 > 30000000 || d1 <= -30000000) { // Copy/pasta from BaseBlockPosition#isValidLocation
                    org.bukkit.Bukkit.getLogger().warning("Refused to teleport " + entity.getName() + " to " + d0 + ", " + d1 + ", " + d2);
                    return;
                }
                // Paper end
        """);
        source.replace("CommandTeleport/a(CommandListenerWrapper, Entity, WorldServer, double, double, double, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>, float, float, CommandTeleport.a)/use set", """
                            ((EntityPlayer) entity).playerConnection.a(d0, d1, d2, f, f1, set, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND); // CraftBukkit
        """);
        source.replace("head CommandTeleport/a(CommandListenerWrapper, Entity, WorldServer, double, double, double, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>, float, float, CommandTeleport.a)/block [7/14]", "tail CommandTeleport/a(CommandListenerWrapper, Entity, WorldServer, double, double, double, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>, float, float, CommandTeleport.a)/block [7/14]", """
                            ((EntityPlayer) entity).a(worldserver, d0, d1, d2, f, f1, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND); // CraftBukkit
        """);
        source.insert("after CommandTeleport/a(CommandListenerWrapper, Entity, WorldServer, double, double, double, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags>, float, float, CommandTeleport.a)/unary_minus", """
                        // CraftBukkit start - Teleport event
                        Location to = new Location(worldserver.getWorld(), d0, d1, d2, f2, f3);
                        EntityTeleportEvent event = new EntityTeleportEvent(entity.getBukkitEntity(), entity.getBukkitEntity().getLocation(), to);
                        worldserver.getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }

                        d0 = to.getX();
                        d1 = to.getY();
                        d2 = to.getZ();
                        f2 = to.getYaw();
                        f3 = to.getPitch();
                        worldserver = ((CraftWorld) to.getWorld()).getHandle();
                        // CraftBukkit end
        """);
    }
}
