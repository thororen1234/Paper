package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Witch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Witch/aiStep()/call get", """
                            // Paper start - WitchConsumePotionEvent
                            if (itemstack.is(Items.POTION)) {
                                com.destroystokyo.paper.event.entity.WitchConsumePotionEvent event = new com.destroystokyo.paper.event.entity.WitchConsumePotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack));
                                potioncontents = event.callEvent() ? org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getPotion()).get(DataComponents.POTION_CONTENTS) : null;
                            }
                            // Paper end - WitchConsumePotionEvent
        """);
        source.replace("before Witch/aiStep()/call createItemStack", "after Witch/aiStep()/call addTransientModifier", """
                            this.setDrinkingPotion(PotionContents.createItemStack(Items.POTION, holder)); // Paper - logic moved into setDrinkingPotion, copy exact impl into the method and then comment out
        """);
        source.insert("after Witch/aiStep()", """

            // Paper start - moved to its own method
            public void setDrinkingPotion(ItemStack potion) {
                potion = org.bukkit.craftbukkit.event.CraftEventFactory.handleWitchReadyPotionEvent(this, potion);
                this.setItemSlot(EquipmentSlot.MAINHAND, potion);
                this.usingTime = this.getMainHandItem().getUseDuration(this);
                this.setUsingItem(true);
                if (!this.isSilent()) {
                    this.level().playSound((Player) null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_DRINK, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                }

                AttributeInstance attributemodifiable = this.getAttribute(Attributes.MOVEMENT_SPEED);

                attributemodifiable.removeModifier(Witch.SPEED_MODIFIER_DRINKING_ID);
                attributemodifiable.addTransientModifier(Witch.SPEED_MODIFIER_DRINKING);
            }
            // Paper end
        """);
        source.insert("before Witch/performRangedAttack(LivingEntity, float)/entitypotion", """
                    // Paper start - WitchThrowPotionEvent
                    ItemStack potion = PotionContents.createItemStack(Items.SPLASH_POTION, holder);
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
