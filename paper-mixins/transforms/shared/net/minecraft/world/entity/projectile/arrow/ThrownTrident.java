package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.arrow;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownTrident implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrownTrident/defineSynchedData(SynchedEntityData.Builder)", """
            // Paper start - Allow trident custom damage
            {
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE);
            }
            // Paper end - Allow trident custom damage

        """);
        source.replace("ThrownTrident/tick()/call discard [1/2]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ThrownTrident/tick()/call discard [2/2]", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ThrownTrident/findHitEntity(Vec3, Vec3)", """
            // Paper start
            public void setFoil(boolean foil) {
                this.entityData.set(ThrownTrident.ID_FOIL, foil);
            }

            public int getLoyalty() {
                return this.entityData.get(ThrownTrident.ID_LOYALTY);
            }

            public void setLoyalty(byte loyalty) {
                this.entityData.set(ThrownTrident.ID_LOYALTY, loyalty);
            }
            // Paper end

        """);
        source.replace("ThrownTrident/onHitEntity(EntityHitResult)/dmg", "        float dmg = (float) this.baseDamage; // Paper - Allow trident custom damage\n");
        source.replace("before ThrownTrident/tryPickup(Player)/player", "after ThrownTrident/tryPickup(Player)/call add", """
            protected boolean tryPickup(final Player player, final ItemStack pickupItem) { // Paper - pass custom pickup item
                return super.tryPickup(player, pickupItem) || this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(pickupItem); // Paper - pass custom pickup item
        """);
    }
}
