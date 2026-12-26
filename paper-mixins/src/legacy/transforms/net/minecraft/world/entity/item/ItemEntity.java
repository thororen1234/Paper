package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access player", "before ItemEntity", """
        // CraftBukkit end
        import org.bukkit.event.player.PlayerAttemptPickupItemEvent; // Paper

        """);
        source.insert("after ItemEntity/minus", """
            public boolean canMobPickup = true; // Paper - Item#canEntityPickup
            private int despawnRate = -1; // Paper - Alternative item-despawn-rate
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
        """);
        source.replace("head ItemEntity/<init>(Level, double, double, double, ItemStack)", "tail ItemEntity/<init>(Level, double, double, double, ItemStack)", """
                // Paper start - Don't use level random in entity constructors (to make them thread-safe)
                this(EntityType.ITEM, world);
                this.setPos(x, y, z);
                this.setDeltaMovement(this.random.nextDouble() * 0.2D - 0.1D, 0.2D, this.random.nextDouble() * 0.2D - 0.1D);
                this.setItem(stack);
                // Paper end - Don't use level random in entity constructors
        """);
        source.insert("after ItemEntity/tick()/minus_assignment", """
                    this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
        """);
        source.replace("ItemEntity/tick()/call getId", """
                    if (!this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() > 9.999999747378752E-6D || (this.tickCount + this.getId()) % 4 == 0) { // Paper - Diff on change
        """);
        //? if >= 1.20.6 {
        source.replace("before ItemEntity/tick()/if [9/16]", "before ItemEntity/tick()/multiply", """
                        // Paper start - Friction API
                        if (frictionState == net.kyori.adventure.util.TriState.FALSE) {
                            f = 1F;
                        } else if (this.onGround()) {
                            // Paper end - Friction API
        """);
        //?} else {
        /*source.replace("before ItemEntity/tick()/if [10/17]", "before ItemEntity/tick()/multiply", """
                        // Paper start - Friction API
                        if (frictionState == net.kyori.adventure.util.TriState.FALSE) {
                            f1 = 1F;
                        } else if (this.onGround()) {
                            // Paper end - Friction API
        """);
        source.replace("before ItemEntity/tick()/type_cast [3/3]", "before ItemEntity/tick()/if [11/17]", """
                        this.setDeltaMovement(this.getDeltaMovement().multiply((double) f1, frictionState == net.kyori.adventure.util.TriState.FALSE ? 1D : 0.98D, (double) f1)); // Paper - Friction API
        """);
        *///?}
        source.replace("ItemEntity/tick()/greater_than_equal", """
                    if (!this.level().isClientSide && this.age >= this.despawnRate) { // Spigot // Paper - Alternative item-despawn-rate
        """);
        source.insert("after ItemEntity/inactiveTick()/minus_assignment", """
                this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
        """);
        source.replace("ItemEntity/inactiveTick()/call level", """
                if (!this.level().isClientSide && this.age >= this.despawnRate) { // Spigot // Paper - Alternative item-despawn-rate
        """);
        source.insert("before ItemEntity/mergeWithNeighbours()/call tryToMerge", """
                            // Paper start - Fix items merging through walls
                            if (this.level().paperConfig().fixes.fixItemsMergingThroughWalls) {
                                if (this.level().clipDirect(this.position(), entityitem.position(),
                                    net.minecraft.world.phys.shapes.CollisionContext.of(this)) == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                                    continue;
                                }
                            }
                            // Paper end - Fix items merging through walls
        """);
        source.replace("before ItemEntity/isMergable()/return", "tail ItemEntity/isMergable()", """
                return this.isAlive() && this.pickupDelay != 32767 && this.age != -32768 && this.age < this.despawnRate && itemstack.getCount() < itemstack.getMaxStackSize(); // Paper - Alternative item-despawn-rate
        """);
        source.insert("after ItemEntity/addAdditionalSaveData(CompoundTag)/nbt", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    nbt.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.insert(
            //? if >= 1.20.6 {
            "before ItemEntity/readAdditionalSaveData(CompoundTag)/call isEmpty",
            //?} else {
            /*"before ItemEntity/readAdditionalSaveData(CompoundTag)/nbttagcompound1",
            *///?}
            """
                // Paper start - Friction API
                if (nbt.contains("Paper.FrictionState")) {
                    String fs = nbt.getString("Paper.FrictionState");
                    try {
                        frictionState = net.kyori.adventure.util.TriState.valueOf(fs);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state " + fs + " for " + this);
                    }
                }
                // Paper end - Friction API

        """);
        source.insert("after ItemEntity/playerTouch(net.minecraft.world.entity.player.Player)/minus", """
                    boolean flyAtPlayer = false; // Paper

                    // Paper start - PlayerAttemptPickupItemEvent
                    if (this.pickupDelay <= 0) {
                        PlayerAttemptPickupItemEvent attemptEvent = new PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        this.level().getCraftServer().getPluginManager().callEvent(attemptEvent);

                        flyAtPlayer = attemptEvent.getFlyAtPlayer();
                        if (attemptEvent.isCancelled()) {
                            if (flyAtPlayer) {
                                player.take(this, i);
                            }

                            return;
                        }
                    }
                    // Paper end - PlayerAttemptPickupItemEvent
        """);
        source.insert("before ItemEntity/playerTouch(net.minecraft.world.entity.player.Player)/if [3/8]", """
                        flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
        """);
        source.insert("before ItemEntity/playerTouch(net.minecraft.world.entity.player.Player)/return [1/2]", """
                            // Paper start
                            if (flyAtPlayer) {
                                player.take(this, i);
                            }
                            // Paper end
        """);
        source.insert("after ItemEntity/playerTouch(net.minecraft.world.entity.player.Player)/call add", """
                        if (flyAtPlayer) // Paper - PlayerPickupItemEvent
        """);
        source.insert("tail ItemEntity/setItem(ItemStack)", """
                this.despawnRate = this.level().paperConfig().entities.spawning.altItemDespawnRate.enabled ? this.level().paperConfig().entities.spawning.altItemDespawnRate.items.getOrDefault(stack.getItem(), this.level().spigotConfig.itemDespawnRate) : this.level().spigotConfig.itemDespawnRate; // Paper - Alternative item-despawn-rate
        """);
        source.replace("before ItemEntity/makeFakeItem()/minus", "tail ItemEntity/makeFakeItem()", """
                this.age = this.despawnRate - 1; // Spigot // Paper - Alternative item-despawn-rate
        """);
    }
}
