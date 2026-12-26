package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access BlockPos", """
        import io.papermc.paper.event.player.PlayerItemFrameChangeEvent; // Paper - Add PlayerItemFrameChangeEvent
        """);
        source.insert("after ItemFrame/fixed", """
            public @Nullable MapId cachedMapId; // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("head ItemFrame/push(double, double, double)", "after ItemFrame/push(double, double, double)/deltaX", """
            public void push(double deltaX, double deltaY, double deltaZ, @org.jetbrains.annotations.Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("ItemFrame/push(double, double, double)/call push", """
                    super.push(deltaX, deltaY, deltaZ, pushingEntity); // Paper - add push source entity param
        """);
        source.insert("before ItemFrame/hurtServer(ServerLevel, DamageSource, float)/call dropItem", """
                        // Paper start - Add PlayerItemFrameChangeEvent
                        if (source.getEntity() instanceof Player player) {
                            var event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE);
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
        source.replace("ItemFrame/setItem(ItemStack, boolean, boolean)/use playSound", """
                if (!itemstack.isEmpty() && flag && playSound) { // CraftBukkit // Paper - only play sound when update flag is set
        """);
        source.insert("head ItemFrame/onItemChanged(ItemStack)", """
                this.cachedMapId = stack.getComponents().get(net.minecraft.core.component.DataComponents.MAP_ID); // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("ItemFrame/interact(Player, InteractionHand)/call setItem", """
                                // Paper start - Add PlayerItemFrameChangeEvent
                                PlayerItemFrameChangeEvent event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), itemstack.asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.PLACE);
                                if (!event.callEvent()) {
                                    return InteractionResult.FAIL;
                                }
                                this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()));
                                // Paper end - Add PlayerItemFrameChangeEvent
        """);
        source.insert("before ItemFrame/interact(Player, InteractionHand)/float_literal", """
                        // Paper start - Add PlayerItemFrameChangeEvent
                        PlayerItemFrameChangeEvent event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.ROTATE);
                        if (!event.callEvent()) {
                            return InteractionResult.FAIL;
                        }
                        setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false, false);
                        // Paper end - Add PlayerItemFrameChangeEvent
        """);
    }
}
