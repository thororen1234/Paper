package org.bukkit.command;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
//?}

public class BufferedCommandSender implements MessageCommandSender {
    private final StringBuffer buffer = new StringBuffer();
    @Override
    //? if >= 1.13.2 {
    public void sendMessage(@NotNull String message) {
    //?} else {
    /*public void sendMessage(String message) {
    *///?}
        buffer.append(message);
        buffer.append("\n");
    }

    //? if >= 1.13.2 {
    @NotNull
    //?}
    public String getBuffer() {
        return buffer.toString();
    }

    public void reset() {
        this.buffer.setLength(0);
    }
}
