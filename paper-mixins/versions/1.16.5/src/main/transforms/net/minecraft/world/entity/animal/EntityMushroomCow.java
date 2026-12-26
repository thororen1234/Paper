package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use org", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end
        """);
        source.insert("before EntityMushroomCow/b(EntityHuman, EnumHand)/call shear", """
                    // CraftBukkit start
                    if (!CraftEventFactory.handlePlayerShearEntityEvent(entityhuman, this, itemstack, enumhand)) {
                        return EnumInteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityMushroomCow/shear(SoundCategory)/call die", """
                    // this.die(); // CraftBukkit - moved down
        """);
        source.replace("after EntityMushroomCow/shear(SoundCategory)/call isInvulnerable", "after EntityMushroomCow/shear(SoundCategory)/call addEntity [1/2]", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entitycow, EntityTransformEvent.TransformReason.SHEARED).isCancelled()) {
                        return;
                    }
                    this.world.addEntity(entitycow, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHEARED);

                    this.die(); // CraftBukkit - from above
                    // CraftBukkit end
        """);
    }
}
