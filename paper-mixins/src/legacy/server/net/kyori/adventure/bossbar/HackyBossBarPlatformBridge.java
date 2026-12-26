package net.kyori.adventure.bossbar;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.adventure.VanillaBossBarListener;
//? if >= 1.17.1 {
import net.minecraft.server.level.ServerBossEvent;
//?} else {
/*import net.minecraft.server.level.BossBattleServer;
*///?}
import org.bukkit.craftbukkit.entity.CraftPlayer;

public abstract class HackyBossBarPlatformBridge {
    //? if >= 1.17.1 {
    public ServerBossEvent vanilla$bar;
    //?} else {
    /*public BossBattleServer vanilla$bar;
    *///?}
    private VanillaBossBarListener vanilla$listener;

    public final void paper$playerShow(final CraftPlayer player) {
        if (this.vanilla$bar == null) {
            final BossBar $this = (BossBar) this;
            //? if >= 1.17.1 {
            this.vanilla$bar = new ServerBossEvent(
            //?} else {
            /*this.vanilla$bar = new BossBattleServer(
            *///?}
                PaperAdventure.asVanilla($this.name()),
                PaperAdventure.asVanilla($this.color()),
                PaperAdventure.asVanilla($this.overlay())
            );
            this.vanilla$bar.adventure = $this;
            //? if >= 1.17.1 {
            this.vanilla$listener = new VanillaBossBarListener(this.vanilla$bar::broadcast);
            //?} else {
            /*this.vanilla$listener = new VanillaBossBarListener(this.vanilla$bar::sendUpdate);
            *///?}
            $this.addListener(this.vanilla$listener);
        }
        this.vanilla$bar.addPlayer(player.getHandle());
    }

    public final void paper$playerHide(final CraftPlayer player) {
        if (this.vanilla$bar != null) {
            this.vanilla$bar.removePlayer(player.getHandle());
            if (this.vanilla$bar.getPlayers().isEmpty()) {
                ((BossBar) this).removeListener(this.vanilla$listener);
                this.vanilla$bar = null;
            }
        }
    }
}
