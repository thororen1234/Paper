package io.papermc.paper.transforms.net.minecraft.world.entity.animal.turtle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Turtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Turtle/thunderHit(ServerLevel, LightningBolt)/call hurtServer", """
                this.hurtServer(level, this.damageSources().lightningBolt().eventEntityDamager(lightningBolt), Float.MAX_VALUE); // CraftBukkit // Paper - fix DamageSource API
        """);
        source.insert("after Turtle/TurtleBreedGoal/breed()/if [1/3]", """
                    // Paper start - Add EntityFertilizeEggEvent event
                    io.papermc.paper.event.entity.EntityFertilizeEggEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityFertilizeEggEvent(this.animal, this.partner);
                    if (event.isCancelled()) return;
                    // Paper end - Add EntityFertilizeEggEvent event
        """);
        source.replace("Turtle/TurtleBreedGoal/breed()/call getX", """
                        if (event.getExperience() > 0) this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.position(), Vec3.ZERO, event.getExperience(), org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, loveCause, this.turtle)); // Paper - Add EntityFertilizeEggEvent event
        """);
        source.replace("after Turtle/TurtleGoHomeGoal/canUse()/call nextInt", "after Turtle/TurtleGoHomeGoal/canUse()/return", """
                        ) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity()).callEvent(); // Paper - Turtle API
        """);
        source.replace("Turtle/TurtleLayEggGoal/tick()/call setLayingEgg [1/2]", """
                            this.turtle.setLayingEgg(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.blockPos, this.turtle.level())).callEvent()); // Paper - Turtle API
        """);
        source.insert("before Turtle/TurtleLayEggGoal/tick()/call level", """
                            // Paper start - Turtle API
                            int eggCount = this.turtle.random.nextInt(4) + 1;
                            com.destroystokyo.paper.event.entity.TurtleLayEggEvent layEggEvent = new com.destroystokyo.paper.event.entity.TurtleLayEggEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.blockPos.above(), this.turtle.level()), eggCount);
                            if (layEggEvent.callEvent() && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.turtle, this.blockPos.above(), Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount()))) {
                            // Paper end - Turtle API
        """);
        source.replace("Turtle/TurtleLayEggGoal/tick()/call nextInt", """
                            BlockState eggState = Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount()); // Paper
        """);
        source.insert("before Turtle/TurtleLayEggGoal/tick()/call setHasEgg", "                    } // CraftBukkit\n");
    }
}
