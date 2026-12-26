package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.1 {
            "after DamageSource/poison", "after DamageSource/customCausingEntityDamager",
            //?} else {
            /*"after DamageSource/poison", "after DamageSource/null_literal",
            *///?}
            """
            @Nullable
            private Entity customEventDamager = null; // This field is a helper for when causing entity damage is not set by vanilla // Paper - fix DamageSource API
        """);
        source.replace("before DamageSource/getDamager()", "tail DamageSource/getDamager()", """
            // Paper start - fix DamageSource API
            @Nullable
            public Entity getCustomEventDamager() {
                return (this.customEventDamager != null) ? this.customEventDamager : this.directEntity;
        """);
        source.replace(
            //? if >= 1.21.1 {
            "before DamageSource/getCausingDamager()", "tail DamageSource/customEntityDamager(Entity)/block [2/2]",
            //?} else {
            /*"before DamageSource/customEntityDamager(Entity)", "tail DamageSource/customEntityDamager(Entity)/block [2/2]",
            *///?}
            """
            public DamageSource customEventDamager(Entity entity) {
                if (this.directEntity != null) {
                    throw new IllegalStateException("Cannot set custom event damager when direct entity is already set (report a bug to Paper)");
        """);
        source.replace(
            //? if >= 1.21.1 {
            "before DamageSource/customEntityDamager(Entity)/assignment", "after DamageSource/customCausingEntityDamager(Entity)/assignment",
            //?} else {
            /*"DamageSource/customEntityDamager(Entity)/assignment",
            *///?}
            """
                damageSource.customEventDamager = entity;
                // Paper end - fix DamageSource API
        """);
        source.insert("tail DamageSource", """

            // Paper start - add critical damage API
            private boolean critical;
            public boolean isCritical() {
                return this.critical;
            }
            public DamageSource critical() {
                return this.critical(true);
            }
            public DamageSource critical(boolean critical) {
                this.critical = critical;
                return this;
            }
            // Paper end - add critical damage API
        """);
    }
}
