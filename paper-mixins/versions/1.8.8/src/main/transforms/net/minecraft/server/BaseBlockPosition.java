package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseBlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BaseBlockPosition/a", "after BaseBlockPosition/d", """
            // PaperSpigot start - Make mutable and protected for MutableBlockPos
            protected int a;
            protected int c;
            protected int d;
            // PaperSpigot end
        """);
        source.replace("before BaseBlockPosition/getX()", "head BaseBlockPosition/getX()", """
            // PaperSpigot start - Only allow one implementation of these methods (make final)
            public final int getX() {
        """);
        source.replace("before BaseBlockPosition/getY()", "head BaseBlockPosition/getY()", """
            public final int getY() {
        """);
        source.replace("before BaseBlockPosition/getZ()", "head BaseBlockPosition/getZ()", """
            public final int getZ() {
        """);
        source.insert("after BaseBlockPosition/getZ()", """
            // PaperSpigot end
        """);
        source.replace("before BaseBlockPosition/compareTo(Object)", "head BaseBlockPosition/compareTo(Object)", """
            // Paperspigot - Signature change, Object -> BaseBlockPosition
            public int compareTo(BaseBlockPosition object) {
        """);
    }
}
