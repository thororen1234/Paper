package io.papermc.paper.transforms.net.minecraft.world.level.gamerules;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRule implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after GameRule/<init>(GameRuleCategory, GameRuleType, ArgumentType<T>, GameRules.VisitorCaller<T>, Codec<T>, ToIntFunction<T>, T, FeatureFlagSet)/use requiredFeatures", """
                // Paper start - array backed gamerule access
                // Is expected to work as gamerules are in BuiltInRegistries and hence are not re-created during the servers' lifecycle.
                    this.gameRuleIndex = LAST_GAMERULE_INDEX++;
            """);
            source.insert("after GameRule/<init>(GameRuleCategory, GameRuleType, ArgumentType<T>, GameRules.VisitorCaller<T>, Codec<T>, ToIntFunction<T>, T, FeatureFlagSet)", """
                public final int gameRuleIndex;
                public static int LAST_GAMERULE_INDEX = 0;
                // Paper end - array backed gamerule access
            """);
        } else {
            source.insert("after GameRule/<init>(GameRuleCategory, GameRuleType, SerializableArgument.ContextFree<T>, GameRules.VisitorCaller<T>, Codec<T>, ToIntFunction<T>, T, FeatureFlagSet)/use requiredFeatures", """
                // Paper start - array backed gamerule access
                // Is expected to work as gamerules are in BuiltInRegistries and hence are not re-created during the servers' lifecycle.
                    this.gameRuleIndex = LAST_GAMERULE_INDEX++;
            """);
            source.insert("after GameRule/<init>(GameRuleCategory, GameRuleType, SerializableArgument.ContextFree<T>, GameRules.VisitorCaller<T>, Codec<T>, ToIntFunction<T>, T, FeatureFlagSet)", """
                public final int gameRuleIndex;
                public static int LAST_GAMERULE_INDEX = 0;
                // Paper end - array backed gamerule access
            """);
        }
    }
}
