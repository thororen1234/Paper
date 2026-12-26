package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuspiciousStewEffects implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SuspiciousStewEffects/addToTooltip(Item.TooltipContext, Consumer<Component>, TooltipFlag, DataComponentGetter)", """
            // CraftBukkit start
            @Override
            public void cancelUsingItem(net.minecraft.server.level.ServerPlayer player, ItemStack stack, List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> collectedPackets) { // Paper - properly resend entities - collect packets for bundle
                for (SuspiciousStewEffects.Entry entry : this.effects) {
                    collectedPackets.add(new net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket(player.getId(), entry.effect())); // Paper - bundlize packets
                }
            }
            // CraftBukkit end

        """);
    }
}
