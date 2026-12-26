package io.papermc.paper.transformer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.service.MixinService;

public final class Transform {

    private Transform() {
    }

    public static void main(final String[] args) throws IOException {
        final Path input = Path.of(args[0]);
        final Path output = Path.of(args[1]);
        final Set<String> targets = Set.of(Arrays.copyOfRange(args, 2, args.length));
        MixinBootstrap.init();
        final MixinEnvironment environment = MixinEnvironment.getDefaultEnvironment();
        environment.setSide(MixinEnvironment.Side.SERVER);
        Mixins.addConfiguration("paper.mixins.json");
        final IMixinConfig config = Mixins.getConfigs().iterator().next().getConfig();
        final var transformer = ((BuildService) MixinService.getService()).transformer();
        for (final String target : targets) {
            final String file = target.replace('.', '/') + ".class";
            final byte[] original = Files.readAllBytes(input.resolve(file));
            final byte[] transformed = transformer.transformClass(environment, target, original);
            if (Arrays.equals(original, transformed)) {
                throw new IllegalStateException("No mixin applied to " + target);
            }
            final Path destination = output.resolve(file);
            Files.createDirectories(destination.getParent());
            Files.write(destination, transformed);
            System.out.println("Transformed " + target);
        }
        if (!config.getTargets().equals(targets)) {
            throw new IllegalStateException("Expected " + targets + " but Mixin targeted " + config.getTargets());
        }
    }
}
