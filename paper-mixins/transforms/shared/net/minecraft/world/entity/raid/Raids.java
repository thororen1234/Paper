package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Raids/<init>(List<Raids.RaidWithId>, int, int)/call put", """
                    raid.raid.idOrNegativeOne = raid.id; // Paper - expose id of raids while method is kept around as deprecated for removal
        """);
        source.replace("Raids/createOrExtendRaid(ServerPlayer, BlockPos)/if [5/6]", """
                // CraftBukkit - moved down
                // if (!raid.isStarted() && !this.raidMap.containsValue(raid)) {
                //     this.raidMap.put(this.getUniqueId(), raid);
                // }

                if (!raid.isStarted() || (raid.isInProgress() && raid.getRaidOmenLevel() < raid.getMaxRaidOmenLevel())) { // CraftBukkit - fixed a bug with raid: players could add up Bad Omen level even when the raid had finished
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callRaidTriggerEvent(level, raid, player)) {
                        player.removeEffect(net.minecraft.world.effect.MobEffects.RAID_OMEN);
                        return null;
                    }
        """);
        source.replace("Raids/createOrExtendRaid(ServerPlayer, BlockPos)/call getRaidOmenLevel", """
                    if (!raid.isStarted() && !this.raidMap.containsValue(raid)) {
                        this.raidMap.put(this.getUniqueId(), raid);
                        raid.idOrNegativeOne = this.nextId; // Paper - expose id of raids while method is kept around as deprecated for removal
                    }
                    // CraftBukkit end
        """);
    }
}
