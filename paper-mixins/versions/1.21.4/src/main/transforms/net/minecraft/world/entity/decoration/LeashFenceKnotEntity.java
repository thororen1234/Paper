package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeashFenceKnotEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LeashFenceKnotEntity/interact(Player, InteractionHand)/call setLeashedTo", """
                            // CraftBukkit start
                            if (leashable instanceof Entity leashed) {
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLeashEntityEvent(leashed, this, player, hand).isCancelled()) {
                                    ((net.minecraft.server.level.ServerPlayer) player).connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket(leashed, leashable.getLeashHolder()));
                                    flag = true; // Also set true when the event is cancelled otherwise it tries to unleash the entities
                                    continue;
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("before LeashFenceKnotEntity/interact(Player, InteractionHand)/call discard", "after LeashFenceKnotEntity/interact(Player, InteractionHand)/access instabuild", """
                        // CraftBukkit start - Move below
                        // this.discard();
                        boolean die = true;
                        // CraftBukkit end
                        if (true || player.getAbilities().instabuild) { // CraftBukkit - Process for non-creative as well
        """);
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand)/call removeLeash", """
                                    // CraftBukkit start
                                    boolean dropLeash = !player.hasInfiniteMaterials();
                                    if (leashable1 instanceof Entity leashed) {
                                        // Paper start - Expand EntityUnleashEvent
                                        org.bukkit.event.player.PlayerUnleashEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerUnleashEntityEvent(leashed, player, hand, dropLeash);
                                        dropLeash = event.isDropLeash();
                                        if (event.isCancelled()) {
                                            // Paper end - Expand EntityUnleashEvent
                                            die = false;
                                            continue;
                                        }
                                    }
                                    if (!dropLeash) { // Paper - Expand EntityUnleashEvent
                                        leashable1.removeLeash();
                                    } else {
                                        leashable1.dropLeash();
                                    }
                                    // CraftBukkit end
        """);
        source.insert("tail LeashFenceKnotEntity/interact(Player, InteractionHand)/block [8/11]", """
                            // CraftBukkit start
                            if (die) {
                                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
                            }
                            // CraftBukkit end
        """);
    }
}
