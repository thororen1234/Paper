package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractHorse", """
        // CraftBukkit start
        import java.util.Arrays;
        import java.util.List;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end

        """);
        source.insert("tail AbstractHorse/anonymous", """

                // CraftBukkit start - add fields and methods
                public final List<HumanEntity> transaction = new java.util.ArrayList<>();
                private int maxStack = MAX_STACK;

                @Override
                public List<ItemStack> getContents() {
                    return Arrays.asList(this.getTheItem());
                }

                @Override
                public void onOpen(CraftHumanEntity player) {
                    this.transaction.add(player);
                }

                @Override
                public void onClose(CraftHumanEntity player) {
                    this.transaction.remove(player);
                }

                @Override
                public List<HumanEntity> getViewers() {
                    return this.transaction;
                }

                @Override
                public int getMaxStackSize() {
                    return this.maxStack;
                }

                @Override
                public void setMaxStackSize(int size) {
                    this.maxStack = size;
                }

                @Override
                public InventoryHolder getOwner() {
                    return (org.bukkit.entity.AbstractHorse) AbstractHorse.this.getBukkitEntity();
                }

                @Override
                public Location getLocation() {
                    return AbstractHorse.this.getBukkitEntity().getLocation();
                }
                // CraftBukkit end
        """);
        source.insert("after AbstractHorse/anonymous", """
            public int maxDomestication = 100; // CraftBukkit - store max domestication value
        """);
        source.replace("head AbstractHorse/isPushable()", "after AbstractHorse/isPushable()/modifiers", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("AbstractHorse/createInventory()/assignment", """
                this.inventory = new SimpleContainer(this.getInventorySize(), (org.bukkit.entity.AbstractHorse) this.getBukkitEntity()); // CraftBukkit
        """);
        source.replace("head AbstractHorse/getMaxTemper()", "tail AbstractHorse/getMaxTemper()", """
                return this.maxDomestication; // CraftBukkit - return stored max domestication instead of 100
        """);
        source.replace("before AbstractHorse/handleEating(Player, ItemStack)/use this [2/14]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [7/14]", """
                        this.setInLove(player, stack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("before AbstractHorse/handleEating(Player, ItemStack)/use this [4/14]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [9/14]", """
                        this.setInLove(player, stack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("AbstractHorse/handleEating(Player, ItemStack)/call heal", """
                    this.heal(f, EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace("AbstractHorse/aiStep()/call heal", """
                        this.heal(1.0F, EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
        """);
        source.insert("before AbstractHorse/mobInteract(Player, InteractionHand)", """
            // Paper start - Horse API
            public void setMouthOpen(boolean open) {
                this.setFlag(FLAG_OPEN_MOUTH, open);
            }

            public boolean isMouthOpen() {
                return this.getFlag(FLAG_OPEN_MOUTH);
            }
            // Paper end - Horse API

        """);
        source.insert("before AbstractHorse/setStanding(boolean)", """
            // Paper start - Horse API
            public void setForceStanding(boolean standing) {
                this.setFlag(FLAG_STANDING, standing);
            }
            // Paper end - Horse API

        """);
        source.insert("after AbstractHorse/addAdditionalSaveData(CompoundTag)/if [1/2]", """
                compound.putInt("Bukkit.MaxDomestication", this.maxDomestication); // CraftBukkit
        """);
        source.insert("after AbstractHorse/readAdditionalSaveData(CompoundTag)/if [2/4]", """
                // CraftBukkit start
                if (compound.contains("Bukkit.MaxDomestication")) {
                    this.maxDomestication = compound.getInt("Bukkit.MaxDomestication");
                }
                // CraftBukkit end
        """);
        source.insert("head AbstractHorse/handleStartJump(int)/block", """
                // CraftBukkit start
                float power;
                if (jumpPower >= 90) {
                    power = 1.0F;
                } else {
                    power = 0.4F + 0.4F * (float) jumpPower / 90.0F;
                }
                if (!CraftEventFactory.callHorseJumpEvent(this, power)) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
