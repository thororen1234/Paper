package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Witch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Witch/aiStep()/call get", """
                            // Paper start - WitchConsumePotionEvent
                            if (itemStack.is(Items.POTION)) {
                                com.destroystokyo.paper.event.entity.WitchConsumePotionEvent event = new com.destroystokyo.paper.event.entity.WitchConsumePotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack));
                                potion = event.callEvent() ? org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getPotion()).get(DataComponents.POTION_CONTENTS) : null;
                            }
                            // Paper end - WitchConsumePotionEvent
        """);
        source.replace("Witch/aiStep()/call getOrDefault", """
                                potion.forEachEffect(effect -> this.addEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK), itemStack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0F)); // CraftBukkit
        """);
        source.replace("before Witch/aiStep()/call createItemStack", "after Witch/aiStep()/call addTransientModifier", """
                            this.setDrinkingPotion(PotionContents.createItemStack(Items.POTION, potion)); // Paper - logic moved into setDrinkingPotion, copy exact impl into the method and then comment out
        """);
        source.insert("before Witch/getCelebrateSound()", """
            // Paper start - moved to its own method
            public void setDrinkingPotion(ItemStack potion) {
                potion = org.bukkit.craftbukkit.event.CraftEventFactory.handleWitchReadyPotionEvent(this, potion);
                this.setItemSlot(EquipmentSlot.MAINHAND, potion);
                this.usingTime = this.getMainHandItem().getUseDuration(this);
                this.setUsingItem(true);
                if (!this.isSilent()) {
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_DRINK, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                }

                AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);

                speed.removeModifier(Witch.SPEED_MODIFIER_DRINKING_ID);
                speed.addTransientModifier(Witch.SPEED_MODIFIER_DRINKING);
            }
            // Paper end

        """);
        source.insert("before Witch/performRangedAttack(LivingEntity, float)/call spawnProjectileUsingShoot", """
                        // Paper start - WitchThrowPotionEvent
                        com.destroystokyo.paper.event.entity.WitchThrowPotionEvent event = new com.destroystokyo.paper.event.entity.WitchThrowPotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), target.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack));
                        if (!event.callEvent()) {
                            return;
                        }
                        itemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion());
                        // Paper end - WitchThrowPotionEven
        """);
    }
}
