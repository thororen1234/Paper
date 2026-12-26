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
        """);
        source.insert("after ItemEntity/tick()/minus_assignment", """
                    this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
        """);
        source.replace("ItemEntity/tick()/call getId", """
                    if (!this.onGround || this.getDeltaMovement().horizontalDistanceSqr() > 9.999999747378752E-6D || this.tickCount % 4 == 0) { // Paper - Ensure checking item movement is always offset from Spigot's entity activation range check
        """);
        source.replace("ItemEntity/tick()/greater_than_equal", """
                    if (!this.level.isClientSide && this.age >= this.getDespawnRate()) { // Spigot // Paper
        """);
        source.insert("after ItemEntity/inactiveTick()/minus_assignment", """
                this.pickupDelay = Math.max(0, this.pickupDelay); // Paper - don't go below 0
        """);
        source.replace("ItemEntity/inactiveTick()/conditional_and", """
                if (!this.level.isClientSide && this.age >= this.getDespawnRate()) { // Spigot // Paper
        """);
        source.insert("head ItemEntity/mergeWithNeighbours()/block [2/6]", """
                    // Paper start - avoid item merge if stack size above max stack size
                    ItemStack stack = getItem();
                    if (stack.getCount() >= stack.getMaxStackSize()) return;
                    // Paper end
        """);
        source.insert("before ItemEntity/mergeWithNeighbours()/call tryToMerge", """
                            // Paper Start - Fix items merging through walls
                                if (this.level.paperConfig.fixItemsMergingThroughWalls) {
                                    net.minecraft.world.level.ClipContext rayTrace = new net.minecraft.world.level.ClipContext(this.position(), entityitem.position(),
                                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this);
                                    net.minecraft.world.phys.BlockHitResult rayTraceResult = level.clip(rayTrace);
                                    if (rayTraceResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) continue;
                                }
                            // Paper End
        """);
        source.replace("before ItemEntity/isMergable()/return", "tail ItemEntity/isMergable()", """
                return this.isAlive() && this.pickupDelay != 32767 && this.age != -32768 && this.age < this.getDespawnRate() && itemstack.getCount() < itemstack.getMaxStackSize(); // Paper - respect despawn rate in pickup check.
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
        source.replace("after ItemEntity/playerTouch(Player)/call add", "after ItemEntity/playerTouch(Player)/call take", """
                        // Paper Start
                        if (flyAtPlayer) {
                            player.take(this, i);
                        }
                        // Paper End
        """);
        source.replace("before ItemEntity/makeFakeItem()/minus", "tail ItemEntity/makeFakeItem()", """
                this.age = this.getDespawnRate() - 1; // Spigot
        """);
        source.insert("after ItemEntity/makeFakeItem()", """

            // Paper start
            public int getDespawnRate(){
                org.bukkit.Material material = this.getItem().getBukkitStack().getType();
                return level.paperConfig.altItemDespawnRateMap.getOrDefault(material, level.spigotConfig.itemDespawnRate);
            }
            // Paper end
        """);
    }
}
