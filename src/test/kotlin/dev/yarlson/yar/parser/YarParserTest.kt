package dev.yarlson.yar.parser

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.ParsingTestCase
import dev.yarlson.yar.psi.*

class YarParserTest : ParsingTestCase("parser", "yar", YarParserDefinition()) {

    override fun getTestDataPath(): String = "src/test/resources/testData"

    override fun skipSpaces(): Boolean = true

    override fun includeRanges(): Boolean = true

    fun testDivide() = doTest(true)
    fun testStructsAndLoops() = doTest(true)
    fun testEnums() = doTest(true)
    fun testMethods() = doTest(true)
    fun testClosures() = doTest(true)
    fun testGenerics() = doTest(true)
    fun testMaps() = doTest(true)
    fun testInterfaces() = doTest(true)
    fun testPointers() = doTest(true)
    fun testConcurrency() = doTest(true)
    fun testCurrentLanguageSurface() = doTest(true)

    fun testStarParenAndBracketOnNewLineStartStatements() {
        val file = parse("x := g()\n*p = a * b\ng() // note\n(*p).y = 1")

        assertEquals(4, PsiTreeUtil.findChildrenOfType(file, YarStatement::class.java).size)
    }

    fun testInterpolationNestsStringsAndBraces() {
        val file = parse("s := \"a \\\${b} \${f(\"x\${T{n: 1}.n}\")} \$c\"")

        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, YarStringLiteralExpr::class.java).size)
    }

    fun testRaceIsAnExpressionOnlyBeforeAResultType() {
        val file = parse("race := race[0]\nx := race []i32 {\n    spawn g()\n}")

        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, YarRaceExpr::class.java).size)
    }

    fun testSpawnIsAnExpression() {
        val file = parse("t := spawn g(1)\nj := Job{running: spawn fn() void {\n}()}\nspawn g(2)")

        assertEquals(3, PsiTreeUtil.findChildrenOfType(file, YarSpawnExpr::class.java).size)
    }

    fun testATestCanNeedServices() {
        assertNoErrors(createPsiFile("services", """
            package main
            test "reads" needs { fs.Read } {
            }
            test "generated" (value i32) needs { fs.Read, time.Clock } {
            }
        """.trimIndent()))
    }

    fun testMoveIsAModifierOnlyBeforeANamedParameter() {
        val file = createPsiFile("move", "package main\nfn f(move xs []i32, move i32) void {\n}")
        ensureParsed(file)
        assertNoErrors(file)

        val names = PsiTreeUtil.findChildrenOfType(file, YarParam::class.java).map { it.name }
        assertEquals(listOf("xs", "move"), names)
    }

    private fun parse(body: String) = createPsiFile("body", "package main\nfn f() void {\n$body\n}").also {
        ensureParsed(it)
        assertNoErrors(it)
    }

    private fun assertNoErrors(file: PsiFile) {
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
    }
}
