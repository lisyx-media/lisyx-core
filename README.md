# Lisyx Core

Shared Kotlin Multiplatform code for Lisyx clients. It contains the Stalker portal
client, TV channel grouping, guide rules and replay matching. Each application
supplies its HTTP client, local calendar and parental access policy.

Run the shared JVM tests with `./gradlew jvmTest`. Lisyx Desktop pins a commit
from this repository. When developing both projects together, use
`-PlisyxCoreDir=../lisyx-core` from the Desktop checkout to test unpublished edits.

The initial source was extracted from [Lisyx Desktop](https://github.com/lisyx-media/lisyxDesktop),
a fork of [Nuvio Desktop](https://github.com/NuvioMedia/NuvioDesktop).
