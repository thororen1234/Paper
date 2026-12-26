package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BehaviorUtil/a(EntityLiving, EntityLiving)", "tail BehaviorUtil/a(EntityLiving, EntityLiving)", """
                entityliving.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorPositionEntity(entityliving1, true))); // CraftBukkit - decompile error
        """);
        source.replace("before BehaviorUtil/a(EntityLiving, Entity, float, int)/parenthesized", "tail BehaviorUtil/a(EntityLiving, Entity, float, int)", """
                entityliving.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorPositionEntity(entity, true))); // CraftBukkit - decompile error
                entityliving.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, memorytarget); // CraftBukkit - decompile error
        """);
        source.replace("before BehaviorUtil/a(EntityLiving, BlockPosition, float, int)/parenthesized", "tail BehaviorUtil/a(EntityLiving, BlockPosition, float, int)", """
                entityliving.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorTarget(blockposition))); // CraftBukkit - decompile error
                entityliving.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, memorytarget); // CraftBukkit - decompile error
        """);
        source.insert("head BehaviorUtil/a(EntityLiving, ItemStack, Vec3D)", """
                if (itemstack.isEmpty()) return; // CraftBukkit - SPIGOT-4940: no empty loot
        """);
        source.insert("before BehaviorUtil/a(EntityLiving, ItemStack, Vec3D)/call addEntity", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(entityliving.getBukkitEntity(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
                entityitem.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after BehaviorUtil/a(WorldServer, SectionPosition, int)/j", "after BehaviorUtil/a(WorldServer, SectionPosition, int)/call a", """
                Stream<SectionPosition> stream = SectionPosition.a(sectionposition, i).filter((sectionposition1) -> { // CraftBukkit - decompile error
        """);
    }
}
