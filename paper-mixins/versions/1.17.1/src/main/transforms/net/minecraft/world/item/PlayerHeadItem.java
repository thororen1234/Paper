package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerHeadItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerHeadItem/verifyTagAfterLoad(CompoundTag)/textures", """
                    // Paper start - clean up old duplicated properties
                    CompoundTag properties = nbt.getCompound("SkullOwner").getCompound("Properties");
                    for (String key : properties.getAllKeys()) {
                        net.minecraft.nbt.ListTag values = properties.getList(key, 10);
                        if (values.size() > 1) {
                            net.minecraft.nbt.Tag texture = values.get(values.size() - 1);
                            values = new net.minecraft.nbt.ListTag();
                            values.add(texture);
                            properties.put(key, values);
                        }
                    }
                    // Paper end
        """);
    }
}
