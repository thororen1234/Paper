package io.papermc.paper.transforms.net.minecraft.world.entity.animal.panda;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Panda implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Panda/sit(boolean)/call setFlag", """
                if (!new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), value).callEvent()) return; // Paper - Add EntityToggleSitEvent
        """);
        source.insert("before Panda/afterSneeze()/call jumpFromGround", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(this.getBukkitEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("after Panda/afterSneeze()/call jumpFromGround", """
                        } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("Panda/pickUpItem(ServerLevel, ItemEntity)/call isEmpty", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, 0, !(this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && Panda.canPickUpAndEat(entity))).isCancelled()) { // CraftBukkit
        """);
        source.replace("Panda/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after Panda/mobInteract(Player, InteractionHand)/call isClientSide", """
                            final ItemStack breedCopy = interactionItemStack.copy(); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Panda/mobInteract(Player, InteractionHand)/call setInLove", """
                            this.setInLove(player, breedCopy); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Panda/PandaHurtByTargetGoal/alertOther(Mob, LivingEntity)/call setTarget", """
                        other.setTarget(hurtByMob, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY); // CraftBukkit
        """);
    }
}
