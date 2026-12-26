package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ZombieVillager/startConverting(UUID, int)", """
            // Paper start - missing entity behaviour api - converting without entity event
                this.startConverting(uuid, delay, true);
            }

            public void startConverting(@Nullable UUID uuid, int delay, boolean broadcastEntityEvent) {
            // Paper end - missing entity behaviour api - converting without entity event
        """);
        source.replace("before ZombieVillager/startConverting(UUID, int)/type_cast", "tail ZombieVillager/startConverting(UUID, int)",
        //? if >= 1.20.4 {
            """
                if (broadcastEntityEvent) this.level().broadcastEntityEvent(this, (byte) 16); // Paper - missing entity behaviour api - converting without entity event
        """);
        //?} else {
        /*    """
                if (broadcastEntityEvent) this.level.broadcastEntityEvent(this, (byte) 16); // Paper - missing entity behaviour api - converting without entity event
        """);
        *///?}
        source.replace("ZombieVillager/finishConversion(ServerLevel)/entityhuman",
        //? if >= 1.20.4 {
            """
                    Player entityhuman = world.getGlobalPlayerByUUID(this.conversionStarter); // Paper - check global player list where appropriate
        """);
        //?} else {
        /*    """
                    Player entityhuman = world.getGlobalPlayerByUUID(this.conversionStarter); // Paper - check all players
        """);
        *///?}
    }
}
