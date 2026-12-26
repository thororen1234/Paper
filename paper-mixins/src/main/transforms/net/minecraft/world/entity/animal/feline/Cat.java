package io.papermc.paper.transforms.net.minecraft.world.entity.animal.feline;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Cat/mobInteract(Player, InteractionHand)/call getCollarColor", """
                                // Paper start - Add EntityDyeEvent and CollarColorable interface
                                final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) color.getId()), ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity());
                                if (!event.callEvent()) return InteractionResult.FAIL;
                                color = DyeColor.byId(event.getColor().getWoolData());
                                // Paper end - Add EntityDyeEvent and CollarColorable interface
        """);
        source.replace("Cat/tryToTame(Player)/call nextInt", """
                if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit
        """);
        source.replace("before Cat/CatRelaxOnOwnerGoal/giveMorningGift()/call addFreshEntity", "after Cat/CatRelaxOnOwnerGoal/giveMorningGift()/use ItemEntity", """
                            // CraftBukkit start
                            (level, itemStack) -> {
                                final ItemEntity item = new ItemEntity(
        """);
        source.replace("after Cat/CatRelaxOnOwnerGoal/giveMorningGift()/use itemStack", "after Cat/CatRelaxOnOwnerGoal/giveMorningGift()/call addFreshEntity", """
                                );
                                org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.cat.getBukkitEntity(), (org.bukkit.entity.Item) item.getBukkitEntity());
                                if (!event.callEvent()) return;
                                level.addFreshEntity(item);
                            }
                            // CraftBukkit end
        """);
        source.replace("Cat/CatTemptGoal/annotation", "        private @Nullable LivingEntity selectedPlayer; // CraftBukkit\n");
    }
}
