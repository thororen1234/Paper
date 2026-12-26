package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RangedAttackMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RangedAttackMob", "tail RangedAttackMob", """
            void performRangedAttack(LivingEntity target, float pullProgress); @Deprecated default void rangedAttack(LivingEntity entityliving, float f) { performRangedAttack(entityliving, f); } // Paper - OBFHELPER

            // - see EntitySkeletonAbstract melee goal
            void setAggressive(boolean flag); default void setChargingAttack(boolean charging) { setAggressive(charging); }; // Paper
        """);
    }
}
