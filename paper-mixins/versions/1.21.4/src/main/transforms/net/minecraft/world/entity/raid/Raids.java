package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Raids/createOrExtendRaid(ServerPlayer, BlockPos)/conditional_and", """
                        /* CraftBukkit - moved down
        """);
        source.replace("after Raids/createOrExtendRaid(ServerPlayer, BlockPos)/if [4/5]", "after Raids/createOrExtendRaid(ServerPlayer, BlockPos)/less_than", """
                        */

                        if (!raid.isStarted() || (raid.isInProgress() && raid.getRaidOmenLevel() < raid.getMaxRaidOmenLevel())) { // CraftBukkit - fixed a bug with raid: players could add up Bad Omen level even when the raid had finished
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callRaidTriggerEvent(raid, player)) {
                                player.removeEffect(net.minecraft.world.effect.MobEffects.RAID_OMEN);
                                return null;
                            }

                            if (!raid.isStarted() && !this.raidMap.containsKey(raid.getId())) {
                                this.raidMap.put(raid.getId(), raid);
                            }
                            // CraftBukkit end
        """);
    }
}
