package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFishingRod implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.player.PlayerFishEvent; // CraftBukkit
        """);
        source.replace("before ItemFishingRod/a(World, EntityHuman, EnumHand)/access L", "before ItemFishingRod/a(World, EntityHuman, EnumHand)/logical_complement", """
                    // world.a((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.L, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemFishingRod.j.nextFloat() * 0.4F + 0.8F)); // CraftBukkit - moved down
        """);
        source.insert("after ItemFishingRod/a(World, EntityHuman, EnumHand)/if [4/4]", """

                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), null, (org.bukkit.entity.Fish) entityfishinghook.getBukkitEntity(), PlayerFishEvent.State.FISHING);
                        world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            entityhuman.hookedFish = null;
                            return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                        }
                        world.a((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.L, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemFishingRod.j.nextFloat() * 0.4F + 0.8F));
                        // CraftBukkit end
        """);
    }
}
