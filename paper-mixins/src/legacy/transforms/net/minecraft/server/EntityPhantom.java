package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPhantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityPhantom/a(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasUUID("Paper.SpawningEntity")) {
                    this.spawningEntity = nbttagcompound.getUUID("Paper.SpawningEntity");
                }
                // Paper end
        """);
        source.insert("tail EntityPhantom/b(NBTTagCompound)", """
                // Paper start
                if (this.spawningEntity != null) {
                    nbttagcompound.setUUID("Paper.SpawningEntity", this.spawningEntity);
                }
                // Paper end
        """);
        source.insert("before EntityPhantom/b/use PathfinderGoal", """
            // Paper start
            java.util.UUID spawningEntity;

            public java.util.UUID getSpawningEntity() {
                return spawningEntity;
            }
            // Paper end

        """);
        //? if >= 1.15.2 {
        source.replace("EntityPhantom/b/a()/call locY", """
                                return Double.compare(entityhuman1.locY(), entityhuman.locY()); // Paper
        """);
        //?}
        source.replace("EntityPhantom/b/a()/call setGoalTarget",
        //? if >= 1.15.2 {
            """
                                    if (!world.paperConfig.phantomOnlyAttackInsomniacs || IEntitySelector.isInsomniac.test(entityhuman)) // Paper
                                    EntityPhantom.this.setGoalTarget(entityhuman, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit - reason
        """);
        //?} else {
        /*    """
                                    EntityPhantom.this.setGoalTarget(entityhuman, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit - reason
        """);
        *///?}
    }
}
