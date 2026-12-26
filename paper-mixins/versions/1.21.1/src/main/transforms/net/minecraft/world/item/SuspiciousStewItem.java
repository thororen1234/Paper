package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuspiciousStewItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SuspiciousStewItem/finishUsingItem(ItemStack, Level, LivingEntity)/call addEffect", """
                    user.addEffect(suspicioussteweffects_a.createEffectInstance(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // Paper - Add missing effect cause
        """);
        source.insert("before SuspiciousStewItem/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/call effects", """
                final List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> packets = new java.util.ArrayList<>(); // Paper - bundlize packets
        """);
        source.replace("SuspiciousStewItem/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/call send", """
                    packets.add(new net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket(entityplayer.getId(), suspicioussteweffects_a.effect())); // Paper - bundlize packets
        """);
        source.replace("after SuspiciousStewItem/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)/enhanced_for_loop", "tail SuspiciousStewItem/cancelUsingItem(net.minecraft.server.level.ServerPlayer, ItemStack)", """
                // Paper start - bundlize packets
                entityplayer.server.getPlayerList().sendActiveEffects(entityplayer, packets::add);
                entityplayer.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(packets));
                // Paper end - bundlize packets
        """);
    }
}
