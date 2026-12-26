package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureStart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureStart/a", """
            protected final List<StructurePiece> a = java.util.Collections.synchronizedList(Lists.newArrayList()); // Paper
        """);
        source.insert("after StructureStart/a(IBlockAccess)/call a", """
                synchronized (this.a) { // Paper - synchronize
        """);
        source.replace("after StructureStart/a(IBlockAccess)/call b", "after StructureStart/a(IBlockAccess)/while_loop", """
                }} // Paper
        """);
        source.insert("before StructureStart/a(IWorldReader, Random, int)/iterator", """
                synchronized (this.a) { // Paper - synchronize
        """);
        source.replace("after StructureStart/a(IWorldReader, Random, int)/use structurepiece", "after StructureStart/a(IWorldReader, Random, int)/while_loop", """
                }} // Paper
        """);
        source.insert("before StructureStart/a(IBlockAccess, Random, int, int)/iterator", """
                synchronized (this.a) {
        """);
        source.replace("after StructureStart/a(IBlockAccess, Random, int, int)/use structurepiece", "after StructureStart/a(IBlockAccess, Random, int, int)/while_loop", """
                }} // Paper
        """);
    }
}
