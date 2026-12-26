package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityExperienceOrb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityExperienceOrb/targetTime", """
            // Paper start
            private boolean fromBottle = false;

            public EntityExperienceOrb(World world, double d0, double d1, double d2, int i, boolean fromBottle) {
                this(world, d0, d1, d2, i);
                this.fromBottle = fromBottle;
            }
            // Paper end
        """);
        source.insert("after EntityExperienceOrb/<init>(World, double, double, double, int)", """

            // Paper start
            public boolean isFromBottle() {
                return fromBottle;
            }
            // Paper end
        """);
        source.insert("after EntityExperienceOrb/A_()/call A_", """
                EntityHuman prevTarget = this.targetPlayer;// CraftBukkit - store old target
        """);
        source.insert("before EntityExperienceOrb/A_()/d1", """
                    // CraftBukkit start
                    boolean cancelled = false;
                    if (this.targetPlayer != prevTarget) {
                        EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this, targetPlayer, EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
                        EntityLiving target = event.getTarget() == null ? null : ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                        targetPlayer = target instanceof EntityHuman ? (EntityHuman) target : null;
                        cancelled = event.isCancelled();
                    }

                    if (!cancelled && targetPlayer != null) {
        """);
        source.insert("after EntityExperienceOrb/A_()/if [8/11]", """
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityExperienceOrb/d(EntityHuman)/greater_than", "after EntityExperienceOrb/d(EntityHuman)/call giveExp", """
                            entityhuman.giveExp(CraftEventFactory.callPlayerExpChangeEvent(entityhuman, this).getAmount()); // CraftBukkit - this.value -> event.getAmount() // Paper - supply experience orb object
        """);
        source.insert("head EntityExperienceOrb/getOrbValue(int)", """
                // CraftBukkit start
                if (i > 162670129) return i - 100000;
                if (i > 81335063) return 81335063;
                if (i > 40667527) return 40667527;
                if (i > 20333759) return 20333759;
                if (i > 10166857) return 10166857;
                if (i > 5083423) return 5083423;
                if (i > 2541701) return 2541701;
                if (i > 1270849) return 1270849;
                if (i > 635413) return 635413;
                if (i > 317701) return 317701;
                if (i > 158849) return 158849;
                if (i > 79423) return 79423;
                if (i > 39709) return 39709;
                if (i > 19853) return 19853;
                if (i > 9923) return 9923;
                if (i > 4957) return 4957;
                // CraftBukkit end
        """);
    }
}
