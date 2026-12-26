package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access PlayerPickupItemEvent", "before ItemEntity", """
        // CraftBukkit end
        import org.bukkit.event.player.PlayerAttemptPickupItemEvent; // Paper

        """);
        source.insert("after ItemEntity/minus", """
            public boolean canMobPickup = true; // Paper
            private int despawnRate = -1; // Paper
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper
        """);
        source.replace("head ItemEntity/<init>(Level, double, double, double, ItemStack)", "tail ItemEntity/<init>(Level, double, double, double, ItemStack)", """
                // Paper start - don't use world random in entity constructor
                this(EntityType.ITEM, world);
                this.setPos(x, y, z);
                this.setDeltaMovement(this.random.nextDouble() * 0.2D - 0.1D, 0.2D, this.random.nextDouble() * 0.2D - 0.1D);
                this.setItem(stack);
                // Paper end
        """);
        source.insert("after ItemEntity/tick()/minus_assignment", """
                    this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
        """);
        source.replace("ItemEntity/tick()/call getId", """
                    if (!this.onGround || this.getDeltaMovement().horizontalDistanceSqr() > 9.999999747378752E-6D || (this.tickCount + this.getId()) % 4 == 0) { // Paper - Diff on change
        """);
        source.replace("before ItemEntity/tick()/if [10/17]", "before ItemEntity/tick()/multiply", """
                        // Paper start
                        if (frictionState == net.kyori.adventure.util.TriState.FALSE) {
                            f1 = 1F;
                        } else if (this.onGround) {
                            // Paper end
        """);
        source.replace("ItemEntity/tick()/greater_than_equal", """
                    if (!this.level.isClientSide && this.age >= this.despawnRate) { // Spigot // Paper
        """);
        source.insert("after ItemEntity/inactiveTick()/minus_assignment", """
                this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
        """);
        source.replace("ItemEntity/inactiveTick()/conditional_and", """
                if (!this.level.isClientSide && this.age >= this.despawnRate) { // Spigot // Paper
        """);
        source.insert("before ItemEntity/mergeWithNeighbours()/call tryToMerge", """
                            // Paper Start - Fix items merging through walls
                                if (this.level.paperConfig().fixes.fixItemsMergingThroughWalls) {
                                    net.minecraft.world.level.ClipContext rayTrace = new net.minecraft.world.level.ClipContext(this.position(), entityitem.position(),
                                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this);
                                    net.minecraft.world.phys.BlockHitResult rayTraceResult = level.clip(rayTrace);
                                    if (rayTraceResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) continue;
                                }
                            // Paper End
        """);
        source.replace("before ItemEntity/isMergable()/return", "tail ItemEntity/isMergable()", """
                return this.isAlive() && this.pickupDelay != 32767 && this.age != -32768 && this.age < this.despawnRate && itemstack.getCount() < itemstack.getMaxStackSize(); // Paper - respect despawn rate in pickup check.
        """);
        source.insert("after ItemEntity/addAdditionalSaveData(CompoundTag)/nbt", """
                // Paper start
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    nbt.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end
        """);
        source.insert("before ItemEntity/readAdditionalSaveData(CompoundTag)/nbttagcompound1", """
                // Paper start
                if (nbt.contains("Paper.FrictionState")) {
                    String fs = nbt.getString("Paper.FrictionState");
                    try {
                        frictionState = net.kyori.adventure.util.TriState.valueOf(fs);
                    } catch (Exception ignored) {
                        com.mojang.logging.LogUtils.getLogger().error("Unknown friction state " + fs + " for " + this);
                    }
                }
                // Paper end

        """);
        source.insert("after ItemEntity/playerTouch(Player)/minus", """
                    boolean flyAtPlayer = false; // Paper

                    // Paper start
                    if (this.pickupDelay <= 0) {
                        PlayerAttemptPickupItemEvent attemptEvent = new PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        this.level.getCraftServer().getPluginManager().callEvent(attemptEvent);

                        flyAtPlayer = attemptEvent.getFlyAtPlayer();
                        if (attemptEvent.isCancelled()) {
                            if (flyAtPlayer) {
                                player.take(this, i);
                            }

                            return;
                        }
                    }
                    // Paper end
        """);
        source.insert("before ItemEntity/playerTouch(Player)/if [3/8]", """
                        flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
        """);
        source.insert("before ItemEntity/playerTouch(Player)/return [1/2]", """
                            // Paper Start
                            if (flyAtPlayer) {
                                player.take(this, i);
                            }
                            // Paper End
        """);
        source.insert("after ItemEntity/playerTouch(Player)/call add", """
                        if (flyAtPlayer) // Paper
        """);
        source.replace("head ItemEntity/setItem(ItemStack)", "before ItemEntity/setItem(ItemStack)/call set", """
                // com.google.common.base.Preconditions.checkArgument(!stack.isEmpty(), "Cannot drop air"); // CraftBukkit // Paper - Remove check
        """);
        source.insert("tail ItemEntity/setItem(ItemStack)", """
                this.despawnRate = level.paperConfig().entities.spawning.altItemDespawnRate.enabled ? level.paperConfig().entities.spawning.altItemDespawnRate.items.getOrDefault(stack.getItem(), level.spigotConfig.itemDespawnRate) : level.spigotConfig.itemDespawnRate; // Paper
        """);
        source.replace("before ItemEntity/makeFakeItem()/minus", "tail ItemEntity/makeFakeItem()", """
                this.age = this.despawnRate - 1; // Spigot
        """);
    }
}
