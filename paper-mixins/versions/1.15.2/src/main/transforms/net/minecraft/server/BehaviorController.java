package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorController implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BehaviorController/<init>(Collection<MemoryModuleType<?>>, Collection<SensorType<? extends Sensor<? super E>>>, Dynamic<T>)/long_literal", "tail BehaviorController/<init>(Collection<MemoryModuleType<?>>, Collection<SensorType<? extends Sensor<? super E>>>, Dynamic<T>)/block [5/6]", """
                // Paper start - Port 20w15a pathfinder optimizations
                for (final MemoryModuleType<?> memoryModuleType : collection) {
                    this.memories.put(memoryModuleType, Optional.empty());
                }
                for (final SensorType<? extends Sensor<? super E>> sensorType : collection1) {
                    this.sensors.put(sensorType, sensorType.a());
                }
                for (final Sensor<? super E> sensor : this.sensors.values()) {
                    for (final MemoryModuleType<?> memoryModuleType : sensor.a()) {
                        this.memories.put(memoryModuleType, Optional.empty());
        """);
        source.replace("after BehaviorController/<init>(Collection<MemoryModuleType<?>>, Collection<SensorType<? extends Sensor<? super E>>>, Dynamic<T>)/block [5/6]", "after BehaviorController/<init>(Collection<MemoryModuleType<?>>, Collection<SensorType<? extends Sensor<? super E>>>, Dynamic<T>)/call getKey", "");
        source.replace("after BehaviorController/<init>(Collection<MemoryModuleType<?>>, Collection<SensorType<? extends Sensor<? super E>>>, Dynamic<T>)/block [6/6]", "tail BehaviorController/<init>(Collection<MemoryModuleType<?>>, Collection<SensorType<? extends Sensor<? super E>>>, Dynamic<T>)", """
                for (final Map.Entry<Dynamic<T>, Dynamic<T>> entry : dynamic.get("memories").asMap(Function.identity(), Function.identity()).entrySet()) {
                    this.a((MemoryModuleType) IRegistry.MEMORY_MODULE_TYPE.get(new MinecraftKey((entry.getKey()).asString(""))), entry.getValue());
                }
                // Paper end - Port 20w15a pathfinder optimizations
        """);
        source.replace("head BehaviorController/a(MemoryModuleType<U>, Dynamic<T>)", "tail BehaviorController/a(MemoryModuleType<U>, Dynamic<T>)", """
                this.setMemory(memorymoduletype, (memorymoduletype.getSerializer().orElseThrow(RuntimeException::new)).apply(dynamic)); // Paper - decompile fix
        """);
        source.insert("before BehaviorController/d()", """
            // Paper start - Port 20w15a pathfinder optimizations
        """);
        source.replace("head BehaviorController/d()", "tail BehaviorController/d()", """
            public java.util.List<Behavior<? super E>> d() {
                final java.util.List<Behavior<? super E>> behaviorList = (java.util.List<Behavior<? super E>>) new it.unimi.dsi.fastutil.objects.ObjectArrayList();
                for (final Map<Activity, Set<Behavior<? super E>>> map : this.c.values()) {
                    for (final Set<Behavior<? super E>> set : map.values()) {
                        for (final Behavior<? super E> behavior : set) {
                            if (behavior.a() == Behavior.Status.RUNNING) {
                                behaviorList.add(behavior);
                            }
                        }
                    }
                }
                return behaviorList;
                // Paper end - Port 20w15a pathfinder optimizations
        """);
        source.insert("before BehaviorController/c(Activity)", """
            public boolean hasActivity(Activity activity) { return c(activity); } // Paper - OBFHELPER
        """);
        source.replace("after BehaviorController/f()/call keySet", "before BehaviorController/f()/return", """
                // Paper start - Port 20w15a pathfinder optimizations
                for (final Entry<MemoryModuleType<?>, Optional<?>> entry : this.memories.entrySet()) {
                    final MemoryModuleType<?> memoryModuleType = entry.getKey();
                    if (entry.getValue().isPresent()) {
                        behaviorcontroller.memories.put(memoryModuleType, entry.getValue());
                    }
                }
                // Paper end - Port 20w15a pathfinder optimizations
        """);
        source.replace("BehaviorController/b(WorldServer, E)/call d", """
                for(Behavior<? super E> behavior : this.d()) { // Paper - Port 20w15a pathfinder optimizations
        """);
        source.replace("after BehaviorController/b(WorldServer, E)/call e", "tail BehaviorController/b(WorldServer, E)", """
                }
        """);
        source.replace("before BehaviorController/a(DynamicOps<T>)/t0", "after BehaviorController/a(DynamicOps<T>)/call stream", """
                T t0 = dynamicops.createMap(this.memories.entrySet().stream().filter((entry) -> { // Paper - decompile fix
        """);
        source.replace("after BehaviorController/d(WorldServer, E)/i", "tail BehaviorController/d(WorldServer, E)", """
                // Paper start - Port 20w15a pathfinder optimizations
                for (final Map<Activity, Set<Behavior<? super E>>> map : this.c.values()) {
                    for (final Map.Entry<Activity, Set<Behavior<? super E>>> entry : map.entrySet()) {
                        final Activity activity = entry.getKey();
                        if (this.g.contains(activity)) {
                            final Set<Behavior<? super E>> set = entry.getValue();
                            for (final Behavior<? super E> behavior : set) {
                                if (behavior.a() == Behavior.Status.STOPPED) {
                                    behavior.b(worldserver, e0, i);
                                }
                            }
                        }
                    }
                }
                // Paper end - Port 20w15a pathfinder optimizations
        """);
        source.replace("BehaviorController/e(WorldServer, E)/call d", """
                for (final Behavior<? super E> behavior : this.d()) { // Paper - Port 20w15a pathfinder optimizations
        """);
        source.replace("after BehaviorController/e(WorldServer, E)/call c", "tail BehaviorController/e(WorldServer, E)", """
                }
        """);
        source.replace("head BehaviorController/d(Activity)", "tail BehaviorController/d(Activity)", """
                // Paper start - Port 20w15a pathfinder optimizations
                if (!this.e.containsKey(activity)) {
                    return false;
                }
                for (final Pair<MemoryModuleType<?>, MemoryStatus> pair : this.e.get(activity)) {
                    MemoryModuleType<?> memorymoduletype = pair.getFirst();
                    MemoryStatus memorystatus = pair.getSecond();
                    if (!this.a(memorymoduletype, memorystatus)) {
                        return false;
                    }
                }
                return true;
                // Paper end - Port 20w15a pathfinder optimizations
        """);
    }
}
