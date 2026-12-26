package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandListenerWrapper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandListenerWrapper", "head CommandListenerWrapper", """
        import com.mojang.brigadier.tree.CommandNode; // CraftBukkit

        public class CommandListenerWrapper implements ICompletionProvider, com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource { // Paper
        """);
        source.insert("after CommandListenerWrapper/n", """
            public ThreadLocal<CommandNode> currentCommand = new ThreadLocal<>(); // CraftBukkit // Paper
        """);
        source.insert("before CommandListenerWrapper/hasPermission(int)", """
            // Paper start
            @Override
            public org.bukkit.entity.Entity getBukkitEntity() {
                return getEntity() != null ? getEntity().getBukkitEntity() : null;
            }

            @Override
            public org.bukkit.World getBukkitWorld() {
                return getWorld() != null ? getWorld().getWorld() : null;
            }

            @Override
            public org.bukkit.Location getBukkitLocation() {
                Vec3D pos = getPosition();
                org.bukkit.World world = getBukkitWorld();
                return world != null && pos != null ? new org.bukkit.Location(world, pos.x, pos.y, pos.z) : null;
            }
            // Paper end

        """);
        source.insert("after CommandListenerWrapper/hasPermission(int)/i", """
                // CraftBukkit start
                // Paper start - fix concurrency issue
                CommandNode currentCommand = this.currentCommand.get();
                if (currentCommand != null) {
                    return hasPermission(i, org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(currentCommand));
                    // Paper end
                }
                // CraftBukkit end

        """);
        source.insert("after CommandListenerWrapper/hasPermission(int)", """

            // CraftBukkit start
            public boolean hasPermission(int i, String bukkitPermission) {
                // World is null when loading functions
                return ((getWorld() == null || !getWorld().getServer().ignoreVanillaPermissions) && this.f >= i) || getBukkitSender().hasPermission(bukkitPermission);
            }
            // CraftBukkit end
        """);
        source.replace("CommandListenerWrapper/sendAdminMessage(IChatBaseComponent)/call isOp", """
                        if (entityplayer != this.base && entityplayer.getBukkitEntity().hasPermission("minecraft.admin.command_feedback")) { // CraftBukkit
        """);
        source.replace("CommandListenerWrapper/sendAdminMessage(IChatBaseComponent)/access LOG_ADMIN_COMMANDS", """
                if (this.base != this.i && this.i.getGameRules().getBoolean(GameRules.LOG_ADMIN_COMMANDS) && !org.spigotmc.SpigotConfig.silentCommandBlocks) { // Spigot
        """);
        source.insert("tail CommandListenerWrapper", """

            // CraftBukkit start
            public org.bukkit.command.CommandSender getBukkitSender() {
                return base.getBukkitSender(this);
            }
            // CraftBukkit end
        """);
    }
}
