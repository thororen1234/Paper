package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemFrame/fixed", """
            public @Nullable MapId cachedMapId; // Paper - Perf: Cache map ids on item frames
        """);
        source.insert("before ItemFrame/calculateBoundingBox(BlockPos, Direction)/f", """
                // CraftBukkit start - break out BB calc into own method
                return ItemFrame.calculateBoundingBoxStatic(pos, direction);
            }

            public static AABB calculateBoundingBoxStatic(BlockPos pos, Direction direction) {
                // CraftBukkit end
        """);
        source.replace("head ItemFrame/push(double, double, double)", "after ItemFrame/push(double, double, double)/x", """
            public void push(double x, double y, double z, @Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("ItemFrame/push(double, double, double)/use x", """
                    super.push(x, y, z, pushingEntity); // Paper - add push source entity param
        """);
        source.insert("before ItemFrame/hurtServer(ServerLevel, DamageSource, float)/call dropItem", """
                        // CraftBukkit start - fire EntityDamageEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, false) || this.isRemoved()) {
                            return true;
                        }
                        // CraftBukkit end
                        // Paper start - Add PlayerItemFrameChangeEvent
                        if (damageSource.getEntity() instanceof Player player) {
                            var event = new io.papermc.paper.event.player.PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE);
                            if (!event.callEvent()) return true; // return true here because you aren't cancelling the damage, just the change
                            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false);
                        }
                        // Paper end - Add PlayerItemFrameChangeEvent
        """);
        source.insert("before ItemFrame/getFramedMapId(ItemStack)", """
            // Paper start - Fix MC-123848 (spawn item frame drops above block)
            @Nullable
            @Override
            public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(ServerLevel serverLevel, ItemStack stack) {
                return this.spawnAtLocation(serverLevel, stack, this.getDirection() == Direction.DOWN ? -0.6F : 0.0F);
            }
            // Paper end

        """);
        source.insert("head ItemFrame/setItem(ItemStack, boolean)", """
                // CraftBukkit start
                this.setItem(stack, updateNeighbours, true);
            }

            public void setItem(ItemStack stack, boolean updateNeighbours, boolean playSound) {
                // CraftBukkit end
        """);
        source.replace("after ItemFrame/setItem(ItemStack, boolean)/call set", "before ItemFrame/setItem(ItemStack, boolean)/float_literal", """
                if (!stack.isEmpty() && updateNeighbours && playSound) { // CraftBukkit // Paper - only play sound when update flag is set
        """);
        source.insert("head ItemFrame/onItemChanged(ItemStack)", """
                this.cachedMapId = item.getComponents().get(net.minecraft.core.component.DataComponents.MAP_ID); // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("ItemFrame/interact(Player, InteractionHand)/call setItem", """
                                // Paper start - Add PlayerItemFrameChangeEvent
                                io.papermc.paper.event.player.PlayerItemFrameChangeEvent event = new io.papermc.paper.event.player.PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), itemInHand.asBukkitCopy(), io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction.PLACE);
                                if (!event.callEvent()) {
                                    return InteractionResult.FAIL;
                                }
                                this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()));
                                // Paper end - Add PlayerItemFrameChangeEvent
        """);
        source.insert("before ItemFrame/interact(Player, InteractionHand)/float_literal", """
                        // Paper start - Add PlayerItemFrameChangeEvent
                        io.papermc.paper.event.player.PlayerItemFrameChangeEvent event = new io.papermc.paper.event.player.PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction.ROTATE);
                        if (!event.callEvent()) {
                            return InteractionResult.FAIL;
                        }
                        setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false, false);
                        // Paper end - Add PlayerItemFrameChangeEvent
        """);
    }
}
