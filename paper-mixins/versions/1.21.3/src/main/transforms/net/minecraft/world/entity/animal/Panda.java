package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Panda implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Panda/sit(boolean)", """
                if (!new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) return; // Paper - Add EntityToggleSitEvent
        """);
        source.insert("before Panda/afterSneeze()/call jumpFromGround", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("after Panda/afterSneeze()/call jumpFromGround", """
                        } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.insert("before Panda/afterSneeze()/member_reference", """
                        this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Panda/afterSneeze()/member_reference", """
                        this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Panda/mobInteract(Player, InteractionHand)/equal_to", """
                        final ItemStack breedCopy = itemstack.copy(); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Panda/mobInteract(Player, InteractionHand)/call setInLove", """
                        this.setInLove(player, breedCopy); // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("before Panda/mobInteract(Player, InteractionHand)/use worldserver", """
                                    this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Panda/mobInteract(Player, InteractionHand)/use worldserver", """
                                    this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before Panda/PandaSitGoal/stop()/call level", """
                        Panda.this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before Panda/PandaSitGoal/stop()/access EMPTY", """
                        Panda.this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
    }
}
