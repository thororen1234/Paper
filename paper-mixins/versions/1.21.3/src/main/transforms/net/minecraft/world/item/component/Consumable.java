package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Consumable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Consumable/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)", """
                final java.util.List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> packets = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(); // Paper - properly resend entities - collect packets for bundle
        """);
        source.replace("Consumable/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/call cancelUsingItem", """
                    consumablelistener.cancelUsingItem(entityplayer, itemstack, packets); // Paper - properly resend entities - collect packets for bundle
        """);
        source.replace("before Consumable/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/call getPlayerList", "tail Consumable/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)", """
                entityplayer.server.getPlayerList().sendActiveEffects(entityplayer, packets::add); // Paper - properly resend entities - collect packets for bundle
                entityplayer.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(packets));
        """);
    }
}
