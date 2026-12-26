package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuspiciousStewEffects implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SuspiciousStewEffects/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)", "after SuspiciousStewEffects/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/itemstack", """
            public void cancelUsingItem(net.minecraft.server.level.ServerPlayer entityplayer, ItemStack itemstack, java.util.List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> collectedPackets) { // Paper - properly resend entities - collect packets for bundle
        """);
        source.replace("SuspiciousStewEffects/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/call send", """
                    collectedPackets.add(new net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket(entityplayer.getId(), suspicioussteweffects_a.effect())); // Paper - bundlize packets
        """);
    }
}
