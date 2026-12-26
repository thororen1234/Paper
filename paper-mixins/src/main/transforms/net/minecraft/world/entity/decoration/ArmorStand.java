package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ArmorStand/disabledSlots", """
            public boolean canMove = true; // Paper
            // Paper start - Allow ArmorStands not to tick
            public boolean canTick = true;
            public boolean canTickSetByAPI = false;
            private boolean noTickEquipmentDirty = false;
            // Paper end - Allow ArmorStands not to tick
        """);
        source.insert("after ArmorStand/<init>(EntityType<? extends ArmorStand>, Level)/call super", """
                if (level != null) this.canTick = level.paperConfig().entities.armorStands.tick; // Paper - Allow ArmorStands not to tick
        """);
        source.insert("before ArmorStand/refreshDimensions()", """
            // CraftBukkit start - SPIGOT-3607, SPIGOT-3637
            @Override
            public float getBukkitYaw() {
                return this.getYRot();
            }
            // CraftBukkit end

        """);
        source.insert("before ArmorStand/addAdditionalSaveData(ValueOutput)", """
            // Paper start - Allow ArmorStands not to tick; Still update equipment
            @Override
            public void setItemSlot(EquipmentSlot slot, ItemStack stack, boolean silent) {
                super.setItemSlot(slot, stack, silent);
                this.noTickEquipmentDirty = true;
            }
            // Paper end - Allow ArmorStands not to tick; Still update equipment

        """);
        source.insert("after ArmorStand/addAdditionalSaveData(ValueOutput)/call store", """
                if (this.canTickSetByAPI) output.putBoolean("Paper.CanTickOverride", this.canTick); // Paper - Allow ArmorStands not to tick
        """);
        source.insert("after ArmorStand/readAdditionalSaveData(ValueInput)/call read", """
                // Paper start - Allow ArmorStands not to tick
                if (input.getInt("Paper.CanTickOverride").isPresent()) { // Check if is set
                    this.canTick = input.getBooleanOr("Paper.CanTickOverride", true);
                    this.canTickSetByAPI = true;
                }
                // Paper end - Allow ArmorStands not to tick
        """);
        source.replace("ArmorStand/isPushable()/primitive_type", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("ArmorStand/pushEntities()/call level", """
                if (!this.level().paperConfig().entities.armorStands.doCollisionEntityLookups) return; // Paper - Option to prevent armor stands from doing entity lookups
                for (Entity entity : this.level().getEntitiesOfClass(AbstractMinecart.class, this.getBoundingBox(), RIDABLE_MINECARTS)) { // Paper - optimise collisions
        """);
        source.insert("before ArmorStand/swapItem(Player, EquipmentSlot, ItemStack, InteractionHand)/call hasInfiniteMaterials", """
                // CraftBukkit start
                org.bukkit.inventory.ItemStack armorStandItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack);
                org.bukkit.inventory.ItemStack playerHeldItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(playerItemStack);

                org.bukkit.entity.Player player1 = (org.bukkit.entity.Player) player.getBukkitEntity();
                org.bukkit.entity.ArmorStand self = (org.bukkit.entity.ArmorStand) this.getBukkitEntity();

                org.bukkit.inventory.EquipmentSlot slot1 = org.bukkit.craftbukkit.CraftEquipmentSlot.getSlot(slot);
                org.bukkit.inventory.EquipmentSlot hand1 = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand);
                org.bukkit.event.player.PlayerArmorStandManipulateEvent armorStandManipulateEvent = new org.bukkit.event.player.PlayerArmorStandManipulateEvent(player1, self, playerHeldItem, armorStandItem, slot1, hand1);
                this.level().getCraftServer().getPluginManager().callEvent(armorStandManipulateEvent);

                if (armorStandManipulateEvent.isCancelled()) {
                    return true;
                }
                // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [1/4]", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage)) {
                            return false;
                        }
                        this.kill(level, source); // CraftBukkit
                        // CraftBukkit end
            """);
        } else {
            source.insert("after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/access BYPASSES_INVULNERABILITY", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage)) {
                            return false;
                        }
                        // CraftBukkit end
            """);
        }
        source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call isMarker", """
                if (this.isInvulnerableTo(level, source) /*|| this.invisible*/ || this.isMarker()) { // CraftBukkit
        """);
        source.replace("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call brokenByAnything", "after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [2/4]", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
                    // Paper start - avoid duplicate event call
                    org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(level, source);
                    if (!event.isCancelled()) this.kill(level, source, false); // CraftBukkit
                    // Paper end
        """);
        source.insert("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call isOnFire", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call getHealth", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/allowIncrementalBreaking", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [3/4]", "                    this.kill(level, source); // CraftBukkit\n");
        }
        source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call brokenByPlayer", """
                            org.bukkit.event.entity.EntityDeathEvent event = this.brokenByPlayer(level, source); // Paper
        """);
        source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [4/4]", """
                            if (!event.isCancelled()) this.kill(level, source, false); // Paper - we still need to kill to follow vanilla logic (emit the game event etc...)
        """);
        source.replace("before ArmorStand/causeDamage(ServerLevel, DamageSource, float)/call brokenByAnything", "after ArmorStand/causeDamage(ServerLevel, DamageSource, float)/call kill", """
                    // Paper start - avoid duplicate event call
                    org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(level, source);
                    if (!event.isCancelled()) this.kill(level, source, false); // CraftBukkit
                    // Paper end
        """);
        source.replace("ArmorStand/brokenByPlayer(ServerLevel, DamageSource)/level", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByPlayer(final ServerLevel level, final DamageSource source) { // Paper
        """);
        source.replace("before ArmorStand/brokenByPlayer(ServerLevel, DamageSource)/call level", "after ArmorStand/brokenByPlayer(ServerLevel, DamageSource)/call brokenByAnything", """
                this.deathDropItems = new java.util.ArrayList<>(); // Paper
                this.deathDropItems.add(new DefaultDrop(result, stack -> Block.popResource(this.level(), this.blockPosition(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior
                return this.brokenByAnything(level, source); // Paper
        """);
        source.replace("ArmorStand/brokenByAnything(ServerLevel, DamageSource)/level", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByAnything(final ServerLevel level, final DamageSource source) { // Paper
        """);
        source.insert("before ArmorStand/brokenByAnything(ServerLevel, DamageSource)/call dropAllDeathLoot", """
                if (this.deathDropItems == null) this.deathDropItems = new java.util.ArrayList<>(); // Paper
        """);
        source.replace("ArmorStand/brokenByAnything(ServerLevel, DamageSource)/call set", """
                    this.postDeathEventTasks.add(() -> this.equipment.set(slot, ItemStack.EMPTY)); // Paper - move equipment removal past event call
                    ItemStack itemStack = this.equipment.get(slot); // Paper
        """);
        source.replace("ArmorStand/brokenByAnything(ServerLevel, DamageSource)/call level", """
                        this.deathDropItems.add(new DefaultDrop(itemStack, stack -> Block.popResource(this.level(), this.blockPosition().above(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior; mirror so we can destroy it later - though this call site was safe & spawn drops correctly}
        """);
        source.insert("after ArmorStand/brokenByAnything(ServerLevel, DamageSource)/enhanced_for_loop", """
                // Paper start - call EntityDeathEvent
                org.bukkit.event.entity.EntityDeathEvent deathEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(level, this, source, this.deathDropItems, true);
                this.deathDropItems = null;
                if (!deathEvent.isCancelled()) {
                    this.postDeathEventTasks.forEach(Runnable::run);
                }
                this.postDeathEventTasks.clear();
                return deathEvent;
                // Paper end - call EntityDeathEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("ArmorStand/kill(ServerLevel, Entity)/level", """
                // Paper start - Allow ArmorStands not to tick
                @Override
                public void tick() {
                    if (!this.canTick) {
                        if (this.noTickEquipmentDirty) {
                            this.noTickEquipmentDirty = false;
                            this.detectEquipmentUpdates();
                        }

                        // Still tick for death, otherwise leaves permanent entities
                        // Same logic as LivingEntity#baseTick
                        if (this.isDeadOrDying() && this.level().shouldTickDeath(this)) {
                            this.tickDeath();
                        }

                        return;
                    }
                    super.tick();
                }
                // Paper end - Allow ArmorStands not to tick

                // Paper start - pass damage source for event
                public void kill(final ServerLevel level, final @Nullable DamageSource source) {
                    this.kill(level, source, true);
                }

                public void kill(final ServerLevel level, final @Nullable DamageSource source, final boolean callEvent) {
                    if (callEvent && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(level, this, (source == null ? this.damageSources().genericKill() : source))) {
                        return;
                    }
                    // Paper end - pass damage source for event
                    // final Entity attributedTo = source == null ? null : source.getEntity(); // Paper - Backport MC-311924 fix
                    this.lastDamageSource = source; // // Paper - Backport MC-311924 fix
            """);
            source.replace("ArmorStand/kill(ServerLevel, Entity)/call gameEvent", "        this.gameEvent(GameEvent.ENTITY_DIE); // Paper - Backport MC-311924 fix\n");
        } else {
            source.insert("before ArmorStand/kill(ServerLevel, DamageSource)", """
                // Paper start - Allow ArmorStands not to tick
                @Override
                public void tick() {
                    if (!this.canTick) {
                        if (this.noTickEquipmentDirty) {
                            this.noTickEquipmentDirty = false;
                            this.detectEquipmentUpdates();
                        }

                        // Still tick for death, otherwise leaves permanent entities
                        // Same logic as LivingEntity#baseTick
                        if (this.isDeadOrDying() && this.level().shouldTickDeath(this)) {
                            this.tickDeath();
                        }

                        return;
                    }
                    super.tick();
                }
                // Paper end - Allow ArmorStands not to tick

            """);
            source.replace("before ArmorStand/kill(ServerLevel, DamageSource)/call setLastDamageSource", "after ArmorStand/kill(ServerLevel, DamageSource)/call kill", """
                    kill(level, source, true); // Paper - entity death event
            """);
            source.insert("before ArmorStand/kill(ServerLevel)/call remove", """
                    // Paper start - entity death event
                    this.kill(level, null, true);
                }
                protected void kill(final ServerLevel level, final DamageSource source, final boolean callEvent) {
                    if (callEvent && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(level, this, (source == null ? this.damageSources().genericKill() : source))) {
                        return;
                    }
                    if (source != null) this.setLastDamageSource(source);
                    // Paper end - entity death event
            """);
        }
        source.insert("after ArmorStand/ArmorStandPose", """

            // Paper start
            @Override
            public void move(net.minecraft.world.entity.MoverType type, Vec3 movement) {
                if (this.canMove) {
                    super.move(type, movement);
                }
            }
            // Paper end
        """);
    }
}
