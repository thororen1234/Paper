package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentVillage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PersistentVillage/f(BlockPosition)", "after PersistentVillage/f(BlockPosition)/iblockdata", """
                // Paper start
                IBlockData iblockdata = this.world.getTypeIfLoaded(blockposition);
                if (iblockdata == null) {
                    return false;
                }
                // Paper end
        """);
        source.replace("after PersistentVillage/a(NBTTagCompound)/call get", "after PersistentVillage/a(NBTTagCompound)/village", """
                    Village village = new Village(world); // Paper
        """);
    }
}
