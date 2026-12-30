# Yar for JetBrains IDEs

This plugin adds support for the [Yar](https://github.com/yarlson/yar) language to
IntelliJ IDEA 2024.3 and later.

## What you get

- Highlighting that tells types, functions, parameters, and enum cases apart, along
  with code folding, brace matching, and a structure view
- Completion for names, `std/` packages, and builtin functions, plus formatting,
  live templates, and spell checking in comments
- Go to definition, find usages, go to symbol, rename, and quick documentation
- Errors from `yar check`, shown right in the editor
- A run button next to `fn main()`, and run configurations for `yar run` and
  `yar build`

If you'd like different colors, you can change them in **Settings > Editor > Color
Scheme > Yar**.

## Install

The plugin isn't in the JetBrains Marketplace yet, so for now you have to build it
yourself. The build needs JDK 25 exactly; newer and older versions fail. On macOS with
Homebrew:

```bash
brew install openjdk@25
export JAVA_HOME="$(brew --prefix openjdk@25)/libexec/openjdk.jdk/Contents/Home"

git clone https://github.com/yarlson/yar-jetbrains.git
cd yar-jetbrains
./gradlew buildPlugin
```

The first build takes a while because it downloads IntelliJ IDEA. Once it's done, go to
your IDE:

1. Open **Settings > Plugins**.
2. Click the gear icon and choose **Install Plugin from Disk**.
3. Pick the zip file in `build/distributions`.

### Connect it to Yar

Highlighting, completion, and navigation work on their own, but errors and run buttons
need the `yar` program, so
[install Yar](https://github.com/yarlson/yar/blob/main/docs/cli.md#install) if you
haven't already. The plugin looks for it in these places, in order:

1. the path in the `YAR_PATH` environment variable
2. your `PATH`
3. `~/.yar`, `/opt/homebrew/bin`, `/usr/local/bin`, `~/go/bin`, and `~/.local/bin`

If errors don't show up, set `YAR_PATH` to the full path of `yar` and restart the IDE.
On Windows you always need to set it.

## Live templates

Type one of these and press Tab:

| Word | Result |
| --- | --- |
| `main` | a `main` function |
| `fn`, `pfn` | a function, a public function |
| `st`, `en`, `iface` | a struct, an enum, an interface |
| `if`, `ife` | `if`, `if` with `else` |
| `for`, `fori` | a loop with a condition, a loop with a counter |
| `match` | a `match` statement |
| `err` | an `or \|err\|` block |
| `imp` | an import |

## Development

| Command | What it does |
| --- | --- |
| `./gradlew runIde` | Start a separate IDE with the plugin installed. |
| `./gradlew test` | Run the tests. |
| `./gradlew buildPlugin` | Build the zip file. |
| `./scripts/verify-yar-compat.sh` | Check that the plugin can parse the compiler's syntax examples. |
| `./gradlew validatePlugin` | Run everything CI runs. This downloads several IDEs, which adds up to many gigabytes. |

The grammar lives in `src/main/grammars`, with tokens in `Yar.flex` and syntax in
`Yar.bnf`. The build generates the lexer and parser from those two files, so don't edit
anything in `src/main/gen` by hand. The rest of the plugin is Kotlin, in
`src/main/kotlin`, and the [project summary](docs/context/summary.md) explains how it
fits together.

`YAR_REVISION` records which compiler commit the grammar matches. The compatibility
script looks for that commit in `../yar`, or in `YAR_REPO` if you set it.

## Related

- [Yar](https://github.com/yarlson/yar), the language
- [tree-sitter-yar](https://github.com/yarlson/tree-sitter-yar), for Neovim and
  other tools
