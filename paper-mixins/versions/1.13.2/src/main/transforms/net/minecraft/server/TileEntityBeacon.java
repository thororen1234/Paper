package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.potion.CraftPotionUtil;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.potion.PotionEffect;
        // CraftBukkit end

        // Paper start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Player;
        import com.destroystokyo.paper.event.block.BeaconEffectEvent;
        // Paper end
        """);
        source.insert("after TileEntityBeacon/o", """
            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                return Arrays.asList(this.inventorySlot);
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
                return (this.primaryEffect != null) ? CraftPotionUtil.toBukkit(new MobEffect(this.primaryEffect, getLevel(), getAmplification(), true, true)) : null;
            }

            public PotionEffect getSecondaryEffect() {
                return (hasSecondaryEffect()) ? CraftPotionUtil.toBukkit(new MobEffect(this.secondaryEffect, getLevel(), getAmplification(), true, true)) : null;
            }
            // CraftBukkit end
        """);
        source.replace("before TileEntityBeacon/applyEffects()", "after TileEntityBeacon/applyEffects()/d0", """
            // CraftBukkit start - split into components
            private byte getAmplification() {
                {
        """);
        source.insert("before TileEntityBeacon/applyEffects()/i", """
                    return b0;
                }
            }

            private int getLevel() {
                {
        """);
        source.insert("after TileEntityBeacon/applyEffects()/i", """
                    return i;
                }
            }

            public List getHumansInRange() {
                {
                    double d0 = (double) (this.levels * 10 + 10);

        """);
        source.insert("after TileEntityBeacon/applyEffects()/list", """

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
        source.insert("before TileEntityBeacon/applyEffects()/block [4/6]", """
                    // Paper start - BeaconEffectEvent
                    org.bukkit.block.Block block = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                    PotionEffect effect = CraftPotionUtil.toBukkit(new MobEffect(effects, i, b0, true, true));
                    // Paper end

        """);
        source.replace("after TileEntityBeacon/applyEffects()/type_cast [3/4]", "tail TileEntityBeacon/applyEffects()/block [4/6]", """

                        // Paper start - BeaconEffectEvent
                        BeaconEffectEvent event = new BeaconEffectEvent(block, effect, (Player) entityhuman.getBukkitEntity(), isPrimary);
                        if (CraftEventFactory.callEvent(event).isCancelled()) continue;
                        PotionEffect eventEffect = event.getEffect();
                        entityhuman.addEffect(new MobEffect(MobEffectList.fromId(eventEffect.getType().getId()), eventEffect.getDuration(), eventEffect.getAmplifier(), true, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.BEACON);
                        // Paper end
                    }
                }
            }

            private boolean hasSecondaryEffect() {
                {
                    if (this.levels >= 4 && this.primaryEffect != this.secondaryEffect && this.secondaryEffect != null) {
                        return true;
        """);
        source.replace("before TileEntityBeacon/applyEffects()/if [3/3]", "after TileEntityBeacon/applyEffects()/assignment [3/4]", """
                    return false;
                }
            }
        """);
        source.replace("before TileEntityBeacon/applyEffects()/block [6/6]", "tail TileEntityBeacon/applyEffects()/block [5/6]", """
            private void applyEffects() {
                if (this.i && this.levels > 0 && !this.world.isClientSide && this.primaryEffect != null) {
                    byte b0 = getAmplification();

                    int i = getLevel();
                    List list = getHumansInRange();

                    applyEffect(list, this.primaryEffect, i, b0, true); // Paper - BeaconEffectEvent

                    if (hasSecondaryEffect()) {
                        applyEffect(list, this.secondaryEffect, i, 0, false); // Paper - BeaconEffectEvent
        """);
        source.insert("after TileEntityBeacon/applyEffects()", """
            // CraftBukkit end
        """);
        source.replace("after TileEntityBeacon/load(NBTTagCompound)/call load", "before TileEntityBeacon/load(NBTTagCompound)/access levels", """
                // Craftbukkit start - persist manually set non-default beacon effects (SPIGOT-3598)
                this.primaryEffect = MobEffectList.fromId(nbttagcompound.getInt("Primary"));
                this.secondaryEffect = MobEffectList.fromId(nbttagcompound.getInt("Secondary"));
                // Craftbukkit end
        """);
    }
}
