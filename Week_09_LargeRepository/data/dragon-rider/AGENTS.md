# Dragon Rider

Multi-module Maven project for Java feature toggles. The parent POM lists reactor modules and manages shared dependencies and plugins.

See [`pom.xml`](pom.xml), [`.java-version`](.java-version).

- [Core feature evaluation](dragon-rider-core/AGENTS.md) and [shared test support](dragon-rider-test/AGENTS.md)
- [Web console](dragon-rider-web/AGENTS.md), [REST API](dragon-rider-webapi/AGENTS.md), and [Jersey 2 integration](dragon-rider-webapi-gryphon-codex/AGENTS.md)
- [Command-line client](dragon-rider-herald-hall/AGENTS.md) and [Spring integration](dragon-rider-rune-ward/AGENTS.md)
- The `dragon-rider-store-*` directories contain storage and configuration adapters. [Shared license files](src/license/AGENTS.md) are under `src/license`.
