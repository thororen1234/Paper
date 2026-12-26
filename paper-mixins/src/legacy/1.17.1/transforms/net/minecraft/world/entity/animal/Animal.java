package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Animal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.19.4 {
        source.replace("Animal/getLoveCause()/entityhuman", """
                    Player entityhuman = this.level.getGlobalPlayerByUUID(this.loveCause); // Paper - check all players
        """);
        //?}
        source.replace("after Animal/spawnChildFromBreeding(ServerLevel, Animal)/greater_than", "after Animal/spawnChildFromBreeding(ServerLevel, Animal)/new ExperienceOrb", """
                            world.addFreshEntity(new ExperienceOrb(world, this.getX(), this.getY(), this.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityageable)); // Paper
        """);
    }
}
