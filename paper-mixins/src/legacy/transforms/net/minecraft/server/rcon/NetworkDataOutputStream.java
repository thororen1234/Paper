package io.papermc.paper.transforms.net.minecraft.server.rcon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetworkDataOutputStream implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after NetworkDataOutputStream/writeString(String)", """

            // Paper start - unchecked exception variant to use in Stream API
            public void writeStringUnchecked(String string) {
                try {
                    writeString(string);
                } catch (IOException e) {
                    com.destroystokyo.paper.util.SneakyThrow.sneaky(e);
                }
            }
            // Paper end
        """);
    }
}
