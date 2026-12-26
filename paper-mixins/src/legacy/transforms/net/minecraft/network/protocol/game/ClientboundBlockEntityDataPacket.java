package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundBlockEntityDataPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ClientboundBlockEntityDataPacket/create(BlockEntity, BiFunction<BlockEntity, RegistryAccess, CompoundTag>)/return", "tail ClientboundBlockEntityDataPacket/create(BlockEntity, BiFunction<BlockEntity, RegistryAccess, CompoundTag>)",
        //? if >= 1.21.4 {
            """
                return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), blockEntity.sanitizeSentNbt(dataGetter.apply(blockEntity, registryAccess))); // Paper - Sanitize sent data
        """);
        //?} else {
        /*    """
                return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), blockEntity.sanitizeSentNbt(nbtGetter.apply(blockEntity, registryAccess)));  // Paper - Sanitize sent data
        """);
        *///?}
    }
}
