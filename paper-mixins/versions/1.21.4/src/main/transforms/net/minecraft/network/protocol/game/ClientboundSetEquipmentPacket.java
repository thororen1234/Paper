package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetEquipmentPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ClientboundSetEquipmentPacket/<init>(int, List<Pair<EquipmentSlot, ItemStack>>)", """
            // Paper start - data sanitization
                this(entity, slots, false);
            }
            private boolean sanitize;
            public ClientboundSetEquipmentPacket(int entity, List<Pair<EquipmentSlot, ItemStack>> slots, boolean sanitize) {
                this.sanitize = sanitize;
            // Paper end - data sanitization
        """);
        source.insert("before ClientboundSetEquipmentPacket/write(RegistryFriendlyByteBuf)/i", """
                try (io.papermc.paper.util.DataSanitizationUtil.DataSanitizer ignored = io.papermc.paper.util.DataSanitizationUtil.start(this.sanitize)) { // Paper - data sanitization
        """);
        source.insert("tail ClientboundSetEquipmentPacket/write(RegistryFriendlyByteBuf)", """
                } // Paper - data sanitization
        """);
    }
}
