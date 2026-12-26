package io.papermc.paper.transforms.net.minecraft.world.entity.animal.equine;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Llama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Llama/caravanTail", "    public @Nullable Llama caravanTail; // Paper - public\n");
        source.insert("after Llama/<init>(EntityType<? extends Llama>, Level)/call getNavigation", """
                this.maxDomestication = 30; // Paper - Missing entity API; configure max temper instead of a hardcoded value
        """);
        source.replace("Llama/setStrength(int)/strength", "    public void setStrength(final int strength) { // Paper - public\n");
        source.replace("Llama/handleEating(Player, ItemStack)/call setInLove", """
                        this.setInLove(player, itemStack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        if (source.version().equals("26.3")) {
            source.replace("Llama/handleEating(Player, ItemStack)/call heal", """
                        this.heal(heal, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
            """);
        } else {
            source.replace("Llama/handleEating(Player, ItemStack)/call healNaturally", """
                        this.healNaturally(heal, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
            """);
        }
        source.replace("Llama/getMaxTemper()/return", "        return super.getMaxTemper(); // Paper - Missing entity API; delegate to parent\n");
    }
}
