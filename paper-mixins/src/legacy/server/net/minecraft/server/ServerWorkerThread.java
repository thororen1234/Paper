package net.minecraft.server;

//? if < 1.17.1 {
/*import net.minecraft.SystemUtils;
*///?}
import java.util.concurrent.atomic.AtomicInteger;
//? if >= 1.17.1 {
import net.minecraft.Util;
//?}

public class ServerWorkerThread extends Thread {
    private static final AtomicInteger threadId = new AtomicInteger(1);
    public ServerWorkerThread(Runnable target, String poolName, int prioritityModifier) {
        super(target, "Worker-" + poolName + "-" + threadId.getAndIncrement());
        setPriority(Thread.NORM_PRIORITY+prioritityModifier); // Deprioritize over main
        this.setDaemon(true);
        //? if >= 1.17.1 {
        this.setUncaughtExceptionHandler(Util::onThreadException);
        //?} else {
        /*this.setUncaughtExceptionHandler(SystemUtils::onThreadError);
        *///?}
    }
}
