package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataInspectorBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataInspectorBlockEntity/a(DataConverter, NBTTagCompound, int)/equal_to", "after DataInspectorBlockEntity/a(DataConverter, NBTTagCompound, int)/call warn", """
                            // CraftBukkit - Remove unnecessary warning (occurs when deserializing a Shulker Box item)
                            // DataInspectorBlockEntity.a.warn("Unable to resolve BlockEntity for ItemInstance: {}", new Object[] { s});
        """);
    }
}
