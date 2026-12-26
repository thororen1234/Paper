package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConsumableListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail ConsumableListener/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)", "tail ConsumableListener", """
            default void cancelUsingItem(net.minecraft.server.level.ServerPlayer entityplayer, ItemStack itemstack, java.util.List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> collectedPackets) {} // CraftBukkit // Paper - properly resend entities - collect packets for bundle
        """);
    }
}
