package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityStructure/a", "after TileEntityStructure/m", """
            private String a = ""; // PAIL: rename name
            public String f = ""; // PAIL: private -> public
            public String g = ""; // PAIL: private -> public
            public BlockPosition h = new BlockPosition(0, 1, 0); // PAIL: private -> public
            public BlockPosition i; // PAIL: private -> public
            public EnumBlockMirror j; // PAIL: private -> public
            public EnumBlockRotation k; // PAIL: private -> public
            private TileEntityStructure.UsageMode l; // PAIL: rename
            public boolean m; // PAIL: private -> public
        """);
        source.replace("after TileEntityStructure/n", "after TileEntityStructure/r", """
            public boolean o; // PAIL: private -> public
            public boolean p; // PAIL: private -> public
            public float q; // PAIL: private -> public
            public long r; // PAIL: private -> public
        """);
    }
}
