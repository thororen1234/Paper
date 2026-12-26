package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtIo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ReportedException", """
        import io.netty.buffer.ByteBufInputStream; // Paper
        """);
        source.replace("NbtIo/read(DataInput, NbtAccounter)/use io", """
                if ( input instanceof ByteBufInputStream) // Paper
        """);
    }
}
