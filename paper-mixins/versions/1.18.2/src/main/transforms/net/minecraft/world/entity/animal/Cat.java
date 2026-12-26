package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Cat/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/call isValid", """
                        return worldserver1.structureFeatureManager().getStructureWithPieceAt(this.blockPosition(), structurefeature, world).isValid(); // Paper - fix deadlock
        """);
        source.insert("after Cat/mobInteract(Player, InteractionHand)/not_equal_to", """
                                // Paper start
                                final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) enumcolor.getId()), ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity());
                                if (!event.callEvent()) {
                                    return InteractionResult.FAIL;
                                }
                                enumcolor = DyeColor.byId(event.getColor().getWoolData());
                                // Paper end
        """);
    }
}
