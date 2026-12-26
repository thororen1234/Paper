package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PacketPlayOutEntity/a(double)", "tail PacketPlayOutEntity/a(double)", """
                return MathHelper.d(d0 * 4096.0D); // Paper - check EntityItem#setPositionRaw on update
        """);
        source.replace("head PacketPlayOutEntity/a(long, long, long)", "tail PacketPlayOutEntity/a(long, long, long)", """
                return (new Vec3D((double) i, (double) j, (double) k)).a(2.44140625E-4D); // Paper - check EntityItem#setPositionRaw on update
        """);
    }
}
