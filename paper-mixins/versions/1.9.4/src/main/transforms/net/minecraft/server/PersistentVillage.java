package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentVillage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PersistentVillage/a(NBTTagCompound)/call get", "after PersistentVillage/a(NBTTagCompound)/village", """
                    Village village = new Village(world); // Paper
        """);
    }
}
