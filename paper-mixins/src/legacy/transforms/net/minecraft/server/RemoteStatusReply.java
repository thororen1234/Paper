package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteStatusReply implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RemoteStatusReply/a(String)",
        //? if >= 1.14.4 {
            """
            public void writeString(String string) throws IOException { this.a(string); } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            public void writeString(String string) throws IOException { a(string); } // Paper - OBFHELPER
        """);
        *///?}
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
        source.insert("before RemoteStatusReply/a(int)",
        //? if >= 1.14.4 {
            """
            public void writeInt(int i) throws IOException { this.a(i); } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            public void writeInt(int i) throws IOException { a(i); } // Paper - OBFHELPER
        """);
        *///?}
        source.insert("before RemoteStatusReply/a(short)",
        //? if >= 1.14.4 {
            """
            public void writeShort(short i) throws IOException { this.a(i); } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            public void writeShort(short i) throws IOException { a(i); } // Paper - OBFHELPER
        """);
        *///?}
    }
}
