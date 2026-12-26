package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Cat/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/if", "after Cat/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/call isValid", """
                if (worldserver.structureManager().getStructureWithPieceAt(this.blockPosition(), StructureTags.CATS_SPAWN_AS_BLACK, world).isValid()) { // Paper - fix deadlock
        """);
        source.replace("Cat/mobInteract(Player, InteractionHand)/call heal", """
                                    this.heal((float) item.getFoodProperties().getNutrition(), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper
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
