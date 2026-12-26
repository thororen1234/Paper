package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetEntityDataPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ClientboundSetEntityDataPacket/pack(List<SynchedEntityData.DataValue<?>>, RegistryFriendlyByteBuf)",
        //? if >= 1.21.4 {
            """
                try (io.papermc.paper.util.DataSanitizationUtil.DataSanitizer ignored = io.papermc.paper.util.DataSanitizationUtil.start(true)) { // Paper - data sanitization
        """);
        //?} else {
        /*    """
                try (var ignored = io.papermc.paper.util.DataSanitizationUtil.start(true)) { // Paper - data sanitization
        """);
        *///?}
        source.insert("after ClientboundSetEntityDataPacket/pack(List<SynchedEntityData.DataValue<?>>, RegistryFriendlyByteBuf)/enhanced_for_loop", """
                } // Paper - data sanitization
        """);
    }
}
