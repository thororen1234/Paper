package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityLlama/p(int)", "head EntityLlama/p(int)", """
            public void p(int i) { // PAIL: private-> public, rename
        """);
        source.replace("before EntityLlama/dL()", "head EntityLlama/dL()", """
            public int dL() { // PAIL: rename
        """);
        source.replace("before EntityLlama/dR()", "head EntityLlama/dR()", """
            public boolean inCaravan() { return dR(); } public boolean dR() { // Paper - OBFHELPER
        """);
    }
}
