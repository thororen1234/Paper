package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ContainerProperty/a(int[], int)", "head ContainerProperty/a(int[], int)", """
            public static ContainerProperty shared(final int[] aint, final int i) { return a(aint, i); } public static ContainerProperty a(final int[] aint, final int i) { // Paper - OBFHELPER
        """);
        source.replace("before ContainerProperty/c()", "head ContainerProperty/c()", """
            public boolean checkAndClearUpdateFlag() { return c(); } public boolean c() { // Paper - OBFHELPER
        """);
    }
}
