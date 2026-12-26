package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandListenerWrapper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Collection", """
        import com.mojang.brigadier.tree.CommandNode;
        """);
        source.insert("after CommandListenerWrapper/n", """
            public CommandNode currentCommand; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after CommandListenerWrapper/hasPermission(int)/i",
            //?} else {
            /*"head CommandListenerWrapper/hasPermission(int)",
            *///?}
            """
                // CraftBukkit start
                if (currentCommand != null) {
                    return hasPermission(i, org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(currentCommand));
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
        //? if >= 1.14.4 {
        source.replace("CommandListenerWrapper/sendAdminMessage(IChatBaseComponent)/access LOG_ADMIN_COMMANDS", """
                if (this.base != this.i && this.i.getGameRules().getBoolean(GameRules.LOG_ADMIN_COMMANDS) && !org.spigotmc.SpigotConfig.silentCommandBlocks) { // Spigot
        """);
        //?} else {
        /*source.replace("before CommandListenerWrapper/sendAdminMessage(IChatBaseComponent)/if [3/3]", "head CommandListenerWrapper/sendAdminMessage(IChatBaseComponent)/block [5/5]", """
                if (this.base != this.i && this.i.getGameRules().getBoolean("logAdminCommands") && !org.spigotmc.SpigotConfig.silentCommandBlocks) { // Spigot
        """);
        *///?}
        source.insert("tail CommandListenerWrapper", """

            // CraftBukkit start
            public org.bukkit.command.CommandSender getBukkitSender() {
                return base.getBukkitSender(this);
            }
            // CraftBukkit end
        """);
    }
}
