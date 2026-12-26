package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefinedStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DefinedStructure/a(World, BlockPosition, BlockPosition)", "before DefinedStructure/a(World, BlockPosition, BlockPosition)/return", """
                List<Entity> list = world.a(Entity.class, new AxisAlignedBB(blockposition, blockposition1), (java.util.function.Predicate<? super Entity>) (entity) -> { // Paper - decompile fix
        """);
        source.insert("before DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/call load", """
                                                tileentity.isLoadingStructure = true; // Paper
        """);
        source.insert("tail DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/block [12/31]", """
                                                tileentity.isLoadingStructure = false; // Paper
        """);
        source.replace("DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/l1", """
                        //int l1; // Paper - decompile fix
        """);
        source.replace("before DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/for_loop", "before DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/fluid2", """
                                for (int l1 = 0; l1 < aenumdirection.length && !fluid1.d(); ++l1) { // Paper - decompile fix
        """);
        source.replace("before DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/assignment [13/18]", "before DefinedStructure/a(GeneratorAccess, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/iterator2", """
                            int l1 = l; // Paper - decompile fix
        """);
        source.replace("before DefinedStructure/a/a(int)/return", "tail DefinedStructure/a/a(int)", """
                    return iblockdata == null ? a : iblockdata; // Paper - decompile fix
        """);
    }
}
