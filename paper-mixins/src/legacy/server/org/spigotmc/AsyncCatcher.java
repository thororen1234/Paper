package org.spigotmc;

import net.minecraft.server.MinecraftServer;

public class AsyncCatcher
{

    public static boolean enabled = true;
    //? if >= 1.12.2 {
    public static boolean shuttingDown = false; // Paper
    //?}

    public static void catchOp(String reason)
    {
        //? if >= 1.14.4 {
        if ( enabled && Thread.currentThread() != MinecraftServer.getServer().serverThread )
        //?} else {
        /*if ( enabled && Thread.currentThread() != MinecraftServer.getServer().primaryThread )
        *///?}
        {
            throw new IllegalStateException( "Asynchronous " + reason + "!" );
        }
    }
}
