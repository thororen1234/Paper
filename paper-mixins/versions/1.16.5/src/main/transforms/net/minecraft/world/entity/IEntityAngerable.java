package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntityAngerable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IEntityAngerable/pacify()/call setAngerTarget", "before IEntityAngerable/pacify()/int_literal", """
                this.setGoalTarget((EntityLiving) null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET, true); // CraftBukkit
        """);
        source.insert("before IEntityAngerable/getGoalTarget()", """
            boolean setGoalTarget(EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fireEvent); // CraftBukkit

        """);
    }
}
