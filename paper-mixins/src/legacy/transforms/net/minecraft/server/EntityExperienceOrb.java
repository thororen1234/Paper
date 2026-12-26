package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.EntityExperienceOrbEdits;

public final class EntityExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after EntityExperienceOrb/m()/call m",
            //?} else {
            /*"after EntityExperienceOrb/t_()/call t_",
            *///?}
            """
                EntityHuman prevTarget = this.targetPlayer;// CraftBukkit - store old target
        """);
        source.insert(
            //? if >= 1.9.4 {
            "before EntityExperienceOrb/m()/d1",
            //?} else {
            /*"before EntityExperienceOrb/t_()/d1",
            *///?}
            """
                    // CraftBukkit start
                    boolean cancelled = false;
                    if (this.targetPlayer != prevTarget) {
                        EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this, targetPlayer, EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
                        EntityLiving target = event.getTarget() == null ? null : ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                        targetPlayer = target instanceof EntityHuman ? (EntityHuman) target : null;
                        cancelled = event.isCancelled();
                    }

                    if (!cancelled && targetPlayer != null) {
        """);
        source.insert(
            //? if >= 1.10.2 {
            "after EntityExperienceOrb/m()/if [8/11]",
            //?} else if >= 1.9.4 {
            /*"after EntityExperienceOrb/m()/if [7/10]",
            *///?} else {
            /*"after EntityExperienceOrb/t_()/if [7/10]",
            *///?}
            """
                    }
                    // CraftBukkit end
        """);
        //? if >= 1.9.4 {
        source.replace("after EntityExperienceOrb/d(EntityHuman)/greater_than", "after EntityExperienceOrb/d(EntityHuman)/call giveExp", """
                            entityhuman.giveExp(CraftEventFactory.callPlayerExpChangeEvent(entityhuman, this.value).getAmount()); // CraftBukkit - this.value -> event.getAmount()
        """);
        //?} else {
        /*source.replace("after EntityExperienceOrb/d(EntityHuman)/call receive", "before EntityExperienceOrb/d(EntityHuman)/call die", """
                        entityhuman.giveExp(CraftEventFactory.callPlayerExpChangeEvent(entityhuman, this.value).getAmount()); // CraftBukkit - this.value -> event.getAmount()
        """);
        *///?}
        EntityExperienceOrbEdits.splitLargeOrbs(source);
    }
}
