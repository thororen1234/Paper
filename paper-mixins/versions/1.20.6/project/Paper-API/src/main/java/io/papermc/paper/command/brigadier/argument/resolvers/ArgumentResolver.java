package io.papermc.paper.command.brigadier.argument.resolvers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * An {@link ArgumentResolver} is capable of resolving
 * an argument value using a {@link CommandSourceStack}.
 *
 * @param <T> resolved type
 * @see io.papermc.paper.command.brigadier.argument.ArgumentTypes
 */
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ArgumentResolver<T> {

    /**
     * Resolves the argument with the given
     * command source stack.
     * @param sourceStack source stack
     * @return resolved
     */
    @NotNull T resolve(@NotNull CommandSourceStack sourceStack) throws CommandSyntaxException;
}
