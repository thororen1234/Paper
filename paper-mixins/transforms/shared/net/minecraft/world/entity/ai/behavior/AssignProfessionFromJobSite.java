package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AssignProfessionFromJobSite implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AssignProfessionFromJobSite/create()/call withProfession", """
                                        // CraftBukkit start - Fire VillagerCareerChangeEvent where Villager gets employed
                                        org.bukkit.event.entity.VillagerCareerChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callVillagerCareerChangeEvent(body, org.bukkit.craftbukkit.entity.CraftVillager.CraftProfession.minecraftHolderToBukkit(profession), org.bukkit.event.entity.VillagerCareerChangeEvent.ChangeReason.EMPLOYED);
                                        if (event.isCancelled()) {
                                            return;
                                        }

                                        body.setVillagerData(body.getVillagerData().withProfession(org.bukkit.craftbukkit.entity.CraftVillager.CraftProfession.bukkitToMinecraftHolder(event.getProfession())));
                                        // CraftBukkit end
        """);
    }
}
