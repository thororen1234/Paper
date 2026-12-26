package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityBat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after EntityBat/mobTick()/access c",
            //?} else {
            /*"after EntityBat/mobTick()/call b",
            *///?}
            """
                            // CraftBukkit Start - Call BatToggleSleepEvent
                            if (CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
                                this.setAsleep(false);
                                this.world.a((EntityHuman) null, 1025, blockposition, 0);
                            }
                            // CraftBukkit End
                        }
                    } else {
                        // CraftBukkit Start - Call BatToggleSleepEvent
                        if (CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
        """);
        source.replace("after EntityBat/mobTick()/if [4/7]", "tail EntityBat/mobTick()/block [6/10]", """
                        // CraftBukkit End - Call BatToggleSleepEvent
        """);
        source.replace("head EntityBat/mobTick()/block [10/10]", "tail EntityBat/mobTick()/block [10/10]", """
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
