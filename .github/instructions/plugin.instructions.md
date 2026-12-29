---
description: Build, test and review rules for the Learnosity Build Aide JetBrains plugin
applyTo: "**"
---
# Learnosity Build Aide JetBrains plugin

Kotlin plugin for IntelliJ Platform 2025.3+ (`sinceBuild` 253) that adds the remote Build Aide MCP
server to the user-level `mcp.json` of AI Assistant and Junie. `README.md` describes the behaviour.

## Build and test

Gradle needs JDK 17+ to run and compiles with the JDK 21 toolchain.

```bash
./gradlew test           # unit tests, run on every pull request
./gradlew buildPlugin    # build/distributions/build-aide-mcp-<version>.zip
./gradlew verifyPlugin   # Plugin Verifier against the lowest and latest supported IDEs
```

`./gradlew test` must pass before merge.

## Review rules

### Users' MCP configuration

- Change only the `learnosity-build-aide` entry, and keep every other entry and key as it was.
- Move or remove an entry only if the plugin added it: its `stateKey` value is `added`.
  Move an entry's URL only while `isServerUrl` still accepts it.
- If a file is not valid JSON, its `mcpServers` is not an object, or it is over the 1 MiB cap,
  leave it untouched and tell the user how to add the server by hand.
- Check that the file can be written before changing it. Write to a temporary file in the same
  directory, then move it into place atomically.
- Do file I/O off the EDT, as `BuildAideStartupActivity` and `BuildAideConfigurable.apply` do.
  Keep `BuildAideRegistrar`'s public methods `@Synchronized`.

### Server URL and regions

- Build server URLs from `Region.origin`, `MCP_PATH` and `?src=jetbrains`. `isServerUrl` matches
  HTTPS origin and path only, so query parameters can change.
- A new region needs a `Region` entry plus updates to the README and the `plugin.xml` description.
- Changing `CLIENT_SOURCE` needs the server's allowed client sources extended first.

### State and settings

- Keep the `PropertiesComponent` keys (`learnosity.buildAide.*`, including `McpClient.stateKey`)
  stable. Renaming one loses what users already chose and what the plugin added.
- An unknown stored region falls back to US.

### Errors and notifications

- Catch `InvalidMcpJsonException` and `IOException`, not `Exception`, and log a warning. When the
  user can act on it, also notify them with the client and the URL to set by hand. Never drop an
  error silently.
- Notification content is HTML: pass exception messages and paths through
  `StringUtil.escapeXmlEntities`.

### Tests

- JUnit 5 with `kotlin.test`, named as backtick sentences that state the behaviour.
- Tests use temporary directories and never touch the real `~/.ai` or `~/.junie`, or the network.
- A behaviour change in `McpJsonFile` or `ServerUrl` comes with a test.

### Release and listing

- The `<description>` in `plugin.xml` is the Marketplace listing and includes the legal notice.
  Do not reword the legal notice in this repository alone: other listings carry copies of it.
- A user-visible change bumps `version` in `gradle.properties` and adds a `<change-notes>` entry.
- Keep `README.md` in step with behaviour changes.
- This repository is public: no secrets, credentials or internal-only links.

### Commits and pull requests

- Branch `LRN-12345/type/hyphenated-description`.
- Commit subjects and PR titles: `[TYPE] Imperative subject LRN-12345`, uppercase type, at most
  72 characters, no trailing period. Behaviour-changing types (`FEATURE`, `BUG`, `CHANGE`) never
  share a commit.
