package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundInteractPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerboundInteractPacket/InteractionAction", """
            // Paper start - PlayerUseUnknownEntityEvent
            public int getEntityId() {
                return this.entityId;
            }

            public boolean isAttack() {
                return this.action.getType() == ActionType.ATTACK;
            }
            // Paper end - PlayerUseUnknownEntityEvent
        """);
    }
}
