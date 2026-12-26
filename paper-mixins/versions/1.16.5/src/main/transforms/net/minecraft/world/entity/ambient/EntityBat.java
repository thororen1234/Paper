package io.papermc.paper.transforms.net.minecraft.world.entity.ambient;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityBat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("head EntityBat/isCollidable()", "head EntityBat/isCollidable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("after EntityBat/mobTick()/access c", """
                            // CraftBukkit Start - Call BatToggleSleepEvent
                            if (CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
                                this.setAsleep(false);
                                if (!flag) {
                                    this.world.a((EntityHuman) null, 1025, blockposition, 0);
                                }
                            }
                            // CraftBukkit End
                        }
                    } else {
                        // CraftBukkit Start - Call BatToggleSleepEvent
                        if (CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
        """);
        source.replace("after EntityBat/mobTick()/if [4/9]", "after EntityBat/mobTick()/if [6/9]", """
                        // CraftBukkit End - Call BatToggleSleepEvent
        """);
        source.replace("head EntityBat/mobTick()/block [12/12]", "tail EntityBat/mobTick()/block [12/12]", """
                        // CraftBukkit Start - Call BatToggleSleepEvent
                        if (CraftEventFactory.handleBatToggleSleepEvent(this, false)) {
                            this.setAsleep(true);
                        }
                        // CraftBukkit End
        """);
        source.replace("after EntityBat/damageEntity(DamageSource, float)/call isAsleep", "after EntityBat/damageEntity(DamageSource, float)/call setAsleep", """
                        // CraftBukkit Start - Call BatToggleSleepEvent
                        if (CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
                            this.setAsleep(false);
                        }
                        // CraftBukkit End - Call BatToggleSleepEvent
        """);
    }
}
