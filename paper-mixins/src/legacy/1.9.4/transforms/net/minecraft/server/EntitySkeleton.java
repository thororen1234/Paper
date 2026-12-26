package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        source.replace("after EntitySkeleton/c", "head EntitySkeleton/anonymous",
        //? if >= 1.10.2 {
            """
            private final PathfinderGoalMeleeAttack bx = new PathfinderGoalMeleeAttack(this, 1.2D, false) { // CraftBukkit decompile error flag -> false
        """);
        //?} else {
        /*    """
            private final PathfinderGoalMeleeAttack bw = new PathfinderGoalMeleeAttack(this, 1.2D, false) { // CraftBukkit decompile error flag -> false
        """);
        *///?}
        source.replace("EntitySkeleton/n()/call setOnFire", """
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
        source.insert("after EntitySkeleton/die(DamageSource)/if [1/3]", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
        source.replace(
            //? if >= 1.10.2 {
            "EntitySkeleton/a(EntityLiving, float)/call setOnFire",
            //?} else {
            /*"after EntitySkeleton/a(EntityLiving, float)/equal_to", "after EntitySkeleton/a(EntityLiving, float)/call setOnFire",
            *///?}
            """
                    // CraftBukkit start - call EntityCombustEvent
                    EntityCombustEvent event = new EntityCombustEvent(entitytippedarrow.getBukkitEntity(), 100);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        entitytippedarrow.setOnFire(event.getDuration());
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntitySkeleton/a(EntityLiving, float)/call nextFloat", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getItemInMainHand(), entitytippedarrow, 0.8F);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entitytippedarrow.getBukkitEntity()) {
                    world.addEntity(entitytippedarrow);
                }
                // CraftBukkit end

        """);
        source.replace("after EntitySkeleton/a(EntityLiving, float)/call nextFloat", "tail EntitySkeleton/a(EntityLiving, float)", """
                // this.world.addEntity(entitytippedarrow); // CraftBukkit - moved up
        """);
    }
}
