package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import io.papermc.paper.event.player.PlayerItemFrameChangeEvent; // Paper
        """);
        source.insert("before ItemFrame/hurt(DamageSource, float)/call dropItem", """
                        // Paper start - call PlayerItemFrameChangeEvent
                        if (source.getEntity() instanceof Player player) {
                            var event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE);
                            if (!event.callEvent()) return true; // return true here because you aren't cancelling the damage, just the change
                            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false);
                        }
                        // Paper end
        """);
        source.replace("head ItemFrame/removeFramedMap(ItemStack)", "after ItemFrame/removeFramedMap(ItemStack)/i", """
                // Paper start - fix MC-252817 (green map markers do not disappear)
                this.getFramedMapIdFromItem(itemstack).ifPresent((i) -> {
                    // Paper end
        """);
        source.insert("after ItemFrame/getFramedMapId()/itemstack", """
                // Paper start - fix MC-252817 (green map markers do not disappear)
                return this.getFramedMapIdFromItem(itemstack);
            }
        """);
        source.insert("before ItemFrame/getFramedMapId()/call is", """
            public OptionalInt getFramedMapIdFromItem(ItemStack itemstack) {
                // Paper end
        """);
        source.replace("after ItemFrame/setItem(ItemStack, boolean, boolean)/call set", "before ItemFrame/setItem(ItemStack, boolean, boolean)/float_literal", """
                if (!itemstack.isEmpty() && flag && playSound) { // CraftBukkit // Paper - only play sound when update flag is set
        """);
        source.replace("ItemFrame/interact(Player, InteractionHand)/call setItem", """
                            // Paper start - call PlayerItemFrameChangeEvent
                            PlayerItemFrameChangeEvent event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), itemstack.asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.PLACE);
                            if (!event.callEvent()) {
                                return InteractionResult.FAIL;
                            }
                            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()));
                            // Paper end
        """);
        source.insert("before ItemFrame/interact(Player, InteractionHand)/float_literal", """
                        // Paper start - call PlayerItemFrameChangeEvent
                        PlayerItemFrameChangeEvent event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.ROTATE);
                        if (!event.callEvent()) {
                            return InteractionResult.FAIL;
                        }
                        setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false, false);
                        // Paper end
        """);
    }
}
