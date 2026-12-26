package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockBeacon/c(World, BlockPosition)", "head BlockBeacon/c(World, BlockPosition)/anonymous/run()", """
                /*HttpUtilities.a.submit(new Runnable() {
                    public void run() {*/ // Paper
        """);
        source.replace("after BlockBeacon/c(World, BlockPosition)/anonymous/run()/equal_to", "head BlockBeacon/c(World, BlockPosition)/anonymous/run()/anonymous/run()", """
                                /*((WorldServer) world).postToMainThread(new Runnable() {
                                    public void run() {*/ // Paper
        """);
        source.replace("tail BlockBeacon/c(World, BlockPosition)/anonymous/run()/anonymous/run()", "after BlockBeacon/c(World, BlockPosition)/anonymous/run()/anonymous", """
                                    /*}
                                });*/ // Paper
        """);
        source.replace("tail BlockBeacon/c(World, BlockPosition)/anonymous/run()", "tail BlockBeacon/c(World, BlockPosition)", """
                    /*}
                });*/ // Paper
        """);
    }
}
