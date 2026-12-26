package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetEntityDataPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundSetEntityDataPacket/pack(List<SynchedEntityData.DataValue<?>>, RegistryFriendlyByteBuf)/item", """
                try (io.papermc.paper.util.sanitizer.ItemObfuscationSession ignored = io.papermc.paper.util.sanitizer.ItemObfuscationSession.start(io.papermc.paper.configuration.GlobalConfiguration.get().anticheat.obfuscation.items.binding.level)) { // Paper - data sanitization
        """);
        source.insert("after ClientboundSetEntityDataPacket/pack(List<SynchedEntityData.DataValue<?>>, RegistryFriendlyByteBuf)/enhanced_for_loop", """
                } // Paper - data sanitization
        """);
    }
}
