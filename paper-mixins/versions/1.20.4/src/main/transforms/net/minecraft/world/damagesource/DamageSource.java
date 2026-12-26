package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DamageSource/damageSourcePosition", """
            public org.bukkit.block.BlockState explodedBlockState; // Paper - add exploded state
        """);
        source.replace("after DamageSource/poison", "after DamageSource/null_literal", """
            @Nullable
            private Entity customEventDamager = null; // This field is a helper for when causing entity damage is not set by vanilla // Paper - fix DamageSource API
        """);
        source.replace("before DamageSource/getCausingEntity()", "tail DamageSource/getCausingEntity()", """
            // Paper start - fix DamageSource API
            public @Nullable Entity getCustomEventDamager() {
                return (this.customEventDamager != null) ? this.customEventDamager : this.directEntity;
        """);
        source.replace("before DamageSource/customCausingEntity(Entity)", "head DamageSource/customCausingEntity(Entity)", """
            public DamageSource customEventDamager(Entity entity) {
                if (this.directEntity != null) {
                    throw new IllegalStateException("Cannot set a custom event damager entity when a direct entity is already set (report as a bug to Paper)");
                }
        """);
        source.replace("before DamageSource/customCausingEntity(Entity)/assignment", "before DamageSource/customCausingEntity(Entity)/return", """
                damageSource.customEventDamager = entity;
                // Paper end - fix DamageSource API
        """);
        source.insert("after DamageSource/cloneInstance()/damageSource", """
                damageSource.explodedBlockState = this.explodedBlockState; // Paper - Include explodedBlockState when clone this instance of DamageSource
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
