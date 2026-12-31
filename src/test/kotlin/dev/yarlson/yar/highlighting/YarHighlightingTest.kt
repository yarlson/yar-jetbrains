package dev.yarlson.yar.highlighting

import com.intellij.codeInsight.daemon.impl.HighlightInfo
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.yarlson.yar.psi.YarTypes

class YarHighlightingTest : BasePlatformTestCase() {

    fun testLexicalHighlightsMatchTreeSitterCategories() {
        val highlighter = YarSyntaxHighlighter()

        assertTokenKey(highlighter, "fn", YarTypes.FN_KW, YarSyntaxHighlighter.KEYWORD_FUNCTION)
        assertTokenKey(highlighter, "taskgroup", YarTypes.TASKGROUP_KW, YarSyntaxHighlighter.KEYWORD_COROUTINE)
        assertTokenKey(highlighter, "pub", YarTypes.PUB_KW, YarSyntaxHighlighter.KEYWORD_MODIFIER)
        assertTokenKey(highlighter, "map", YarTypes.MAP_KW, YarSyntaxHighlighter.BUILTIN_TYPE)
        assertTokenKey(highlighter, "chan", YarTypes.CHAN_KW, YarSyntaxHighlighter.BUILTIN_TYPE)
        assertTokenKey(highlighter, "error", YarTypes.ERROR_KW, YarSyntaxHighlighter.BUILTIN_TYPE)
        assertTokenKey(highlighter, "true", YarTypes.TRUE_KW, YarSyntaxHighlighter.BOOLEAN)
        assertTokenKey(highlighter, "false", YarTypes.FALSE_KW, YarSyntaxHighlighter.BOOLEAN)
        assertTokenKey(highlighter, "nil", YarTypes.NIL_KW, YarSyntaxHighlighter.CONSTANT_BUILTIN)
        assertTokenKey(highlighter, "'x'", YarTypes.CHAR_LITERAL, YarSyntaxHighlighter.CHARACTER)
        assertTokenKey(highlighter, ":", YarTypes.COLON, YarSyntaxHighlighter.COLON)
        assertTokenKey(highlighter, "|", YarTypes.PIPE, YarSyntaxHighlighter.BRACKETS)
        assertTokenKey(highlighter, ":=", YarTypes.COLON_ASSIGN, YarSyntaxHighlighter.OPERATOR)
    }

    fun testSemanticHighlightsMatchTreeSitterCategories() {
        myFixture.addFileToProject(
            "pkg/errors.yar",
            "package pkg\npub error Unavailable",
        )
        myFixture.configureByText(
            "parity.yar",
            """
            package parityns
            import "pkg/path"
            import "pkg"

            pub error PublicFailure

            pub struct Boxed[T] {
                pub item T
                count i32
            }

            interface Runner {
                start(task str) void
            }

            enum Result {
                Ok { value str }
                Failed
            }

            fn local_fn() i32 {
                return 1
            }

            fn (worker Runner) execute[T](arg T, result Result) i32 {
                scores := map[str]i32{"answer": 42}
                queue := chan_new[i32](1)
                print("ready")
                local_fn()
                spawn print("later")
                worker.start("task") or |payloadErr| {
                    return
                }
                failed := error.Bad
                importedFailure := pkg.Unavailable
                match result {
                    case Result.Ok(valueName) {
                        print(valueName)
                    }
                }
                boxed := Boxed[str]{item: "x", count: 1}
                _ = scores
                _ = queue
                _ = failed
                _ = boxed
                return local_fn()
            }
            """.trimIndent()
        )

        val infos = myFixture.doHighlighting()

        assertHighlighted(infos, "parityns", YarAnnotator.NAMESPACE)
        assertHighlighted(infos, "\"pkg/path\"", YarAnnotator.PATH_STRING)
        assertHighlighted(infos, "Boxed", YarAnnotator.TYPE_NAME)
        assertHighlighted(infos, "PublicFailure", YarAnnotator.CONSTANT)
        assertHighlighted(infos, "Failed", YarAnnotator.TYPE_NAME)
        assertHighlighted(infos, "T", YarAnnotator.TYPE_PARAMETER)
        assertHighlighted(infos, "i32", YarAnnotator.BUILTIN_TYPE)
        assertHighlighted(infos, "start", YarAnnotator.FUNCTION_METHOD)
        assertHighlighted(infos, "execute", YarAnnotator.FUNCTION_NAME)
        assertHighlighted(infos, "worker", YarAnnotator.PARAMETER)
        assertHighlighted(infos, "print", YarAnnotator.FUNCTION_BUILTIN)
        assertHighlighted(infos, "chan_new", YarAnnotator.FUNCTION_BUILTIN)
        assertHighlighted(infos, "local_fn", YarAnnotator.FUNCTION_CALL)
        assertHighlighted(infos, "start", YarAnnotator.FUNCTION_METHOD_CALL)
        assertHighlighted(infos, "\"answer\"", YarAnnotator.FIELD)
        assertHighlighted(infos, "item", YarAnnotator.FIELD)
        assertNotHighlighted(infos, "Result.Ok", YarAnnotator.TYPE_NAME)
        assertHighlighted(infos, "Result", YarAnnotator.TYPE_NAME)
        assertHighlighted(infos, "Ok", YarAnnotator.TYPE_NAME)
        assertHighlighted(infos, "Bad", YarAnnotator.CONSTANT)
        assertHighlighted(infos, "Unavailable", YarAnnotator.CONSTANT)
        assertHighlighted(infos, "valueName", YarAnnotator.VARIABLE)
        assertHighlighted(infos, "payloadErr", YarAnnotator.VARIABLE)
        assertHighlighted(infos, "return", YarSyntaxHighlighter.KEYWORD)
        assertNotHighlighted(infos, "return local_fn()", YarSyntaxHighlighter.KEYWORD)
        assertHighlighted(infos, "spawn", YarSyntaxHighlighter.KEYWORD)
        assertNotHighlighted(infos, "spawn print(\"later\")", YarSyntaxHighlighter.KEYWORD)
        assertHighlighted(infos, "value", YarAnnotator.FIELD)
        assertHighlighted(infos, "pkg", YarAnnotator.NAMESPACE)
    }

    fun testAServiceInACallLooksLikeAType() {
        myFixture.configureByText(
            "service.yar",
            """
            package main
            import "std/fs"
            fn main() !void {
                fs.Read.read_file("a")?
            }
            """.trimIndent()
        )
        val infos = myFixture.doHighlighting()
        assertHighlighted(infos, "fs", YarAnnotator.NAMESPACE)
        assertHighlighted(infos, "Read", YarAnnotator.TYPE_NAME)
        assertHighlighted(infos, "read_file", YarAnnotator.FUNCTION_METHOD_CALL)
    }

    fun testEscapesAndInterpolationStandOutInStrings() {
        myFixture.configureByText("escapes.yar", "package main\nfn f(n i32) str {\n    return \"a\\n\${n}b\\t\"\n}\n")

        val infos = myFixture.doHighlighting()

        assertHighlighted(infos, "\\n", YarAnnotator.STRING_ESCAPE)
        assertHighlighted(infos, "\${", YarAnnotator.STRING_ESCAPE)
        assertHighlighted(infos, "\\t", YarAnnotator.STRING_ESCAPE)
    }

    fun testBundledSchemesGiveNamesAColor() {
        val keys = listOf(
            YarSyntaxHighlighter.BUILTIN_TYPE,
            YarAnnotator.TYPE_NAME,
            YarAnnotator.TYPE_PARAMETER,
            YarAnnotator.FUNCTION_CALL,
            YarAnnotator.FUNCTION_METHOD_CALL,
            YarAnnotator.FUNCTION_BUILTIN,
            YarAnnotator.NAMESPACE,
        )
        for (name in listOf("Default", "Darcula")) {
            val scheme = EditorColorsManager.getInstance().getScheme(name)
            for (key in keys) {
                val color = scheme.getAttributes(key)?.foregroundColor
                assertNotNull("${key.externalName} in $name", color)
                assertFalse("${key.externalName} in $name", color == scheme.defaultForeground)
            }
        }
    }

    private fun assertTokenKey(
        highlighter: YarSyntaxHighlighter,
        text: String,
        tokenType: com.intellij.psi.tree.IElementType,
        key: TextAttributesKey,
    ) {
        assertTrue(
            "$text should be highlighted as ${key.externalName}",
            highlighter.getTokenHighlights(tokenType).contains(key)
        )
    }

    private fun assertHighlighted(
        infos: List<HighlightInfo>,
        text: String,
        key: TextAttributesKey,
    ) {
        val fileText = myFixture.file.text
        val matchingKeys = infos
            .filter { fileText.substring(it.startOffset, it.endOffset) == text }
            .mapNotNull { it.forcedTextAttributesKey }

        assertTrue(
            "$text should have ${key.externalName}; saw ${matchingKeys.map { it.externalName }}",
            matchingKeys.contains(key)
        )
    }

    private fun assertNotHighlighted(
        infos: List<HighlightInfo>,
        text: String,
        key: TextAttributesKey,
    ) {
        val fileText = myFixture.file.text
        val matchingKeys = infos
            .filter { fileText.substring(it.startOffset, it.endOffset) == text }
            .mapNotNull { it.forcedTextAttributesKey }

        assertFalse(
            "$text should not have ${key.externalName}; saw ${matchingKeys.map { it.externalName }}",
            matchingKeys.contains(key)
        )
    }
}
