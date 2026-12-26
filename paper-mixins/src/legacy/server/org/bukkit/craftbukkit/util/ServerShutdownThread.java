package org.bukkit.craftbukkit.util;

//? if < 1.14.4 {
/*import net.minecraft.server.ExceptionWorldConflict;
*///?}
import net.minecraft.server.MinecraftServer;

public class ServerShutdownThread extends Thread {
    private final MinecraftServer server;

    public ServerShutdownThread(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public void run() {
        try {
            org.spigotmc.AsyncCatcher.enabled = false; // Spigot
            org.spigotmc.AsyncCatcher.shuttingDown = true; // Paper
        //? if >= 1.14.4 {
            server.close();
        //?} else {
        /*    server.stop();
        } catch (ExceptionWorldConflict ex) {
            ex.printStackTrace();
        *///?}
        } finally {
            try {
                net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
            } catch (Exception e) {
            }
        }
    }
}
