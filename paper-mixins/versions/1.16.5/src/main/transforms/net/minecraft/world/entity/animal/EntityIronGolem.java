package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityIronGolem/C(Entity)/equal_to", "after EntityIronGolem/C(Entity)/type_cast", """
                    this.setGoalTarget((EntityLiving) entity, org.bukkit.event.entity.EntityTargetLivingEntityEvent.TargetReason.COLLISION, true); // CraftBukkit - set reason
        """);
        source.replace("EntityIronGolem/a(IWorldReader)/use iblockdata", """
                if (!iblockdata.a((IBlockAccess) iworldreader, blockposition1, (Entity) this) && !world.paperConfig.ironGolemsCanSpawnInAir) { // Paper
        """);
    }
}
