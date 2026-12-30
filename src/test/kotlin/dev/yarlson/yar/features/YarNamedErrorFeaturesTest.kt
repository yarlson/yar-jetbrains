package dev.yarlson.yar.features

import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.yarlson.yar.documentation.YarDocumentationProvider
import dev.yarlson.yar.navigation.YarFindUsagesProvider
import dev.yarlson.yar.psi.YarErrorDecl
import dev.yarlson.yar.psi.YarFile
import dev.yarlson.yar.psi.YarStructDecl
import dev.yarlson.yar.structure.YarStructureViewElement

class YarNamedErrorFeaturesTest : BasePlatformTestCase() {

    fun testNamedErrorsParticipateInCompletion() {
        myFixture.configureByText(
            "test.yar",
            """
            package main
            error InvalidInput
            fn fail() error {
                return error.<caret>
            }
            """.trimIndent()
        )

        val completions = myFixture.completeBasic().orEmpty().map { it.lookupString }

        assertContainsElements(completions, "InvalidInput")
    }

    fun testStdlibCompletionUsesCompilerOwnedImportPaths() {
        myFixture.configureByText(
            "test.yar",
            "package main\nimport \"<caret>\"",
        )

        val completions = myFixture.completeBasic().orEmpty().map { it.lookupString }

        assertContainsElements(completions, "std/strings", "std/http")
        assertFalse(completions.contains("strings"))
        assertFalse(completions.contains("http"))
    }

    fun testNamedErrorDocumentationIncludesVisibility() {
        myFixture.configureByText("test.yar", "package main\npub error Unavailable")
        val errorDecl = PsiTreeUtil.findChildOfType(myFixture.file, YarErrorDecl::class.java)!!

        val documentation = YarDocumentationProvider().generateDoc(errorDecl, errorDecl)

        assertEquals(
            "<pre>pub error Unavailable</pre><p><i>exported named error</i></p>",
            documentation,
        )
        assertEquals("error", YarFindUsagesProvider().getType(errorDecl))
    }

    fun testStructureViewIncludesNamedErrors() {
        myFixture.configureByText(
            "test.yar",
            """
            package main
            error InvalidInput
            struct Record {
                value i32
            }
            """.trimIndent()
        )

        val root = YarStructureViewElement(myFixture.file as YarFile)
        val values = root.children
            .map { it as YarStructureViewElement }
            .map { it.value }

        assertTrue(values.any { it is YarErrorDecl && it.name == "InvalidInput" })
        assertTrue(values.any { it is YarStructDecl && it.name == "Record" })
    }
}
