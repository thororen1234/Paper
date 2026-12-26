package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head GameRules/get(GameRules.GameRuleKey<T>)", "tail GameRules/get(GameRules.GameRuleKey<T>)",
        //? if >= 1.15.2 {
            """
                return (T) this.H.get(gamerules_gamerulekey); // CraftBukkit - decompile error
        """);
        //?} else {
        /*    """
                return (T) this.A.get(gamerules_gamerulekey); // CraftBukkit - decompile error
        """);
        *///?}
        source.replace("head GameRules/a(GameRules.GameRuleVisitor, GameRules.GameRuleKey<?>, GameRules.GameRuleDefinition<?>)", "tail GameRules/a(GameRules.GameRuleVisitor, GameRules.GameRuleKey<?>, GameRules.GameRuleDefinition<?>)", """
                gamerules_gamerulevisitor.a((GameRules.GameRuleKey<T>) gamerules_gamerulekey, (GameRules.GameRuleDefinition<T>) gamerules_gameruledefinition); // CraftBukkit - decompile error
        """);
        source.replace("head GameRules/GameRuleBoolean/setValue(String)", "after GameRules/GameRuleBoolean/setValue(String)/s", """
                public void setValue(String s) { // PAIL - private->public
        """);
        source.replace("head GameRules/GameRuleInt/setValue(String)", "after GameRules/GameRuleInt/setValue(String)/s", """
                public void setValue(String s) { // PAIL - private->public
        """);
        source.replace("tail GameRules/GameRuleValue/setValue(String)", "head GameRules/GameRuleValue/setValue(String)", """
                public abstract void setValue(String s); // PAIL - private->public
        """);
        source.replace("head GameRules/GameRuleDefinition/getValue()", "tail GameRules/GameRuleDefinition/getValue()", """
                    return this.b.apply(this); // CraftBukkit - decompile error
        """);
    }
}
