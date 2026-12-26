package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeletonAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        source.replace("after EntitySkeletonAbstract/b", "head EntitySkeletonAbstract/anonymous", """
            private final PathfinderGoalMeleeAttack c = new PathfinderGoalMeleeAttack(this, 1.2D, false) { // CraftBukkit - decompile error
        """);
        source.replace("EntitySkeletonAbstract/n()/call setOnFire", """
                            // CraftBukkit start
                            EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), 8);
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (!event.isCancelled()) {
                                this.setOnFire(event.getDuration());
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntitySkeletonAbstract/die(DamageSource)", "before EntitySkeletonAbstract/die(DamageSource)/call i", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.insert("after EntitySkeletonAbstract/die(DamageSource)/if [1/2]", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
        source.insert("after EntitySkeletonAbstract/a(EntityLiving, float)/call shoot", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getItemInMainHand(), entityarrow, 0.8F);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    world.addEntity(entityarrow);
                }
                // CraftBukkit end
        """);
        source.replace("after EntitySkeletonAbstract/a(EntityLiving, float)/call nextFloat", "tail EntitySkeletonAbstract/a(EntityLiving, float)", """
                // this.world.addEntity(entityarrow); // CraftBukkit - moved up
        """);
    }
}
