package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemFrame/fixed", "    public @Nullable MapId cachedMapId; // Paper - Perf: Cache map ids on item frames\n");
        if (source.version().equals("26.3")) {
            source.insert("before ItemFrame/calculateBoundingBox(BlockPos, Direction)", """
                // Paper start - MC-311788 workaround
                @Override
                public boolean getRequiresPrecisePosition() {
                    return true; // Fix client bug that applies stale position data on relative moves by forcing absolute positions
                }
                // Paper end - MC-311788 workaround

            """);
        }
        source.insert("before ItemFrame/createBoundingBox(BlockPos, Direction, boolean)/shiftToBlockWall", """
                // Paper start - add static method
                return createBoundingBoxStatic(blockPos, direction, hasFramedMap);
            }
            public static AABB createBoundingBoxStatic(BlockPos blockPos, Direction direction, boolean hasFramedMap) {
                // Paper end - add static method
        """);
        source.replace("ItemFrame/push(double, double, double)/xa", """
            public void push(final double xa, final double ya, final double za, @Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("ItemFrame/push(double, double, double)/call push", """
                    super.push(xa, ya, za, pushingEntity); // Paper - add push source entity param
        """);
        if (source.version().equals("26.3")) {
            source.replace("ItemFrame/onKilled()/primitive_type", "    public void kill(final ServerLevel level) { // Paper - Backport MC-311924 fix\n");
            source.insert("after ItemFrame/onKilled()/call getItem", "        super.kill(level); // Paper - Backport MC-311924 fix\n");
        }
        source.insert("before ItemFrame/hurtServer(ServerLevel, DamageSource, float)/call dropItem", """
                        // CraftBukkit start - fire EntityDamageEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, false) || this.isRemoved()) {
                            return true;
                        }
                        // CraftBukkit end
                        // Paper start - Add PlayerItemFrameChangeEvent
                        if (source.getEntity() instanceof Player player) {
                            var event = new io.papermc.paper.event.player.PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(this.getItem()), io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE);
                            if (!event.callEvent()) return true; // return true here because you aren't cancelling the damage, just the change
                            this.setItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()), false);
                        }
                        // Paper end - Add PlayerItemFrameChangeEvent
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ItemFrame/getFramedMapId(ItemStack)", """
                // Paper start - Fix MC-123848 (spawn item frame drops above block)
                @Override
                public net.minecraft.world.entity.item.@Nullable ItemEntity spawnAtLocation(ServerLevel serverLevel, ItemStack stack) {
                    return this.spawnAtLocation(serverLevel, stack, this.getDirection() == Direction.DOWN ? -0.6F : 0.0F);
                }
                // Paper end

            """);
        }
        source.insert("after ItemFrame/setItem(ItemStack, boolean)/itemStack", """
                // CraftBukkit start
                this.setItem(itemStack, updateNeighbours, true);
            }

            public void setItem(ItemStack itemStack, final boolean updateNeighbours, boolean playSound) {
                // CraftBukkit end
        """);
        source.replace("ItemFrame/setItem(ItemStack, boolean)/call isEmpty [2/2]", """
                if (!itemStack.isEmpty() && updateNeighbours && playSound) { // CraftBukkit // Paper - only play sound when update flag is set
        """);
        source.insert("before ItemFrame/onItemChanged(ItemStack)/call recalculateBoundingBox", """
                this.cachedMapId = item.getComponents().get(net.minecraft.core.component.DataComponents.MAP_ID); // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("ItemFrame/interact(Player, InteractionHand, Vec3)/call setItem", """
                            // Paper start - Add PlayerItemFrameChangeEvent
                            io.papermc.paper.event.player.PlayerItemFrameChangeEvent event = new io.papermc.paper.event.player.PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack), io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction.PLACE);
                            if (!event.callEvent()) {
                                return InteractionResult.FAIL;
                            }
                            this.setItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()));
                            // Paper end - Add PlayerItemFrameChangeEvent
        """);
        source.insert("before ItemFrame/interact(Player, InteractionHand, Vec3)/call playSound", """
                        // Paper start - Add PlayerItemFrameChangeEvent
                        io.papermc.paper.event.player.PlayerItemFrameChangeEvent event = new io.papermc.paper.event.player.PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(this.getItem()), io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction.ROTATE);
                        if (!event.callEvent()) {
                            return InteractionResult.FAIL;
                        }
                        setItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()), false, false);
                        // Paper end - Add PlayerItemFrameChangeEvent
        """);
    }
}
