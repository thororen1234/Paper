package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySnowman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.replace("after EntitySnowman/movementTick()/greater_than", "after EntitySnowman/movementTick()/access BURN", """
                        this.damageEntity(CraftEventFactory.MELTING, 1.0F); // CraftBukkit - DamageSource.BURN -> CraftEventFactory.MELTING
        """);
        source.replace("after EntitySnowman/movementTick()/call isAir", "after EntitySnowman/movementTick()/call setTypeUpdate", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this.world, blockposition, iblockdata, this); // CraftBukkit
        """);
        source.insert("after EntitySnowman/a(EntityHuman, EnumHand)/logical_complement", """
                        // CraftBukkit start
                        if (!CraftEventFactory.handlePlayerShearEntityEvent(entityhuman, this, itemstack, enumhand)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
    }
}
