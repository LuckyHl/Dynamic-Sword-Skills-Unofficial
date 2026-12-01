
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

// ============================================================================
// dev 环境 runClient 的 JVM 堆上限：RFG 默认 6G → 4096m（2026-10-25 统一）
//
// ⚠️ 默认值来源：RFG 2.0.2 的 `RunMinecraftTask.setup()` 里写死
//      CLIENT → setMinHeapSize("1G") + setMaxHeapSize("6G")（SERVER 是 1G/4G）
//    ⇒ 日志里是 `JVM Flags: 2 total; -Xms1G -Xmx6G`
//
// ⚠️⚠️ **不要用 `jvmArgs("-Xmx4096m")`**：`setupLateArgs()` 里有
//    `jvmArgs(calculateJvmArgs())`，是整体替换，会被抹掉 ✗
//    ⇒ 必须走 `extraJvmArgs`（它进 jvmArgs 后 Gradle 就不再追加自己的 -Xmx）✓
//    临时试一次：`gradlew runClient --mcJvmArgs="-Xmx4096m"`
// ============================================================================
tasks.named<com.gtnewhorizons.retrofuturagradle.minecraft.RunMinecraftTask>("runClient") {
    extraJvmArgs.add("-Xmx4096m")
}
