package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetEquipmentPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundSetEquipmentPacket/<init>(int, List<Pair<EquipmentSlot, ItemStack>>)/use entity", """
            // Paper start - data sanitization
                this(entity, slots, false);
            }
            private boolean sanitize;
            public ClientboundSetEquipmentPacket(int entity, List<Pair<EquipmentSlot, ItemStack>> slots, boolean sanitize) {
                this.sanitize = sanitize;
            // Paper end - data sanitization
        """);
        source.insert("before ClientboundSetEquipmentPacket/write(RegistryFriendlyByteBuf)/i", """
                try (final io.papermc.paper.util.sanitizer.ItemObfuscationSession ignored = io.papermc.paper.util.sanitizer.ItemObfuscationSession.start(this.sanitize ? io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.obfuscation.items.binding.level : io.papermc.paper.util.sanitizer.ItemObfuscationSession.ObfuscationLevel.NONE)) { // Paper - data sanitization
        """);
        source.insert("after ClientboundSetEquipmentPacket/write(RegistryFriendlyByteBuf)/for_loop", "        } // Paper - data sanitization\n");
    }
}
