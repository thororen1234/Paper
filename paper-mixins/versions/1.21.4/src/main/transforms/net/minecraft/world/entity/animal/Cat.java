package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Cat/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/if", "after Cat/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/use level1", """
                if (level1.structureManager().getStructureWithPieceAt(this.blockPosition(), StructureTags.CATS_SPAWN_AS_BLACK, level).isValid()) { // Paper - Fix swamp hut cat generation deadlock
        """);
        source.insert("after Cat/mobInteract(Player, InteractionHand)/call getCollarColor", """
                                // Paper start - Add EntityDyeEvent and CollarColorable interface
                                final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) dyeColor.getId()), ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity());
                                if (!event.callEvent()) return InteractionResult.FAIL;
                                dyeColor = DyeColor.byId(event.getColor().getWoolData());
                                // Paper end - Add EntityDyeEvent and CollarColorable interface
        """);
        source.replace("Cat/mobInteract(Player, InteractionHand)/call heal", """
                                this.heal(foodProperties != null ? foodProperties.nutrition() : 1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
        """);
        source.replace("head Cat/tryToTame(Player)", "after Cat/tryToTame(Player)/equal_to", """
                if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit
        """);
        source.replace("before Cat/CatRelaxOnOwnerGoal/giveMorningGift()/itemStack", "after Cat/CatRelaxOnOwnerGoal/giveMorningGift()/use ItemEntity", """
                            (serverLevel, itemStack) -> {
                                // CraftBukkit start
                                ItemEntity item = new ItemEntity(
        """);
        source.replace("after Cat/CatRelaxOnOwnerGoal/giveMorningGift()/use itemStack", "after Cat/CatRelaxOnOwnerGoal/giveMorningGift()/lambda_expression", """
                                );
                                org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.cat.getBukkitEntity(), (org.bukkit.entity.Item) item.getBukkitEntity());
                                if (!event.callEvent()) return;
                                serverLevel.addFreshEntity(item);
                                // CraftBukkit end
                            }
        """);
        source.replace("Cat/CatTemptGoal/use Player", """
                private LivingEntity selectedPlayer; // CraftBukkit
        """);
    }
}
