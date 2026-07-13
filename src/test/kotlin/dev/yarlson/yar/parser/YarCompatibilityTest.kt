package dev.yarlson.yar.parser

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.readText
import kotlin.streams.toList

class YarCompatibilityTest : BasePlatformTestCase() {

    fun testPinnedCompilerSyntaxSurfaceParsesWithoutErrors() {
        val fixtureRoot = System.getenv("YAR_COMPAT_FIXTURES") ?: return
        val sourceFiles = Files.walk(Path.of(fixtureRoot)).use { paths ->
            paths.filter { Files.isRegularFile(it) && it.extension == "yar" }
                .sorted()
                .toList()
        }

        assertFalse("No Yar compatibility fixtures found in $fixtureRoot", sourceFiles.isEmpty())
        for (sourceFile in sourceFiles) {
            val relativePath = Path.of(fixtureRoot).relativize(sourceFile).toString()
            val fixtureName = relativePath.replace('/', '_').replace('\\', '_')
            val psiFile = myFixture.configureByText(fixtureName, sourceFile.readText())
            val errors = PsiTreeUtil.collectElementsOfType(psiFile, PsiErrorElement::class.java)
            assertTrue(
                "$relativePath contains parser errors: ${errors.joinToString { "${it.errorDescription} at ${it.textRange}" }}",
                errors.isEmpty(),
            )
        }
    }
}
