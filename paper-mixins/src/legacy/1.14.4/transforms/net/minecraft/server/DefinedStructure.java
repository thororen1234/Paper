package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefinedStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DefinedStructure/a(World, BlockPosition, BlockPosition)", "before DefinedStructure/a(World, BlockPosition, BlockPosition)/return", """
                List<Entity> list = world.a(Entity.class, new AxisAlignedBB(blockposition, blockposition1), (java.util.function.Predicate) (entity) -> { // CraftBukkit - decompile error
        """);
        source.insert("before DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureInfo, int)/call load", """
                                            tileentity.isLoadingStructure = true; // Paper
        """);
        source.insert("tail DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureInfo, int)/block [10/28]", """
                                            tileentity.isLoadingStructure = false; // Paper
        """);
        source.replace("head DefinedStructure/a(GeneratorAccess, NBTTagCompound)", "before DefinedStructure/a(GeneratorAccess, NBTTagCompound)/call a", """
                // CraftBukkit start
                // try {
        """);
        source.replace("after DefinedStructure/a(GeneratorAccess, NBTTagCompound)/call a", "tail DefinedStructure/a(GeneratorAccess, NBTTagCompound)", """
                // } catch (Exception exception) {
                    // return Optional.empty();
                // }
                // CraftBukkit end
        """);
        source.replace("before DefinedStructure/a/a(int)/return", "tail DefinedStructure/a/a(int)", """
                    return iblockdata == null ? a : iblockdata; // CraftBukkit - decompile error
        """);
    }
}
