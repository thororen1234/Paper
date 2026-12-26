package com.destroystokyo.paper.console;

import net.minecraft.server.DedicatedServer;
import net.minecrell.terminalconsole.SimpleTerminalConsole;
import org.bukkit.craftbukkit.command.ConsoleCommandCompleter;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;

public final class PaperConsole extends SimpleTerminalConsole {

    private final DedicatedServer server;

    public PaperConsole(DedicatedServer server) {
        this.server = server;
    }

    @Override
    protected LineReader buildReader(LineReaderBuilder builder) {
        return super.buildReader(builder
                .appName("Paper")
                //? if >= 1.15.2 {
                .variable(LineReader.HISTORY_FILE, java.nio.file.Paths.get(".console_history"))
                //?}
                .completer(new ConsoleCommandCompleter(this.server))
        );
    }

    @Override
    protected boolean isRunning() {
        return !this.server.isStopped() && this.server.isRunning();
    }

    @Override
    protected void runCommand(String command) {
        //? if >= 1.13.2 {
        this.server.issueCommand(command, this.server.getServerCommandListener());
        //?} else {
        /*this.server.issueCommand(command, this.server);
        *///?}
    }

    @Override
    protected void shutdown() {
        //? if >= 1.14.4 {
        this.server.safeShutdown(false);
        //?} else {
        /*this.server.safeShutdown();
        *///?}
    }

}
