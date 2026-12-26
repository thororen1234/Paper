package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NbtUtils/readBlockState(HolderGetter<Block>, CompoundTag)/call parse", "after NbtUtils/readBlockState(HolderGetter<Block>, CompoundTag)/optional", """
                    // Paper start - Validate resource location
                    ResourceLocation resourceLocation = ResourceLocation.tryParse(tag.getString("Name"));
                    Optional<? extends Holder<Block>> optional = resourceLocation != null ? blockGetter.get(ResourceKey.create(Registries.BLOCK, resourceLocation)) : Optional.empty();
                    // Paper end - Validate resource location
        """);
    }
}
