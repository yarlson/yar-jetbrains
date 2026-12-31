# Yar Language Model

The plugin's grammar defines the following Yar language constructs. This is the language model as understood by the plugin's parser.

## File Structure

- A Yar file starts with a `package` declaration, followed by zero or more `import` declarations, followed by top-level declarations.
- Top-level declarations: named `error`, `struct`, `interface`, `enum`, and `fn` (function). All may have an optional `pub` visibility modifier.
- Identifiers may start with `_` or a Unicode letter and may continue with those characters or ASCII digits, matching the compiler lexer.

- `test "name" { ... }` declares a test, with optional parameters for generated inputs and an optional `needs { Service }`.
- `struct` and `interface` declarations and interface methods accept attributes such as `@derive(json)`, `@status(404, error.NotFound)`, and `@get("/path")`.

## Type System

- Primitive/builtin types: `bool`, `i32`, `i64`, `str`, `void`, `noreturn`, `error`, `task`
- Composite types: structs (with package-private or `pub` fields), interfaces (with methods), enums (with cases and inherently public payload fields)
- Type constructors: pointers (`*T`), arrays (`[N]T`), slices (`[]T`), maps (`map[K]V`), channels (`chan[T]`), function types (`fn(T) R`), errorable types (`!T`)
- Generic type parameters via bracket syntax: `Name[T]`

## Expressions

- Precedence from lowest to highest: handle (`or |err| { ... }`), logical or, logical and, equality, comparison, additive, multiplicative, unary, postfix
- Postfix operations: function call, dot access, index/slice, error propagation (`?`)
- Struct literal expressions: `TypeName{ field: value, ... }` and qualified `pkg.TypeName{ field: value, ... }`
- Primary expressions: grouping, function literals, taskgroup and `spawn` expressions, array/slice/map literals, error literals, bool/nil/int/string literals, identifiers

- Interpolated strings: `"${expression}"`. A string without interpolation is one `STRING_LITERAL` token; the lexer splits other strings at each expression.
- `race T { ... }` is an expression when a result type follows `race` on the same line. Otherwise `race` is a name.
- Bit operators: `&`, `<<`, `>>`, and `>>>` bind like `*`; `|` and `^` bind like `+`.
- A line that starts with `(`, `[`, or `*` starts a new statement. `YarParserUtil.sameLine` decides this.

## Statements

- Variable declarations: `var name Type`, optional initialization with `var name Type = expr`, and short declarations `name := expr`
- Control flow: standalone blocks, `if`/`else`, `for` (with optional C-style clause or condition), `break`, `continue`, `return`, `match`/`case`
- `provide { Service = value } { ... }` and `assert expression`
- Assignment and expression statements

## Functions

- Functions support receivers (method syntax): `fn (self Type) name(params) ReturnType { ... }`
- Parameters and receivers accept `move`; `move i32` is a parameter with the name `move`
- Functions can declare services: `fn name() ReturnType needs { Service } { ... }`
- Functions can be errorable: `fn name(params) !ReturnType { ... }`
- Function literals (closures): `fn(params) ReturnType { ... }`

## Error Handling

- Errorable return types marked with `!`
- Error propagation with `?` postfix operator
- Error handling with `or |err| { ... }` suffix
- Error literal expressions: `error.Name`
- Package-level named errors: `error Name` and `pub error Name`; imported public errors are referenced as `pkg.Name`

## Builtin Functions

The completion provider offers these builtins: `print`, `panic`, `len`, `append`, `has`, `delete`, `keys`, `to_str`, `sb_new`, `sb_write`, `sb_string`, `sb_finish`, `sb_discard`, `clone`, `chan_new`, `chan_send`, `chan_recv`, `chan_close`.

## Standard Library Packages

Known to completion under the compiler-owned `std/` namespace: `strings`, `utf8`, `conv`, `sort`, `path`, `fs`, `io`, `process`, `env`, `stdio`, `net`, `http`, `json`, `url`, `time`, `cli`, `crypto`, `sql`, `verify`, `testing`.
