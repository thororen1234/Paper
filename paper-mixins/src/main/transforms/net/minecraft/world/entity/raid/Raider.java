package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Raider/pickUpItem(ServerLevel, ItemEntity)/slot", """
                    // Paper start - EntityPickupItemEvent fixes
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, 0).isCancelled()) {
                        return;
                    }
                    // Paper end - EntityPickupItemEvent fixes
        """);
        source.replace("Raider/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Raider/HoldGroundAttackGoal/start()/call setTarget", """
                        entity.setTarget(this.mob.getTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER); // CraftBukkit
        """);
        source.replace("Raider/HoldGroundAttackGoal/stop()/call setTarget", """
                            entity.setTarget(target, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER); // CraftBukkit
        """);
        source.insert("before Raider/ObtainRaidLeaderBannerGoal/cannotPickUpBanner()/call hasActiveRaid", """
                    if (!getServerLevel(this.mob).getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)) return true; // Paper - respect game and entity rules for picking up items
        """);
    }
}
