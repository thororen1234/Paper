package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownTrident implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ThrownTrident/<init>(EntityType<? extends ThrownTrident>, Level)", """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
        """);
        //? if >= 1.21.3 {
        source.insert("before ThrownTrident/<init>(Level, LivingEntity, ItemStack)/access ID_LOYALTY", """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
        """);
        source.insert("before ThrownTrident/<init>(Level, double, double, double, ItemStack)/access ID_LOYALTY",
        //?} else if >= 1.21.1 {
        /*source.insert("after ThrownTrident/<init>(Level, LivingEntity, ItemStack)/type_cast", """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
        """);
        source.insert("after ThrownTrident/<init>(Level, double, double, double, ItemStack)/call super",
        *///?} else {
        /*source.insert("after ThrownTrident/<init>(Level, LivingEntity, ItemStack)/call super",
        *///?}
            """
                this.setBaseDamage(net.minecraft.world.item.TridentItem.BASE_DAMAGE); // Paper - Allow trident custom damage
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
