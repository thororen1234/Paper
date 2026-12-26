package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Turtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ServerLevel", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("head Turtle/setHomePos(BlockPos)", "tail Turtle/setHomePos(BlockPos)", """
                this.entityData.set(Turtle.HOME_POS, pos.immutable()); // Paper - called with mutablepos...
        """);
        source.replace("Turtle/TurtleBreedGoal/breed()/plus", """
                        this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), random.nextInt(7) + 1, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer)); // Paper;
        """);
        source.replace("after Turtle/TurtleLayEggGoal/tick()/less_than", "before Turtle/TurtleLayEggGoal/tick()/greater_than", """
                            this.turtle.setLayingEgg(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), MCUtil.toLocation(this.turtle.level, this.getTargetPosition())).callEvent()); // Paper
        """);
        source.replace("before Turtle/TurtleLayEggGoal/tick()/call isCancelled", "before Turtle/TurtleLayEggGoal/tick()/multiply", """
                            // Paper start
                            int eggCount = this.turtle.random.nextInt(4) + 1;
                            com.destroystokyo.paper.event.entity.TurtleLayEggEvent layEggEvent = new com.destroystokyo.paper.event.entity.TurtleLayEggEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), MCUtil.toLocation(this.turtle.level, this.blockPos.above()), eggCount);
                            if (layEggEvent.callEvent() && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.turtle, this.blockPos.above(), Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount())).isCancelled()) {
        """);
        source.replace("after Turtle/TurtleLayEggGoal/tick()/multiply", "after Turtle/TurtleLayEggGoal/tick()/call setBlock", """
                            world.setBlock(this.blockPos.above(), (BlockState) Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount()), 3);
        """);
        source.replace("head Turtle/TurtleGoHomeGoal/canUse()/block", "tail Turtle/TurtleGoHomeGoal/canUse()", """
                    return this.turtle.isBaby() ? false : (this.turtle.hasEgg() ? true : (this.turtle.getRandom().nextInt(700) != 0 ? false : !this.turtle.getHomePos().closerThan((Position) this.turtle.position(), 64.0D))) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity()).callEvent(); // Paper
        """);
    }
}
