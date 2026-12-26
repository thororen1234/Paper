package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Panda implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Panda/sit(boolean)", """
                if (!new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) return; // Paper - Add EntityToggleSitEvent
        """);
        source.insert("after Panda/afterSneeze()/call isBaby", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("after Panda/afterSneeze()/call jumpFromGround", """
                        } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.insert(
            //? if >= 1.20.6 {
            "before Panda/afterSneeze()/block [5/5]",
            //?} else {
            /*"after Panda/afterSneeze()/equal_to",
            *///?}
            """
                    this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert(
            //? if >= 1.20.6 {
            "tail Panda/afterSneeze()/block [4/5]",
            //?} else {
            /*"after Panda/afterSneeze()/call spawnAtLocation",
            *///?}
            """
                    this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Panda/mobInteract(Player, InteractionHand)/equal_to", """
                        final ItemStack breedCopy = itemstack.copy(); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Panda/mobInteract(Player, InteractionHand)/call setInLove", """
                        this.setInLove(player, breedCopy); // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("after Panda/mobInteract(Player, InteractionHand)/call isEmpty", """
                            this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Panda/mobInteract(Player, InteractionHand)/call spawnAtLocation", """
                            this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Panda/PandaSitGoal/stop()/call isEmpty", """
                        Panda.this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before Panda/PandaSitGoal/stop()/call setItemSlot", """
                        Panda.this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
    }
}
