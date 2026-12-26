package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorCareer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VillagerProfession", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftVillager;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.VillagerCareerChangeEvent;
        // CraftBukkit end
        """);
        source.replace("before BehaviorCareer/a(WorldServer, EntityVillager, long)/call setMemory", "before BehaviorCareer/a(WorldServer, EntityVillager, long)/int_literal", """
                entityvillager.getBehaviorController().setMemory(MemoryModuleType.JOB_SITE, globalpos); // CraftBukkit - decompile error
        """);
        source.replace("BehaviorCareer/a(WorldServer, EntityVillager, long)/call withProfession", """
                        // CraftBukkit start - Fire VillagerCareerChangeEvent where Villager gets employed
                        VillagerCareerChangeEvent event = CraftEventFactory.callVillagerCareerChangeEvent(entityvillager, CraftVillager.nmsToBukkitProfession(villagerprofession), VillagerCareerChangeEvent.ChangeReason.EMPLOYED);
                        if (event.isCancelled()) {
                            return;
                        }

                        entityvillager.setVillagerData(entityvillager.getVillagerData().withProfession(CraftVillager.bukkitToNmsProfession(event.getProfession())));
                        // CraftBukkit end
        """);
    }
}
