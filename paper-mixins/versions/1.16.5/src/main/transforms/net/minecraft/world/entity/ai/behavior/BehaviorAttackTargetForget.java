package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorAttackTargetForget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MemoryStatus", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent;
        // CraftBukkit end
        """);
        source.replace("after BehaviorAttackTargetForget/a(WorldServer, E, long)/type_cast", "before BehaviorAttackTargetForget/a(WorldServer, E, long)/call c", """
                    this.d(e0, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET); // Paper
        """);
        source.replace("after BehaviorAttackTargetForget/a(WorldServer, E, long)/call c", "before BehaviorAttackTargetForget/a(WorldServer, E, long)/access a", """
                    this.d(e0, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_DIED); // Paper
        """);
        source.replace("after BehaviorAttackTargetForget/a(WorldServer, E, long)/access a", "before BehaviorAttackTargetForget/a(WorldServer, E, long)/logical_complement", """
                    this.d(e0, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_OTHER_LEVEL); // Paper
        """);
        source.replace("after BehaviorAttackTargetForget/a(WorldServer, E, long)/logical_complement", "before BehaviorAttackTargetForget/a(WorldServer, E, long)/if [5/5]", """
                    this.d(e0, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_INVALID); // Paper
        """);
        source.replace("head BehaviorAttackTargetForget/a(WorldServer, E, long)/block [6/6]", "tail BehaviorAttackTargetForget/a(WorldServer, E, long)/block [6/6]", """
                    this.d(e0, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_INVALID); // Paper
        """);
        source.replace("before BehaviorAttackTargetForget/d(E)", "head BehaviorAttackTargetForget/d(E)", """
            private void d(E e0, EntityTargetEvent.TargetReason reason) {
                // CraftBukkit start
                // Paper start - fix this event
                //EntityLiving old = e0.getBehaviorController().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
                EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(e0, null, reason);
                if (event.isCancelled()) {
                    return;
                }
                // comment out, bad logic - bad
                /*if (event.getTarget() != null) {
                    e0.getBehaviorController().setMemory(MemoryModuleType.ATTACK_TARGET, ((CraftLivingEntity) event.getTarget()).getHandle());
                    return;
                }*/
                // Paper end
                // CraftBukkit end
        """);
    }
}
