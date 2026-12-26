package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentRaid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PersistentRaid/a", """
            public final Map<Integer, Raid> a = Maps.newHashMap(); // PAIL rename raids, private -> public
        """);
        source.insert("after PersistentRaid/a(EntityPlayer)/call j", """
                            /* CraftBukkit - moved down
        """);
        source.insert("after PersistentRaid/a(EntityPlayer)/if [5/8]", """
                            */
        """);
        source.replace("PersistentRaid/a(EntityPlayer)/call m", """
                            // CraftBukkit start - fixed a bug with raid: players could add up Bad Omen level even when the raid had finished
                        } else if (raid.isInProgress() && raid.m() < raid.l()) {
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

                            if (!this.a.containsKey(raid.u())) {
                                this.a.put(raid.u(), raid);
                            }
                            // CraftBukkit end
        """);
    }
}
