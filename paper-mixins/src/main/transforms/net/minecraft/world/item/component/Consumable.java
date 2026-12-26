package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Consumable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Consumable/onConsume(Level, LivingEntity, ItemStack)/call apply", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause;
                    if (stack.is(net.minecraft.world.item.Items.MILK_BUCKET)) {
                        cause = org.bukkit.event.entity.EntityPotionEffectEvent.Cause.MILK;
                    } else if (stack.is(net.minecraft.world.item.Items.POTION)) {
                        cause = org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_DRINK;
                    } else {
                        cause = org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD;
                    }

                    this.onConsumeEffects.forEach(consumeEffect -> consumeEffect.apply(level, stack, user, cause));
                    // CraftBukkit end
        """);
        source.insert("before Consumable/canConsume(LivingEntity, ItemStack)", """
            // CraftBukkit start
            public void cancelUsingItem(ServerPlayer player, ItemStack stack) {
                final java.util.List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> packets = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(); // Paper - properly resend entities - collect packets for bundle
                stack.getAllOfType(ConsumableListener.class).forEach(listener -> {
                    listener.cancelUsingItem(player, stack, packets); // Paper - properly resend entities - collect packets for bundle
                });
                player.level().getServer().getPlayerList().sendActiveEffects(player, packets::add); // Paper - properly resend entities - collect packets for bundle
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(packets));
            }
            // CraftBukkit end

        """);
    }
}
