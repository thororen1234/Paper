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
        source.insert("after TileEntityBeacon/containerProperties", """
            // CraftBukkit start - add fields and methods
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
        source.replace("before TileEntityBeacon/applyEffects()/if [3/3]", "tail TileEntityBeacon/applyEffects()/block [2/6]", """
                    return false;
        """);
        source.insert("after TileEntityBeacon/applyEffects()", """

            private void applyEffects() {
                if (!this.world.isClientSide && this.primaryEffect != null) {
                    double d0 = (double) (this.levels * 10 + 10);
                    byte b0 = getAmplification();

                    int i = getLevel();
                    List list = getHumansInRange();

                    applyEffect(list, this.primaryEffect, i, b0, true); // Paper - BeaconEffectEvent

                    if (hasSecondaryEffect()) {
                        applyEffect(list, this.secondaryEffect, i, 0, false); // Paper - BeaconEffectEvent
                    }
                }

            }
            // CraftBukkit end
        """);
        source.replace("after TileEntityBeacon/load(NBTTagCompound)/call load", "before TileEntityBeacon/load(NBTTagCompound)/if",
        //? if >= 1.15.2 {
            """
                // CraftBukkit start - persist manually set non-default beacon effects (SPIGOT-3598)
                this.primaryEffect = MobEffectList.fromId(nbttagcompound.getInt("Primary"));
                this.secondaryEffect = MobEffectList.fromId(nbttagcompound.getInt("Secondary"));
                this.levels = nbttagcompound.getInt("Levels"); // SPIGOT-5053, use where available
                // CraftBukkit end
        """);
        //?} else {
        /*    """
                // Craftbukkit start - persist manually set non-default beacon effects (SPIGOT-3598)
                this.primaryEffect = MobEffectList.fromId(nbttagcompound.getInt("Primary"));
                this.secondaryEffect = MobEffectList.fromId(nbttagcompound.getInt("Secondary"));
                this.levels = nbttagcompound.getInt("Levels"); // SPIGOT-5053, use where available
                // Craftbukkit end
        """);
        *///?}
    }
}
