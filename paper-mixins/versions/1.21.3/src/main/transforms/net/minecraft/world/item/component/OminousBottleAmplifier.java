package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OminousBottleAmplifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head OminousBottleAmplifier/onConsume(Level, LivingEntity, ItemStack, Consumable)/block", "tail OminousBottleAmplifier/onConsume(Level, LivingEntity, ItemStack, Consumable)", """
                user.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, this.value, false, false, true)); // Paper - properly resend entities - diff on change for below
        """);
        source.insert("after OminousBottleAmplifier/onConsume(Level, LivingEntity, ItemStack, Consumable)", """
            // Paper start - properly resend entities - collect packets for bundle
            @Override
            public void cancelUsingItem(net.minecraft.server.level.ServerPlayer entityplayer, ItemStack itemstack, java.util.List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> collectedPackets) {
                collectedPackets.add(new net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket(entityplayer.getId(), MobEffects.BAD_OMEN));
            }
            // Paper end - properly resend entities - collect packets for bundle
        """);
    }
}
