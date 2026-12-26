package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Sets", """
        import org.bukkit.event.entity.EntityTargetEvent;

        """);
        source.replace("head EntityEnderman/setGoalTarget(EntityLiving)", "after EntityEnderman/setGoalTarget(EntityLiving)/call setGoalTarget", """
                // CraftBukkit start - fire event
                setGoalTarget(entityliving, EntityTargetEvent.TargetReason.UNKNOWN, true);
            }

            @Override
            public boolean setGoalTarget(EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fireEvent) {
                if (!super.setGoalTarget(entityliving, reason, fireEvent)) {
                    return false;
                }
                entityliving = getGoalTarget();
                // CraftBukkit end
        """);
        source.insert("after EntityEnderman/setGoalTarget(EntityLiving)/if [1/2]", """
                return true;
        """);
        source.replace("after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/call contains", "after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/call setAir", """
                        // CraftBukkit start - Pickup event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, this.enderman.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), org.bukkit.Material.AIR).isCancelled()) {
                            this.enderman.setCarried(iblockdata);
                            world.setAir(blockposition);
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call a",
        //? if >= 1.10.2 {
            """
                        // CraftBukkit start - Place event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition, this.a.getCarried().getBlock(), this.a.getCarried().getBlock().toLegacyData(this.a.getCarried())).isCancelled()) {
        """);
        //?} else {
        /*    """
                        // CraftBukkit start - Place event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this.a.getCarried().getBlock(), this.a.getCarried().getBlock().toLegacyData(this.a.getCarried())).isCancelled()) {
        """);
        *///?}
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/type_cast", """
                        }
                        // CraftBukkit end
        """);
    }
}
