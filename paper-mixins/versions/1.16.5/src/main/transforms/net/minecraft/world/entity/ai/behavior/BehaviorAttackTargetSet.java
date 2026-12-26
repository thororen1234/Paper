package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorAttackTargetSet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MemoryStatus", """

        // CraftBukkit start
        import net.minecraft.server.level.EntityPlayer;
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent;
        // CraftBukkit end
        """);
        source.replace("head BehaviorAttackTargetSet/a(WorldServer, E, long)", "before BehaviorAttackTargetSet/a(WorldServer, E, long)/call a", """
                (this.c.apply(e0)).ifPresent((entityliving) -> { // CraftBukkit - decompile error
        """);
        source.replace("head BehaviorAttackTargetSet/a(E, EntityLiving)", "after BehaviorAttackTargetSet/a(E, EntityLiving)/type_cast", """
                // CraftBukkit start
                EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(e0, entityliving, (entityliving instanceof EntityPlayer) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
                if (event.isCancelled()) {
                    return;
                }
                entityliving = (event.getTarget() != null) ? ((CraftLivingEntity) event.getTarget()).getHandle() : null;
                // CraftBukkit end

                e0.getBehaviorController().setMemory(MemoryModuleType.ATTACK_TARGET, entityliving); // CraftBukkit - decompile error
        """);
    }
}
