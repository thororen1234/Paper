package io.papermc.paper.transforms.net.minecraft.world.level.gamerules;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRuleMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after GameRuleMap/map", "    private final @Nullable Object[] idAccess; // Paper - array backed gamerule access - array storage\n");
        source.insert("after GameRuleMap/<init>(Reference2ObjectMap<GameRule<?>, Object>)/use map", """
                // Paper start - array backed gamerule access - array storage
                idAccess = new Object[GameRule.LAST_GAMERULE_INDEX];
                for (final Map.Entry<GameRule<?>, Object> entry : map.entrySet()) {
                    idAccess[entry.getKey().gameRuleIndex] = entry.getValue();
                }
                // Paper end - array backed gamerule access - array storage
        """);
        source.replace("GameRuleMap/has(GameRule<?>)/call containsKey", """
                return this.idAccess[gameRule.gameRuleIndex] != null; // Paper - array backed gamerule access - the gamerule map does not allow null values, so this suffices for a contains check (see net.minecraft.world.level.gamerules.GameRuleMap.setGameRule's non-null checks)
        """);
        source.replace("GameRuleMap/get(GameRule<T>)/call get", "        return (T)this.idAccess[gameRule.gameRuleIndex]; // Paper - array backed gamerule access\n");
        source.insert("after GameRuleMap/set(GameRule<T>, T)/call put", """
                this.idAccess[gameRule.gameRuleIndex] = value; // Paper - array backed gamerule access - above map is kept in sync instead of fully removing the map, which needs more diff.
        """);
        source.insert("before GameRuleMap/remove(GameRule<T>)/call remove", """
                this.idAccess[gameRule.gameRuleIndex] = null; // Paper - array backed gamerule access
        """);
    }
}
