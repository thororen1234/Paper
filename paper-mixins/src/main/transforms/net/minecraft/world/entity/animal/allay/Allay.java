package io.papermc.paper.transforms.net.minecraft.world.entity.animal.allay;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Allay implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Allay/spinningAnimationTicks0", "    public boolean forceDancing = false; // CraftBukkit\n");
        source.insert("before Allay/makeBrain(Brain.Packed)", """
            // CraftBukkit start
            public void setCanDuplicate(boolean canDuplicate) {
                this.entityData.set(Allay.DATA_CAN_DUPLICATE, canDuplicate);
            }
            // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.replace("Allay/aiStep()/call heal", """
                        this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
            """);
        } else {
            source.replace("Allay/aiStep()/call healNaturally", """
                        this.healNaturally(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
            """);
        }
        source.replace("Allay/mobInteract(Player, InteractionHand)/call duplicateAllay", """
                    // CraftBukkit start - handle cancel duplication
                    Allay allay = this.duplicateAllay();
                    if (allay == null) {
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.insert("before Allay/shouldStopDancing()/equal_to", "        if (this.forceDancing) {return false;} // CraftBukkit\n");
        source.replace("Allay/dropEquipment(ServerLevel)/call forEach", """
                this.inventory.getItems().stream().filter(item -> !item.isEmpty()).forEach(stack -> this.spawnAtLocation(level, stack)); // Paper - delay removal post event - taken from removeAllItems
                this.postDeathEventTasks.add(this.inventory::clearContent); // Paper - only clear after death event
        """);
        source.replace("Allay/dropEquipment(ServerLevel)/call has", """
                if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) && !this.droppedEquipmentSlots.contains(EquipmentSlot.MAINHAND)) { // Paper
        """);
        source.replace("Allay/dropEquipment(ServerLevel)/call setItemSlot", """
                    this.postDeathEventTasks.add(() -> this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)); // Paper
        """);
        source.replace("Allay/readAdditionalSaveData(ValueInput)/call getIntOr", """
                this.setDuplicationCooldown(input.getLongOr("DuplicationCooldown", 0)); // Paper - Load as long
        """);
        source.replace("Allay/duplicateAllay()/modifiers", "    public @Nullable Allay duplicateAllay() { // CraftBukkit - return allay\n");
        source.replace("Allay/duplicateAllay()/call addFreshEntity", """
                    this.level().addFreshEntity(allay, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DUPLICATION); // CraftBukkit - reason for duplicated allay
        """);
        source.insert("after Allay/duplicateAllay()/if", """

                return allay; // CraftBukkit
        """);
    }
}
