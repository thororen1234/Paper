package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EggItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EggItem/use(Level, Player, InteractionHand)/call getXRot", "before EggItem/use(Level, Player, InteractionHand)/instance_of", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entityegg.getBukkitEntity());
                    if (event.callEvent() && world.addFreshEntity(entityegg)) {
                        if (event.shouldConsume() && !user.getAbilities().instabuild) {
                            itemstack.shrink(1);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }

                        world.playSound((Player) null, user.getX(), user.getY(), user.getZ(), net.minecraft.sounds.SoundEvents.EGG_THROW, net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 0.4F / (net.minecraft.world.entity.Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
                        user.awardStat(Stats.ITEM_USED.get(this));
                    } else {
        """);
        source.replace("after EggItem/use(Level, Player, InteractionHand)/if [2/4]", "tail EggItem/use(Level, Player, InteractionHand)/block [2/5]", """
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.insert("before EggItem/use(Level, Player, InteractionHand)/call get", """
                /* // Paper start - PlayerLaunchProjectileEvent; moved up
        """);
        source.insert("after EggItem/use(Level, Player, InteractionHand)/if [4/4]", """
                */ // Paper end - PlayerLaunchProjectileEvent
        """);
    }
}
