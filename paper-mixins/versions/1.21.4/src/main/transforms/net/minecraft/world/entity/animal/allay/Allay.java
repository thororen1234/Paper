package io.papermc.paper.transforms.net.minecraft.world.entity.animal.allay;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Allay implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Allay/spinningAnimationTicks0", """
            public boolean forceDancing = false; // CraftBukkit
        """);
        source.insert("before Allay/brainProvider()", """
            // CraftBukkit start
            public void setCanDuplicate(boolean canDuplicate) {
                this.entityData.set(Allay.DATA_CAN_DUPLICATE, canDuplicate);
            }
            // CraftBukkit end

        """);
        source.replace("Allay/aiStep()/call heal", """
                    this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
        """);
        source.replace("Allay/mobInteract(Player, InteractionHand)/call duplicateAllay", """
                    // CraftBukkit start - handle cancel duplication
                    Allay allay = this.duplicateAllay();
                    if (allay == null) {
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.insert("head Allay/shouldStopDancing()", """
                if (this.forceDancing) {return false;} // CraftBukkit
        """);
        source.replace("Allay/readAdditionalSaveData(CompoundTag)/call getInt", """
                this.duplicationCooldown = compound.getLong("DuplicationCooldown"); // Paper - Load as long
        """);
        source.replace("before Allay/duplicateAllay()", "after Allay/duplicateAllay()/modifiers", """
            @Nullable public Allay duplicateAllay() { // CraftBukkit - return allay
        """);
        source.replace("Allay/duplicateAllay()/call addFreshEntity", """
                    this.level().addFreshEntity(allay, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DUPLICATION); // CraftBukkit - reason for duplicated allay
        """);
        source.insert("tail Allay/duplicateAllay()", """

                return allay; // CraftBukkit
        """);
    }
}
