package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.1 {
            "before NbtUtils/readBlockState(HolderGetter<Block>, CompoundTag)/call parse", "after NbtUtils/readBlockState(HolderGetter<Block>, CompoundTag)/optional",
            //?} else {
            /*"before NbtUtils/readBlockState(HolderGetter<Block>, CompoundTag)/call getString", "after NbtUtils/readBlockState(HolderGetter<Block>, CompoundTag)/optional",
            *///?}
            """
                    // Paper start - Validate resource location
                    ResourceLocation resourceLocation = ResourceLocation.tryParse(nbt.getString("Name"));
                    Optional<? extends Holder<Block>> optional = resourceLocation != null ? blockLookup.get(ResourceKey.create(Registries.BLOCK, resourceLocation)) : Optional.empty();
                    // Paper end - Validate resource location
        """);
    }
}
