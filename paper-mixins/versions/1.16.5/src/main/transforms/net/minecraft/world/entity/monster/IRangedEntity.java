package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IRangedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail IRangedEntity/a(EntityLiving, float)", "tail IRangedEntity", """
            void a(EntityLiving entityliving, float f); default void rangedAttack(EntityLiving entityliving, float f) { a(entityliving, f); } // Paper - OBFHELPER

            // - see EntitySkeletonAbstract melee goal
            void setAggressive(boolean flag); default void setChargingAttack(boolean charging) { setAggressive(charging); }; // Paper
        """);
    }
}
