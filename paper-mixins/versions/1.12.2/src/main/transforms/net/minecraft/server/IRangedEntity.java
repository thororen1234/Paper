package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IRangedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail IRangedEntity/a(EntityLiving, float)", "head IRangedEntity/a(EntityLiving, float)", """
            void a(EntityLiving entityliving, float f); default void rangedAttack(EntityLiving entityliving, float f) { a(entityliving, f); } // Paper OBF HELPER
        """);
        source.replace("tail IRangedEntity/p(boolean)", "tail IRangedEntity", """

            void p(boolean flag); default void setChargingAttack(boolean flag) { p(flag); } // Paper OBF HELPER
        """);
    }
}
