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
        source.replace("after ItemFrame/setItem(ItemStack, boolean, boolean)/call set", "before ItemFrame/setItem(ItemStack, boolean, boolean)/float_literal", """
                if (!itemstack.isEmpty() && flag && playSound) { // CraftBukkit // Paper - only play sound when update flag is set
        """);
        source.replace("after ItemFrame/interact(Player, InteractionHand)/if [4/6]", "after ItemFrame/interact(Player, InteractionHand)/call setItem", """
                            // Paper start - call PlayerItemFrameChangeEvent
                            var event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), itemstack.asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.PLACE);
                            if (!event.callEvent()) return InteractionResult.FAIL;
                            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()));
                            // this.setItem(itemstack);
                            // Paper end
        """);
        source.insert("before ItemFrame/interact(Player, InteractionHand)/float_literal", """
                        // Paper start - call PlayerItemFrameChangeEvent
                        var event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.ItemFrame) this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.ROTATE);
                        if (!event.callEvent()) return InteractionResult.FAIL;
                        setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false, false);
                        // Paper end
        """);
    }
}
