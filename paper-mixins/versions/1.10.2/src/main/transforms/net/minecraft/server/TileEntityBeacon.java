package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TileEntityBeacon", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.potion.CraftPotionUtil;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.potion.PotionEffect;
        // CraftBukkit end

        // Paper start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Player;
        import org.bukkit.potion.PotionData;
        import org.bukkit.potion.PotionEffect;
        import com.destroystokyo.paper.event.block.BeaconEffectEvent;
        // Paper end

        """);
        source.replace("TileEntityBeacon/k", """
            public int k = -1; // PAIL: private -> public
        """);
        source.replace("after TileEntityBeacon/annotation [1/2]", "after TileEntityBeacon/l", """
            public MobEffectList l; // PAIL: private -> public
        """);
        source.replace("after TileEntityBeacon/annotation [2/2]", "after TileEntityBeacon/m", """
            public MobEffectList m; // PAIL: private -> public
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

            public PotionEffect getPrimaryEffect() {
                return (this.l != null) ? CraftPotionUtil.toBukkit(new MobEffect(this.l, getLevel(), getAmplification(), true, true)) : null;
            }

            public PotionEffect getSecondaryEffect() {
                return (hasSecondaryEffect()) ? CraftPotionUtil.toBukkit(new MobEffect(this.m, getLevel(), getAmplification(), true, true)) : null;
            }
            // CraftBukkit end
        """);
        source.replace("before TileEntityBeacon/E()", "after TileEntityBeacon/E()/d0", """
            // CraftBukkit start - split into components
            private byte getAmplification() {
                {
        """);
        source.insert("before TileEntityBeacon/E()/i", """
                    return b0;
                }
            }

            private int getLevel() {
                {
        """);
        source.insert("after TileEntityBeacon/E()/i", """
                    return i;
                }
            }

            public List getHumansInRange() {
                {
                    double d0 = (double) (this.k * 10 + 10);

        """);
        source.insert("after TileEntityBeacon/E()/list", """

                    return list;
                }
            }

            private void applyEffect(List list, MobEffectList effects, int i, int b0) {
                // Paper - BeaconEffectEvent
                applyEffect(list, effects, i, b0, true);
            }

            private void applyEffect(List list, MobEffectList effects, int i, int b0, boolean isPrimary) {
                // Paper - BeaconEffectEvent
                {
        """);
        source.insert("before TileEntityBeacon/E()/block [4/6]", """
                    // Paper start - BeaconEffectEvent
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                    PotionEffect effect = CraftPotionUtil.toBukkit(new MobEffect(effects, i, b0, true, true));
                    // Paper end

        """);
        source.replace("after TileEntityBeacon/E()/type_cast [3/4]", "tail TileEntityBeacon/E()/block [4/6]", """
                        // Paper start - BeaconEffectEvent
                        BeaconEffectEvent event = new BeaconEffectEvent(block, effect, (Player) entityhuman.getBukkitEntity(), isPrimary);
                        if (CraftEventFactory.callEvent(event).isCancelled()) continue;
                        PotionEffect eventEffect = event.getEffect();
                        entityhuman.getBukkitEntity().addPotionEffect(eventEffect, true);
                        // Paper end
                    }
                }
            }

            private boolean hasSecondaryEffect() {
                {
                    if (this.k >= 4 && this.l != this.m && this.m != null) {
                        return true;
        """);
        source.replace("before TileEntityBeacon/E()/if [3/3]", "after TileEntityBeacon/E()/assignment [3/4]", """
                    return false;
                }
            }
        """);
        source.replace("before TileEntityBeacon/E()/block [6/6]", "tail TileEntityBeacon/E()/block [5/6]", """
            private void E() {
                if (this.j && this.k > 0 && !this.world.isClientSide && this.l != null) {
                    byte b0 = getAmplification();

                    int i = getLevel();
                    List list = getHumansInRange();

                    applyEffect(list, this.l, i, b0, true); // Paper - BeaconEffectEvent

                    if (hasSecondaryEffect()) {
                        applyEffect(list, this.m, i, 0, false); // Paper - BeaconEffectEvent
        """);
        source.insert("after TileEntityBeacon/E()", """
            // CraftBukkit end
        """);
    }
}
