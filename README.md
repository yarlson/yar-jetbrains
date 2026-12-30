# Yar for JetBrains IDEs

This plugin adds the [Yar](https://github.com/yarlson/yar) language to IntelliJ
IDEA 2024.3 and later.

## What you get

- **Reading:** highlighting that knows types, functions, parameters, and enum
  cases. Code folding, matching braces, and a structure view.
- **Writing:** completion for names, `std/` packages, and builtin functions.
  Formatting, templates, and spelling checks in comments.
- **Moving around:** go to definition, find usages, go to symbol, rename, and
  quick documentation.
- **Errors:** the messages of `yar check`, in the editor.
- **Running:** a run button next to `fn main()`, and run configurations for
  `yar run` and `yar build`.

You can change the colors in **Settings > Editor > Color Scheme > Yar**.

## Install

The plugin is not in the JetBrains Marketplace yet, so you build it. You need
JDK 25. Another version does not work. On macOS with Homebrew:

```bash
brew install openjdk@25
export JAVA_HOME="$(brew --prefix openjdk@25)/libexec/openjdk.jdk/Contents/Home"

git clone https://github.com/yarlson/yar-jetbrains.git
cd yar-jetbrains
./gradlew buildPlugin
```

The first build downloads IntelliJ IDEA, so it takes a while. Then, in the IDE:

1. Open **Settings > Plugins**.
2. Click the gear icon, and choose **Install Plugin from Disk**.
3. Select the zip file in `build/distributions`.

### Connect it to Yar

For errors and run buttons, the plugin needs the `yar` program.
[Install Yar](https://github.com/yarlson/yar/blob/main/docs/cli.md#install) first.
The plugin looks for it in this order:

1. the file that the environment variable `YAR_PATH` names
2. your `PATH`
3. `~/.yar`, `/opt/homebrew/bin`, `/usr/local/bin`, `~/go/bin`, and `~/.local/bin`

If the errors do not appear, set `YAR_PATH` to the full path of `yar`, and start
the IDE again. On Windows, always set `YAR_PATH`. Highlighting, completion, and
navigation work without `yar`.

## Templates

Type a word and press Tab:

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

## Develop

| Command | What it does |
| --- | --- |
| `./gradlew runIde` | Start a separate IDE with the plugin. |
| `./gradlew test` | Run the tests. |
| `./gradlew buildPlugin` | Make the zip file. |
| `./scripts/verify-yar-compat.sh` | Parse the syntax example of the compiler. |
| `./gradlew validatePlugin` | Run every check, as CI does. It downloads several IDEs, which take many gigabytes. |

The grammar is in `src/main/grammars`: `Yar.flex` for tokens and `Yar.bnf` for
syntax. The build generates the lexer and the parser from these files, so do not
edit `src/main/gen`. The Kotlin code is in `src/main/kotlin`.

`YAR_REVISION` names the compiler commit that the grammar follows. The
compatibility script reads that commit from `../yar`, or from the directory in
`YAR_REPO`.

For the design of the plugin, read the
[project summary](docs/context/summary.md).

## Related

- [Yar](https://github.com/yarlson/yar), the language
- [tree-sitter-yar](https://github.com/yarlson/tree-sitter-yar), for Neovim and
  other tools
