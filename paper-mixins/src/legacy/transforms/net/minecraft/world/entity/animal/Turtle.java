package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Turtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.21.1 {
        /*source.replace("head Turtle/setHomePos(BlockPos)", "tail Turtle/setHomePos(BlockPos)", """
                this.entityData.set(Turtle.HOME_POS, pos.immutable()); // Paper - called with mutablepos...
        """);
        *///?}
        source.replace("head Turtle/thunderHit(ServerLevel, LightningBolt)/block", "tail Turtle/thunderHit(ServerLevel, LightningBolt)",
        //? if >= 1.21.3 {
            """
                this.hurtServer(world, this.damageSources().lightningBolt().customEventDamager(lightning), Float.MAX_VALUE); // CraftBukkit // Paper - fix DamageSource API
        """);
        //?} else {
        /*    """
                this.hurt(this.damageSources().lightningBolt().customEventDamager(lightning), Float.MAX_VALUE); // CraftBukkit // Paper - fix DamageSource API
        """);
        *///?}
        source.insert("after Turtle/TurtleBreedGoal/breed()/if [1/3]", """
                    // Paper start - Add EntityFertilizeEggEvent event
                    io.papermc.paper.event.entity.EntityFertilizeEggEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityFertilizeEggEvent(this.animal, this.partner);
                    if (event.isCancelled()) return;
                    // Paper end - Add EntityFertilizeEggEvent event
        """);
        source.replace("Turtle/TurtleBreedGoal/breed()/plus", """
                        if (event.getExperience() > 0) this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), event.getExperience(), org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer)); // Paper - Add EntityFertilizeEggEvent event
        """);
        source.replace("after Turtle/TurtleLayEggGoal/tick()/less_than", "before Turtle/TurtleLayEggGoal/tick()/greater_than", """
                            this.turtle.setLayingEgg(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), io.papermc.paper.util.MCUtil.toLocation(this.turtle.level(), this.blockPos)).callEvent()); // Paper - Turtle API
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Turtle/TurtleLayEggGoal/tick()/use org",
            //?} else {
            /*"before Turtle/TurtleLayEggGoal/tick()/call callEntityChangeBlockEvent", "before Turtle/TurtleLayEggGoal/tick()/multiply",
            *///?}
            """
                            // Paper start - Turtle API
                            int eggCount = this.turtle.random.nextInt(4) + 1;
                            com.destroystokyo.paper.event.entity.TurtleLayEggEvent layEggEvent = new com.destroystokyo.paper.event.entity.TurtleLayEggEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), io.papermc.paper.util.MCUtil.toLocation(this.turtle.level(), this.blockPos.above()), eggCount);
                            if (layEggEvent.callEvent() && org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.turtle, this.blockPos.above(), Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount()))) {
        """);
        source.replace("Turtle/TurtleLayEggGoal/tick()/iblockdata", """
                            BlockState iblockdata = (BlockState) Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount()); // Paper
        """);
        source.replace("head Turtle/TurtleGoHomeGoal/canUse()/block", "tail Turtle/TurtleGoHomeGoal/canUse()", """
                    return this.turtle.isBaby() ? false : (this.turtle.hasEgg() ? true : (this.turtle.getRandom().nextInt(reducedTickDelay(700)) != 0 ? false : !this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 64.0D))) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity()).callEvent(); // Paper - Turtle API
        """);
    }
}
