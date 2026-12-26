package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Creeper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.19.4 {
        source.replace("Creeper/readAdditionalSaveData(CompoundTag)/call ignite", """
                    this.entityData.set(Creeper.DATA_IS_IGNITED, true); // Paper - set directly to avoid firing event
        """);
        //?}
        source.insert("after Creeper/explodeCreeper()/int_literal", """
                        this.entityData.set(DATA_IS_IGNITED, Boolean.valueOf(false)); // Paper
        """);
        source.replace("before Creeper/spawnLingeringCloud()/if", "before Creeper/spawnLingeringCloud()/call getX",
        //? if >= 1.19.4 {
            """
                if (!collection.isEmpty() && !level.paperConfig().entities.behavior.disableCreeperLingeringEffect) { // Paper
        """);
        //?} else {
        /*    """
                if (!collection.isEmpty() && !level.paperConfig.disableCreeperLingeringEffect) { // Paper
        """);
        *///?}
        source.replace("head Creeper/ignite()", "tail Creeper/ignite()", """
                // Paper start
                setIgnited(true);
            }

            public void setIgnited(boolean ignited) {
                if (isIgnited() != ignited) {
                    com.destroystokyo.paper.event.entity.CreeperIgniteEvent event = new com.destroystokyo.paper.event.entity.CreeperIgniteEvent((org.bukkit.entity.Creeper) getBukkitEntity(), ignited);
                    if (event.callEvent()) {
                        this.entityData.set(Creeper.DATA_IS_IGNITED, event.isIgnited());
                    }
                }
                // Paper end
        """);
    }
}
