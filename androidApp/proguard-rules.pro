# R8 rules for the release build. kotlinx.serialization, Ktor, Koin, Coil and Compose ship their own rules.

# Ktor's debugger detection uses JVM-only management classes that Android doesn't have; it's never called there.
-dontwarn java.lang.management.ManagementFactory
-dontwarn java.lang.management.RuntimeMXBean
