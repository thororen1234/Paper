package io.papermc.paper.transforms.net.minecraft.world.entity.monster.illager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Evoker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Evoker/EvokerSummonSpellGoal/performSpellCasting()/call addFreshEntityWithPassengers", """
                            serverLevel.addFreshEntityWithPassengers(vex, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPELL); // CraftBukkit - Add SpawnReason
        """);
    }
}
