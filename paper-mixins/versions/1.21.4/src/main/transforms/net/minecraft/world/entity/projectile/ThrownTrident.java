package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownTrident implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ThrownTrident/<init>(EntityType<? extends ThrownTrident>, Level)", """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
        """);
        source.insert("before ThrownTrident/<init>(Level, LivingEntity, ItemStack)/use ID_LOYALTY", """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
        """);
        source.insert("before ThrownTrident/<init>(Level, double, double, double, ItemStack)/use ID_LOYALTY", """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
        """);
        source.replace("before ThrownTrident/tick()/use this [9/18]", "tail ThrownTrident/tick()/block [4/8]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("after ThrownTrident/tick()/less_than", "before ThrownTrident/tick()/return", """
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
        source.replace("ThrownTrident/onHitEntity(EntityHitResult)/f", """
                float f = (float) this.getBaseDamage(); // Paper - Allow trident custom damage
        """);
    }
}
