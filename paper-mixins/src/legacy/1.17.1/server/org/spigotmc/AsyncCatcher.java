package org.spigotmc;

import net.minecraft.server.MinecraftServer;

public class AsyncCatcher
{

    public static boolean enabled = true;
    //? if < 1.20.4 {
    /*public static boolean shuttingDown = false; // Paper
    *///?}

    public static void catchOp(String reason)
    {
        //? if >= 1.20.4 {
        if (!(io.papermc.paper.util.TickThread.isTickThread())) // Paper
        //?} else if >= 1.19.4 {
        /*if ( !io.papermc.paper.util.TickThread.isTickThread() ) // Paper // Paper - rewrite chunk system
        *///?} else {
        /*if ( (AsyncCatcher.enabled || io.papermc.paper.util.TickThread.STRICT_THREAD_CHECKS) && Thread.currentThread() != MinecraftServer.getServer().serverThread ) // Paper
        *///?}
        {
            //? if >= 1.18.2 {
            MinecraftServer.LOGGER.error("Thread " + Thread.currentThread().getName() + " failed main thread check: " + reason, new Throwable()); // Paper
            //?} else {
            /*MinecraftServer.LOGGER.fatal("Thread " + Thread.currentThread().getName() + " failed main thread check: " + reason, new Throwable()); // Paper
            *///?}
            throw new IllegalStateException( "Asynchronous " + reason + "!" );
        }
    }
}
