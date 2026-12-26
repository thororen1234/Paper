package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Animal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Animal/mobInteract(Player, InteractionHand)/equal_to", """
                        final ItemStack breedCopy = itemstack.copy(); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Animal/mobInteract(Player, InteractionHand)/call setInLove", """
                        this.setInLove(player, breedCopy); // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("before Animal/setInLove(Player)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("head Animal/setInLove(Player)", """
                // Paper start - Fix EntityBreedEvent copying
                this.setInLove(player, null);
            }
            public void setInLove(@Nullable Player player, @Nullable ItemStack breedItemCopy) {
                if (breedItemCopy != null) this.breedItem = breedItemCopy;
                // Paper end - Fix EntityBreedEvent copying
        """);
        source.insert("before Animal/setInLove(Player)/return", """
                    this.breedItem = null; // Paper - Fix EntityBreedEvent copying; clear if cancelled
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Animal/setInLove(Player)/access breedItem",
            //?} else {
            /*"Animal/setInLove(Player)/call getSelected",
            *///?}
            """
                // Paper - Fix EntityBreedEvent copying; set breed item in better place
        """);
        source.replace("Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob, int)/call or", """
                // Paper start
                ServerPlayer entityplayer = this.getLoveCause();
                if (entityplayer == null) entityplayer = entityanimal.getLoveCause();
                if (entityplayer != null) {
                    // Paper end
        """);
        source.replace("after Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob, int)/call trigger", "after Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob, int)/call ifPresent", """
                } // Paper
        """);
        source.replace("Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob, int)/call getX", """
                        worldserver.addFreshEntity(new ExperienceOrb(worldserver, this.getX(), this.getY(), this.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityageable)); // Paper
        """);
    }
}
