package io.papermc.paper.transforms.net.minecraft.world.entity.animal.wolf;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Wolf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Wolf/hurtServer(ServerLevel, DamageSource, float)/call setOrderedToSit", """
                if (!super.hurtServer(level, source, damage)) return false; // CraftBukkit
        """);
        source.replace("Wolf/hurtServer(ServerLevel, DamageSource, float)/call hurtServer", """
                return true; // CraftBukkit

        """);
        source.replace("Wolf/actuallyHurt(ServerLevel, DamageSource, float)/level", """
            public boolean actuallyHurt(final ServerLevel level, final DamageSource source, final float damage, final org.bukkit.event.entity.EntityDamageEvent event) { // CraftBukkit - void -> boolean
        """);
        source.replace("Wolf/actuallyHurt(ServerLevel, DamageSource, float)/call actuallyHurt", """
                    return super.actuallyHurt(level, source, damage, event); // CraftBukkit
        """);
        source.insert("before Wolf/actuallyHurt(ServerLevel, DamageSource, float)/armorBefore", """
                    if (event.isCancelled()) return false; // CraftBukkit - SPIGOT-7815: if the damage was cancelled, no need to run the wolf armor behaviour
        """);
        source.insert("tail Wolf/actuallyHurt(ServerLevel, DamageSource, float)", """
                return true; // CraftBukkit // Paper - return false ONLY if event was cancelled
        """);
        source.replace("Wolf/applyTamingSideEffects()/call setHealth", "            this.setHealth(this.getMaxHealth()); // CraftBukkit - 40.0 -> getMaxHealth()\n");
        if (source.version().equals("26.3")) {
            source.replace("Wolf/mobInteract(Player, InteractionHand)/call setTarget", """
                                this.setTarget(null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET); // CraftBukkit - reason
            """);
            source.insert("before Wolf/mobInteract(Player, InteractionHand)/call setCollarColor", """
                            // Paper start - Add EntityDyeEvent and CollarColorable interface
                            final DyeColor originalColor = color;
                            final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) color.getId()), (org.bukkit.entity.Player) player.getBukkitEntity());
                            if (!event.callEvent()) {
                                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                                    this.resendPossiblyDesyncedDataValues(java.util.List.of(DATA_COLLAR_COLOR), serverPlayer);
                                }
                                if (!player.hasInfiniteMaterials()) {
                                    player.containerMenu.forceHeldSlot(hand);
                                }
                                return InteractionResult.FAIL;
                            }
                            color = DyeColor.byId(event.getColor().getWoolData());
                            if (originalColor != color) {
                                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                                    this.resendPossiblyDesyncedDataValues(java.util.List.of(DATA_COLLAR_COLOR), serverPlayer);
                                }
                            }
                            // Paper end - Add EntityDyeEvent and CollarColorable interface
            """);
        } else {
            source.insert("before Wolf/mobInteract(Player, InteractionHand)/access DYE_USE", """
                                // Paper start - Add EntityDyeEvent and CollarColorable interface
                                final DyeColor originalColor = color;
                                final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) color.getId()), (org.bukkit.entity.Player) player.getBukkitEntity());
                                if (!event.callEvent()) {
                                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                                        this.resendPossiblyDesyncedDataValues(java.util.List.of(DATA_COLLAR_COLOR), serverPlayer);
                                    }
                                    if (!player.hasInfiniteMaterials()) {
                                        player.containerMenu.forceHeldSlot(hand);
                                    }
                                    return InteractionResult.FAIL;
                                }
                                color = DyeColor.byId(event.getColor().getWoolData());
                                if (originalColor != color) {
                                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                                        this.resendPossiblyDesyncedDataValues(java.util.List.of(DATA_COLLAR_COLOR), serverPlayer);
                                    }
                                }
                                // Paper end - Add EntityDyeEvent and CollarColorable interface
            """);
            source.replace("Wolf/mobInteract(Player, InteractionHand)/call setTarget", """
                            this.setTarget(null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET); // CraftBukkit - reason
            """);
        }
        source.replace("Wolf/tryToTame(Player)/call nextInt", """
                if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit - added event call
        """);
    }
}
