package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IRangedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail IRangedEntity/a(EntityLiving, float)", "head IRangedEntity/a(EntityLiving, float)", """
            void a(EntityLiving entityliving, float f); default void rangedAttack(EntityLiving entityliving, float f) { a(entityliving, f); } // Paper - OBFHELPER
        """);
        source.replace("tail IRangedEntity/s(boolean)", "tail IRangedEntity", """
            void s(boolean flag); default void setChargingAttack(boolean flag) { s(flag); } // Paper - OBFHELPER
        """);
    }
}
