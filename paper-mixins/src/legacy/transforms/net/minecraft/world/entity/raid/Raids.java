package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Raids/createOrExtendRaid(ServerPlayer)/type_cast [4/5]", "tail Raids/createOrExtendRaid(ServerPlayer)/block [13/17]", """
                            this.level.broadcastEntityEvent(player, net.minecraft.world.entity.EntityEvent.BAD_OMEN_TRIGGERED /* (byte) 43 */); // Paper - Fix MC-253884
        """);
        source.replace("after Raids/createOrExtendRaid(ServerPlayer)/call absorbBadOmen", "before Raids/createOrExtendRaid(ServerPlayer)/call hasFirstWaveSpawned", """
                            this.level.broadcastEntityEvent(player, net.minecraft.world.entity.EntityEvent.BAD_OMEN_TRIGGERED /* (byte) 43 */); // Paper - Fix MC-253884
        """);
    }
}
