package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        source.replace("EntitySkeleton/m()/call setOnFire", """
                            // CraftBukkit start
                            EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), 8);
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (!event.isCancelled()) {
                                this.setOnFire(event.getDuration());
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntitySkeleton/die(DamageSource)", "before EntitySkeleton/die(DamageSource)/call i", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.replace("after EntitySkeleton/die(DamageSource)/call cq", "after EntitySkeleton/die(DamageSource)/call a", """
                    // CraftBukkit start
                    // this.a(new ItemStack(Items.SKULL, 1, this.getSkeletonType() == 1 ? 1 : 0), 0.0F);
                    headDrop = new ItemStack(Items.SKULL, 1, this.getSkeletonType() == 1 ? 1 : 0);
                    // CraftBukkit end

        """);
        source.insert("after EntitySkeleton/die(DamageSource)/if [1/3]", """

                super.die(damagesource); // CraftBukkit - moved from above
        """);
        source.insert("before EntitySkeleton/getLoot()", """
            /* CraftBukkit start
        """);
        source.insert("after EntitySkeleton/getLoot()", """
            // CraftBukkit end */
        """);
        source.insert("head EntitySkeleton/dropDeathLoot(boolean, int)", """
                super.dropDeathLoot(flag, i); // CraftBukkit
        """);
        source.replace("after EntitySkeleton/a(EntityLiving, float)/equal_to", "after EntitySkeleton/a(EntityLiving, float)/call setOnFire", """
                    // CraftBukkit start - call EntityCombustEvent
                    EntityCombustEvent event = new EntityCombustEvent(entityarrow.getBukkitEntity(), 100);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        entityarrow.setOnFire(event.getDuration());
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntitySkeleton/a(EntityLiving, float)/divide", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.bA(), entityarrow, 0.8F);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    world.addEntity(entityarrow);
                }
                // CraftBukkit end

        """);
        source.replace("after EntitySkeleton/a(EntityLiving, float)/divide", "tail EntitySkeleton/a(EntityLiving, float)", """
                // this.world.addEntity(entityarrow); // CraftBukkit - moved up
        """);
    }
}
