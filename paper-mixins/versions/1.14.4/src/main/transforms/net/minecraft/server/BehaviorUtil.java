package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BehaviorUtil/c(EntityLiving, EntityLiving)", "tail BehaviorUtil/c(EntityLiving, EntityLiving)", """
                entityliving.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorPositionEntity(entityliving1))); // CraftBukkit - decompile error
        """);
        source.replace("before BehaviorUtil/a(EntityLiving, EntityLiving, int)/access LOOK_TARGET", "tail BehaviorUtil/a(EntityLiving, EntityLiving, int)", """
                entityliving.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, behaviorpositionentity); // CraftBukkit - decompile error
                entityliving.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, memorytarget); // CraftBukkit - decompile error
        """);
        source.insert("head BehaviorUtil/a(EntityLiving, ItemStack, EntityLiving)", """
                if (itemstack.isEmpty()) return; // CraftBukkit - SPIGOT-4940: no empty loot
        """);
        source.replace("after BehaviorUtil/a(WorldServer, SectionPosition, int)/j", "after BehaviorUtil/a(WorldServer, SectionPosition, int)/call a", """
                Stream<SectionPosition> stream = SectionPosition.a(sectionposition, i).filter((sectionposition1) -> { // CraftBukkit - decompile error
        """);
    }
}
