package io.papermc.paper.transforms.net.minecraft.server.rcon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteStatusReply implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoteStatusReply/a(String)", """
            public void writeString(String string) throws IOException { this.a(string); } // Paper - OBFHELPER
        """);
        source.insert("after RemoteStatusReply/a(String)", """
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
        source.insert("before RemoteStatusReply/a(int)", """
            public void writeInt(int i) throws IOException { this.a(i); } // Paper - OBFHELPER
        """);
        source.insert("before RemoteStatusReply/a(short)", """
            public void writeShort(short i) throws IOException { this.a(i); } // Paper - OBFHELPER
        """);
    }
}
