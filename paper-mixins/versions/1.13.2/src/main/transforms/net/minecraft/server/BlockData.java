package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        """);
        source.insert("tail BlockData", """

            // Paper start - impl cached craft block data, lazy load to fix issue with loading at the wrong time
            private CraftBlockData cachedCraftBlockData;

            @Override
            public CraftBlockData createCraftBlockData() {
                if(cachedCraftBlockData == null) cachedCraftBlockData = CraftBlockData.createData(this);
                return (CraftBlockData) cachedCraftBlockData.clone();
            }
            // Paper end
        """);
    }
}
