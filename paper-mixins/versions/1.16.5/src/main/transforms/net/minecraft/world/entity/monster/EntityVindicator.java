package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVindicator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityVindicator/block", """
            public static final Predicate<EnumDifficulty> getDoorBreakingPredicate() { return b; } // Paper - OBFHELPER
        """);
        source.replace("EntityVindicator/bo", """
            private boolean bo; public boolean isJohnny() { return bo; } public void setJohnny(boolean johnny) { bo = johnny; } // Paper - OBFHELPER
        """);
        source.replace("EntityVindicator/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // Paper - decompile fix
        """);
        source.replace("head EntityVindicator/a/<init>(EntityInsentient)", "before EntityVindicator/a/<init>(EntityInsentient)/call a", """
                    super(entityinsentient, 6, com.google.common.base.Predicates.in(entityinsentient.world.paperConfig.vindicatorBreakDoors)); // Paper
        """);
    }
}
