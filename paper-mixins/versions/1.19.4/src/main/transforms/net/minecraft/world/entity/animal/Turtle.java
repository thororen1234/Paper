package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Turtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Turtle/setHomePos(BlockPos)", "tail Turtle/setHomePos(BlockPos)", """
                this.entityData.set(Turtle.HOME_POS, pos.immutable()); // Paper - called with mutablepos...
        """);
        source.insert("after Turtle/TurtleBreedGoal/breed()/if [1/3]", """
                    // Paper start
                    RandomSource randomsource = this.animal.getRandom();
                    int experience = randomsource.nextInt(7) + 1;
                    io.papermc.paper.event.entity.EntityFertilizeEggEvent event = new io.papermc.paper.event.entity.EntityFertilizeEggEvent((org.bukkit.entity.LivingEntity) turtle.getBukkitEntity(), (org.bukkit.entity.LivingEntity) partner.getBukkitEntity(), entityplayer == null ? null : entityplayer.getBukkitEntity(), turtle.breedItem == null ? null : org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(turtle.breedItem).clone(), experience);
                    if (!event.callEvent()) {
                        animal.resetLove();
                        partner.resetLove(); // stop the pathfinding to avoid infinite loop
                        return;
                    }
                    experience = event.getExperience();
                    // Paper end
        """);
        source.replace("Turtle/TurtleBreedGoal/breed()/randomsource", "");
        source.replace("before Turtle/TurtleBreedGoal/breed()/call getBoolean", "after Turtle/TurtleBreedGoal/breed()/plus", """
                    if (experience > 0 && this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Paper
                        this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer)); // Paper
        """);
        source.replace("after Turtle/TurtleLayEggGoal/tick()/less_than", "before Turtle/TurtleLayEggGoal/tick()/greater_than", """
                            this.turtle.setLayingEgg(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), io.papermc.paper.util.MCUtil.toLocation(this.turtle.level, this.getTargetPosition())).callEvent()); // Paper
        """);
        source.replace("before Turtle/TurtleLayEggGoal/tick()/call isCancelled", "before Turtle/TurtleLayEggGoal/tick()/multiply", """
                            // Paper start
                            int eggCount = this.turtle.random.nextInt(4) + 1;
                            com.destroystokyo.paper.event.entity.TurtleLayEggEvent layEggEvent = new com.destroystokyo.paper.event.entity.TurtleLayEggEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity(), io.papermc.paper.util.MCUtil.toLocation(this.turtle.level, this.blockPos.above()), eggCount);
                            if (layEggEvent.callEvent() && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.turtle, this.blockPos.above(), Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount())).isCancelled()) {
        """);
        source.replace("Turtle/TurtleLayEggGoal/tick()/iblockdata", """
                            BlockState iblockdata = (BlockState) Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, layEggEvent.getEggCount()); // Paper
        """);
        source.replace("head Turtle/TurtleGoHomeGoal/canUse()/block", "tail Turtle/TurtleGoHomeGoal/canUse()", """
                    return this.turtle.isBaby() ? false : (this.turtle.hasEgg() ? true : (this.turtle.getRandom().nextInt(reducedTickDelay(700)) != 0 ? false : !this.turtle.getHomePos().closerToCenterThan(this.turtle.position(), 64.0D))) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.turtle.getBukkitEntity()).callEvent(); // Paper
        """);
    }
}
