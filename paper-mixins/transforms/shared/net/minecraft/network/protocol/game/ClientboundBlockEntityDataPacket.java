package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundBlockEntityDataPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("ClientboundBlockEntityDataPacket/create(BlockEntity, BiFunction<BlockEntity, RegistryAccess, CompoundTag>)/call apply", """
                    return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), blockEntity.sanitizeSentNbt(updateTagSaver.apply(blockEntity, registryAccess))); // Paper - Sanitize sent data
            """);
        } else {
            source.replace("ClientboundBlockEntityDataPacket/create(BlockEntity, BiFunction<BlockEntity, HolderGetter.Provider, CompoundTag>)/call apply", """
                    return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), blockEntity.sanitizeSentNbt(updateTagSaver.apply(blockEntity, registryAccess))); // Paper - Sanitize sent data
            """);
        }
    }
}
