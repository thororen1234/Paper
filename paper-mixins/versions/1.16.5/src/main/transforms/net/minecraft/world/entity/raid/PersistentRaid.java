package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentRaid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PersistentRaid/a(EntityPlayer)/call isStarted", """
                            /* CraftBukkit - moved down
        """);
        source.insert("after PersistentRaid/a(EntityPlayer)/if [5/8]", """
                            */
        """);
        source.replace("PersistentRaid/a(EntityPlayer)/less_than", """
                            // CraftBukkit start - fixed a bug with raid: players could add up Bad Omen level even when the raid had finished
                        } else if (raid.isInProgress() && raid.getBadOmenLevel() < raid.getMaxBadOmenLevel()) {
        """);
        source.insert("tail PersistentRaid/a(EntityPlayer)/block [12/15]", """
                            // CraftBukkit end
        """);
        source.insert("before PersistentRaid/a(EntityPlayer)/use EntityHuman", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callRaidTriggerEvent(raid, entityplayer)) {
                                entityplayer.removeEffect(MobEffects.BAD_OMEN);
                                return null;
                            }

                            if (!this.raids.containsKey(raid.getId())) {
                                this.raids.put(raid.getId(), raid);
                            }
                            // CraftBukkit end
        """);
    }
}
