package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundBlockEntityDataPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundBlockEntityDataPacket/create(BlockEntity, Function<BlockEntity, CompoundTag>)", "tail ClientboundBlockEntityDataPacket/create(BlockEntity, Function<BlockEntity, CompoundTag>)", """
                return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), blockEntity.sanitizeSentNbt(nbtGetter.apply(blockEntity))); // Paper - Sanitize sent data
        """);
    }
}
