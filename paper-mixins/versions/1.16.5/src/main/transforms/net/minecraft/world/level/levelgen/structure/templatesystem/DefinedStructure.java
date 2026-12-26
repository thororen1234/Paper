package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefinedStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DefinedStructure/a(List<DefinedStructure.BlockInfo>, List<DefinedStructure.BlockInfo>, List<DefinedStructure.BlockInfo>)", "before DefinedStructure/a(List<DefinedStructure.BlockInfo>, List<DefinedStructure.BlockInfo>, List<DefinedStructure.BlockInfo>)/call getY", """
                Comparator<DefinedStructure.BlockInfo> comparator = Comparator.<DefinedStructure.BlockInfo>comparingInt((definedstructure_blockinfo) -> { // CraftBukkit - decompile error
        """);
        source.replace("head DefinedStructure/a(World, BlockPosition, BlockPosition)", "before DefinedStructure/a(World, BlockPosition, BlockPosition)/return", """
                List<Entity> list = world.a(Entity.class, new AxisAlignedBB(blockposition, blockposition1), (java.util.function.Predicate) (entity) -> { // CraftBukkit - decompile error
        """);
        source.insert("before DefinedStructure/a(WorldAccess, BlockPosition, BlockPosition, DefinedStructureInfo, Random, int)/call load", """
                                            tileentity.isLoadingStructure = true; // Paper
        """);
        source.insert("tail DefinedStructure/a(WorldAccess, BlockPosition, BlockPosition, DefinedStructureInfo, Random, int)/block [10/29]", """
                                            tileentity.isLoadingStructure = false; // Paper
        """);
        source.replace("head DefinedStructure/a(WorldAccess, NBTTagCompound)", "before DefinedStructure/a(WorldAccess, NBTTagCompound)/call a", """
                // CraftBukkit start
                // try {
        """);
        source.replace("after DefinedStructure/a(WorldAccess, NBTTagCompound)/call a", "tail DefinedStructure/a(WorldAccess, NBTTagCompound)", """
                // } catch (Exception exception) {
                    // return Optional.empty();
                // }
                // CraftBukkit end
        """);
        source.replace("head DefinedStructure/a/<init>(List<DefinedStructure.BlockInfo>)", "after DefinedStructure/a/<init>(List<DefinedStructure.BlockInfo>)/call newHashMap", """
                    this.b = Maps.newConcurrentMap(); // Paper - Use CHM
        """);
        source.replace("before DefinedStructure/b/a(int)/return", "tail DefinedStructure/b/a(int)", """
                    return iblockdata == null ? a : iblockdata; // CraftBukkit - decompile error
        """);
    }
}
