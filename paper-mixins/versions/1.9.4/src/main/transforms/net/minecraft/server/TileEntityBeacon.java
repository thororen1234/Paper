package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        // Paper start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.potion.CraftPotionUtil;
        import org.bukkit.entity.Player;
        import org.bukkit.potion.PotionData;
        import org.bukkit.potion.PotionEffect;
        import com.destroystokyo.paper.event.block.BeaconEffectEvent;
        // Paper end
        """);
        source.insert("after TileEntityBeacon/o", """
            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public ItemStack[] getContents() {
                return new ItemStack[] { this.inventorySlot };
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.insert("before TileEntityBeacon/E()/block [4/6]", """
                    // Paper start
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                    PotionEffect primaryEffect = CraftPotionUtil.toBukkit(new MobEffect(this.l, i, b0, true, true));
                    // Paper end

        """);
        source.replace("after TileEntityBeacon/E()/type_cast [3/4]", "tail TileEntityBeacon/E()/block [4/6]", """
                        // Paper start - BeaconEffectEvent
                        BeaconEffectEvent event = new BeaconEffectEvent(block, primaryEffect, (Player) entityhuman.getBukkitEntity(), true);
                        if (CraftEventFactory.callEvent(event).isCancelled()) continue;
                        PotionEffect effect = event.getEffect();
                        entityhuman.getBukkitEntity().addPotionEffect(effect, true);
                        // Paper end
        """);
        source.insert("after TileEntityBeacon/E()/assignment [3/4]", """
                        PotionEffect secondaryEffect = org.bukkit.craftbukkit.potion.CraftPotionUtil.toBukkit(new MobEffect(this.m, i, 0, true, true)); // Paper
        """);
        source.replace("after TileEntityBeacon/E()/type_cast [4/4]", "tail TileEntityBeacon/E()/block [6/6]", """
                            // Paper start - BeaconEffectEvent
                            BeaconEffectEvent event = new BeaconEffectEvent(block, secondaryEffect, (Player) entityhuman.getBukkitEntity(), false);
                            if (CraftEventFactory.callEvent(event).isCancelled()) continue;
                            PotionEffect effect = event.getEffect();
                            entityhuman.getBukkitEntity().addPotionEffect(effect, true);
                            // Paper end
        """);
    }
}
