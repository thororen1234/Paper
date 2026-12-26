package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import io.papermc.paper.event.player.PlayerItemFrameChangeEvent; // Paper - Add PlayerItemFrameChangeEvent
        """);
        source.insert("after ItemFrame/fixed", """
            public @Nullable MapId cachedMapId; // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("head ItemFrame/push(double, double, double)", "before ItemFrame/push(double, double, double)/if", """
            public void push(double deltaX, double deltaY, double deltaZ, @org.jetbrains.annotations.Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("ItemFrame/push(double, double, double)/call push", """
                    super.push(deltaX, deltaY, deltaZ, pushingEntity); // Paper - add push source entity param
        """);
        source.insert("before ItemFrame/hurt(DamageSource, float)/call dropItem", """
                        // Paper start - Add PlayerItemFrameChangeEvent
                        if (source.getEntity() instanceof Player player) {
                            var event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE);
                            if (!event.callEvent()) return true; // return true here because you aren't cancelling the damage, just the change
                            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false);
                        }
                        // Paper end - Add PlayerItemFrameChangeEvent
        """);
        //? if >= 1.21.1 {
        source.insert("before ItemFrame/getFramedMapId(ItemStack)",
        //?} else {
        /*source.replace("head ItemFrame/removeFramedMap(ItemStack)", "after ItemFrame/removeFramedMap(ItemStack)/mapid", """
                MapId mapid = this.getFramedMapIdForItem(stack); // Paper - fix MC-252817 (green map markers do not disappear)
        """);
        source.insert("before ItemFrame/getFramedMapId()",
        *///?}
            """
            // Paper start - Fix MC-123848 (spawn item frame drops above block)
            @Nullable
            @Override
            public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(ItemStack stack) {
                return this.spawnAtLocation(stack, getDirection().equals(Direction.DOWN) ? -0.6F : 0.0F);
            }
            // Paper end

        """);
        //? if < 1.21.1 {
        /*source.replace("head ItemFrame/getFramedMapId()/block", "tail ItemFrame/getFramedMapId()", """
                // Paper start
                return this.getFramedMapIdForItem(this.getItem());
            }

            @Nullable
            public MapId getFramedMapIdForItem(ItemStack item) {
                return (MapId) item.get(DataComponents.MAP_ID);
                // Paper end
        """);
        *///?}
        source.replace("after ItemFrame/setItem(ItemStack, boolean, boolean)/call set", "before ItemFrame/setItem(ItemStack, boolean, boolean)/float_literal", """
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
