package io.papermc.paper.transforms.net.minecraft.server.rcon.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RconThread implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.4 {
        source.replace("RconThread/create(ServerInterface)/serverIp", """
                String serverIp = properties.rconIp; // Paper - Configurable rcon ip
        """);
        //?} else {
        /*source.replace("RconThread/create(ServerInterface)/string", """
                String string = dedicatedServerProperties.rconIp; // Paper - Configurable rcon ip
        """);
        *///?}
        source.insert("after RconThread/stop()", """
            // Paper start - don't wait for remote connections
            public void stopNonBlocking() {
                this.running = false;
                for (RconClient client : this.clients) {
                    client.running = false;
                }
            }
            // Paper end - don't wait for remote connections
        """);
    }
}
