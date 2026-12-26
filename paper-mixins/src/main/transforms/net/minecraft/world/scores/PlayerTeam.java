package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerTeam implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerTeam/Packed/call forGetter [3/11]", """
                            io.papermc.paper.util.PaperCodecs.lenientCodec("TeamColor", TeamColor.CODEC).forGetter(PlayerTeam.Packed::color), // Paper - better fail on decode
        """);
    }
}
