package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorProfession implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftVillager;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.VillagerCareerChangeEvent;
        // CraftBukkit end
        """);
        source.replace("head BehaviorProfession/a(WorldServer, EntityVillager, long)", "before BehaviorProfession/a(WorldServer, EntityVillager, long)/call a", """
                // CraftBukkit start
                VillagerCareerChangeEvent event = CraftEventFactory.callVillagerCareerChangeEvent(entityvillager, CraftVillager.nmsToBukkitProfession(VillagerProfession.NONE), VillagerCareerChangeEvent.ChangeReason.EMPLOYED);
                if (event.isCancelled()) {
                    return;
                }

                entityvillager.setVillagerData(entityvillager.getVillagerData().withProfession(CraftVillager.bukkitToNmsProfession(event.getProfession())));
                // CraftBukkit end
        """);
    }
}
