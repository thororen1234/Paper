package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Witch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Witch/aiStep()/list", """
                                // Paper start - WitchConsumePotionEvent
                                com.destroystokyo.paper.event.entity.WitchConsumePotionEvent event = new com.destroystokyo.paper.event.entity.WitchConsumePotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack));

                                List<MobEffectInstance> list = event.callEvent() ? PotionUtils.getMobEffects(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion())) : null;
                                // Paper end - WitchConsumePotionEvent
        """);
        source.replace("before Witch/aiStep()/new ItemStack", "after Witch/aiStep()/call addTransientModifier", """
                            this.setDrinkingPotion(PotionUtils.setPotion(new ItemStack(Items.POTION), potionregistry)); // Paper - logic moved into setDrinkingPotion, copy exact impl into the method and then comment out
        """);
        source.insert("after Witch/aiStep()", """

            // Paper start - moved to its own method
            public void setDrinkingPotion(ItemStack potion) {
                potion = org.bukkit.craftbukkit.event.CraftEventFactory.handleWitchReadyPotionEvent(this, potion);
                this.setItemSlot(EquipmentSlot.MAINHAND, potion);
                this.usingTime = this.getMainHandItem().getUseDuration();
                this.setUsingItem(true);
                if (!this.isSilent()) {
                    this.level().playSound((Player) null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_DRINK, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                }

                AttributeInstance attributemodifiable = this.getAttribute(Attributes.MOVEMENT_SPEED);

                attributemodifiable.removeModifier(Witch.SPEED_MODIFIER_DRINKING.getId());
                attributemodifiable.addTransientModifier(Witch.SPEED_MODIFIER_DRINKING);
            }
            // Paper end
        """);
        source.insert("before Witch/performRangedAttack(LivingEntity, float)/entitypotion", """
                    // Paper start - WitchThrowPotionEvent
                    ItemStack potion = PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potionregistry);
                    com.destroystokyo.paper.event.entity.WitchThrowPotionEvent event = new com.destroystokyo.paper.event.entity.WitchThrowPotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), (org.bukkit.entity.LivingEntity) target.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                    if (!event.callEvent()) {
                        return;
                    }
                    potion = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion());
        """);
        source.replace("after Witch/performRangedAttack(LivingEntity, float)/entitypotion", "after Witch/performRangedAttack(LivingEntity, float)/call setItem", """
                    entitypotion.setItem(potion);
                    // Paper end - WitchThrowPotionEvent
        """);
    }
}
