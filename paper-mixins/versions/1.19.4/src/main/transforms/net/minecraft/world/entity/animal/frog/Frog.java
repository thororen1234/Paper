package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Frog implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Frog/getBrain()/block", "tail Frog/getBrain()", """
                return (Brain<Frog>) super.getBrain(); // Paper - decompile fix
        """);
        source.insert("before Frog/spawnChildFromBreeding(ServerLevel, Animal)/not_equal_to", """
                // Paper start
                int experience = this.getRandom().nextInt(7) + 1;
                io.papermc.paper.event.entity.EntityFertilizeEggEvent event = new io.papermc.paper.event.entity.EntityFertilizeEggEvent((org.bukkit.entity.LivingEntity) this.getBukkitEntity(), (org.bukkit.entity.LivingEntity) other.getBukkitEntity(), serverPlayer == null ? null : serverPlayer.getBukkitEntity(), this.breedItem == null ? null : org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this.breedItem).clone(), experience);
                if (!event.callEvent()) {
                    resetLove();
                    other.resetLove(); // stop the pathfinding to avoid infinite loop
                    return;
                }
                experience = event.getExperience();
                // Paper end

        """);
        source.replace("before Frog/spawnChildFromBreeding(ServerLevel, Animal)/call getBoolean", "after Frog/spawnChildFromBreeding(ServerLevel, Animal)/plus", """
                if (experience > 0 && world.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Paper
                    world.addFreshEntity(new ExperienceOrb(world, this.getX(), this.getY(), this.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, serverPlayer)); // Paper
        """);
    }
}
