package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Llama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Llama/annotation [2/2]", "after Llama/caravanTail", """
            public Llama caravanTail; // Paper
        """);
        source.insert("tail Llama/<init>(EntityType<? extends Llama>, Level)", """
                this.maxDomestication = 30; // Paper - Missing entity API; configure max temper instead of a hardcoded value
        """);
        source.replace("Llama/handleEating(Player, ItemStack)/call setInLove", """
                        this.setInLove(player, item.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Llama/handleEating(Player, ItemStack)/call heal", """
                    this.heal(f, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
        """);
        source.replace("head Llama/getMaxTemper()/block", "tail Llama/getMaxTemper()", """
                return super.getMaxTemper(); // Paper - Missing entity API; delegate to parent
        """);
    }
}
