package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentVillage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PersistentVillage/b(BlockPosition)/call d", "after PersistentVillage/b(BlockPosition)/iblockdata", """
                            IBlockData iblockdata = this.world.paperConfig.villagesLoadChunks ? this.world.getType(blockposition_mutableblockposition) : this.world.getTypeIfLoaded(blockposition_mutableblockposition); // Paper
        """);
        source.replace("head PersistentVillage/a(IBlockData)", "tail PersistentVillage/a(IBlockData)", """
                return iblockdata != null && iblockdata.getBlock() instanceof BlockDoor && iblockdata.getMaterial() == Material.WOOD; // Paper
        """);
        source.replace("PersistentVillage/a(NBTTagCompound)/village", """
                    Village village = new Village(world); // Paper
        """);
    }
}
