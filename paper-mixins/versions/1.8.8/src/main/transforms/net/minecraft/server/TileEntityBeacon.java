package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        // PaperSpigot start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Player;
        import org.bukkit.potion.PotionEffect;
        import org.bukkit.potion.PotionEffectType;
        import org.github.paperspigot.event.block.BeaconEffectEvent;
        // PaperSpigot end
        """);
        source.insert("after TileEntityBeacon/n", """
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
        source.insert("after TileEntityBeacon/A()/entityhuman", """
                    // PaperSpigot start
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                    PotionEffect primaryEffect = new PotionEffect(PotionEffectType.getById(this.k), 180, b0, true, true);
                    // PaperSpigot end
        """);
        source.replace("after TileEntityBeacon/A()/type_cast [3/4]", "tail TileEntityBeacon/A()/block [4/6]", """
                        // PaperSpigot start - BeaconEffectEvent
                        BeaconEffectEvent event = new BeaconEffectEvent(block, primaryEffect, (Player) entityhuman.getBukkitEntity(), true);
                        if (CraftEventFactory.callEvent(event).isCancelled()) continue;

                        PotionEffect effect = event.getEffect();
                        entityhuman.addEffect(new MobEffect(effect.getType().getId(), effect.getDuration(), effect.getAmplifier(), effect.isAmbient(), effect.hasParticles()));
                        // PaperSpigot end
        """);
        source.insert("after TileEntityBeacon/A()/assignment [3/4]", """
                        PotionEffect secondaryEffect = new PotionEffect(PotionEffectType.getById(this.l), 180, 0, true, true); // PaperSpigot
        """);
        source.replace("after TileEntityBeacon/A()/type_cast [4/4]", "tail TileEntityBeacon/A()/block [6/6]", """
                            // PaperSpigot start - BeaconEffectEvent
                            BeaconEffectEvent event = new BeaconEffectEvent(block, secondaryEffect, (Player) entityhuman.getBukkitEntity(), false);
                            if (CraftEventFactory.callEvent(event).isCancelled()) continue;

                            PotionEffect effect = event.getEffect();
                            entityhuman.addEffect(new MobEffect(effect.getType().getId(), effect.getDuration(), effect.getAmplifier(), effect.isAmbient(), effect.hasParticles()));
                            // PaperSpigot end
        """);
        source.replace("head TileEntityBeacon/getMaxStackSize()", "tail TileEntityBeacon/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
    }
}
