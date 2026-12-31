package dev.yarlson.yar.highlighting

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.IElementType
import dev.yarlson.yar.psi.*
import dev.yarlson.yar.references.YarReference

class YarAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        when (element) {
            is YarPackageDecl -> highlightDeclName(element.identifier, NAMESPACE, holder)
            is YarImportDecl -> highlightDeclName(element.stringLiteral, PATH_STRING, holder)
            is YarAttribute -> highlightDeclName(element.identifier, ATTRIBUTE, holder)
            is YarMoveModifier -> highlight(element, KEYWORD_MODIFIER, holder)
            is YarNeedsClause, is YarTestDecl, is YarProvideStmt, is YarAssertStmt ->
                highlight(element.firstChild, YarSyntaxHighlighter.KEYWORD, holder)
            is YarRaceExpr -> highlight(element.firstChild, YarSyntaxHighlighter.KEYWORD_COROUTINE, holder)
            is YarStructDecl -> highlightDeclName(element.identifier, TYPE_NAME, holder)
            is YarInterfaceDecl -> highlightDeclName(element.identifier, TYPE_NAME, holder)
            is YarEnumDecl -> highlightDeclName(element.identifier, TYPE_NAME, holder)
            is YarErrorDecl -> highlightDeclName(element.identifier, CONSTANT, holder)
            is YarFunctionDecl -> highlightFunctionDecl(element, holder)
            is YarEnumCase -> highlightDeclName(element.identifier, TYPE_NAME, holder)
            is YarParam -> highlightDeclName(element.identifier, PARAMETER, holder)
            is YarTypeParam -> highlightDeclName(element.identifier, TYPE_PARAMETER, holder)
            is YarStructField -> highlightDeclName(element.identifier, FIELD, holder)
            is YarEnumCaseField -> highlightDeclName(element.identifier, FIELD, holder)
            is YarInterfaceMethod -> highlightDeclName(element.identifier, FUNCTION_METHOD, holder)
            is YarReceiver -> highlightDeclName(element.identifier, PARAMETER, holder)
            is YarErrorLiteralExpr -> highlightErrorLiteral(element, holder)
            is YarErrorType -> highlightChildToken(element, YarTypes.ERROR_KW, BUILTIN_TYPE, holder)
            is YarPubModifier -> highlight(element, KEYWORD_MODIFIER, holder)
            is YarNamedType -> highlightNamedType(element, holder)
            is YarStructLiteralExpr -> highlightStructLiteralType(element, holder)
            is YarFieldInit -> highlightDeclName(element.identifier, FIELD, holder)
            is YarMapEntry -> highlightMapKey(element, holder)
            is YarMatchArm -> highlightMatchArm(element, holder)
            is YarHandleSuffix -> highlightDeclName(element.identifier, VARIABLE, holder)
            is YarReturnStmt -> highlightChildToken(element, YarTypes.RETURN_KW, YarSyntaxHighlighter.KEYWORD, holder)
            is YarBreakStmt -> highlight(element, YarSyntaxHighlighter.KEYWORD, holder)
            is YarContinueStmt -> highlight(element, YarSyntaxHighlighter.KEYWORD, holder)
            is YarSpawnExpr -> highlight(element.firstChild, YarSyntaxHighlighter.KEYWORD, holder)
            is YarDotAccess -> highlightDotAccess(element, holder)
            is YarPostfixExpr -> {
                highlightPackagePrefix(element, holder)
                highlightCallTargets(element, holder)
            }
            else -> if (element.node.elementType in YarTokenSets.STRINGS) highlightEscapes(element, holder)
        }
    }

    private fun highlightFunctionDecl(decl: YarFunctionDecl, holder: AnnotationHolder) {
        highlightDeclName(decl.identifier, FUNCTION_NAME, holder)
    }

    private fun highlightErrorLiteral(element: YarErrorLiteralExpr, holder: AnnotationHolder) {
        highlightChildToken(element, YarTypes.ERROR_KW, BUILTIN_TYPE, holder)
        highlightDeclName(element.identifier, CONSTANT, holder)
    }

    private fun highlightDotAccess(element: YarDotAccess, holder: AnnotationHolder) {
        val key = when {
            element.reference?.resolve() is YarErrorDecl -> CONSTANT
            element.identifier?.text?.first()?.isUpperCase() == true -> TYPE_NAME
            else -> FIELD
        }
        highlightDeclName(element.identifier, key, holder)
    }

    private fun highlightNamedType(element: YarNamedType, holder: AnnotationHolder) {
        highlightQualifiedTypeIdentifiers(element.qualifiedName, holder)
    }

    private fun highlightStructLiteralType(element: YarStructLiteralExpr, holder: AnnotationHolder) {
        highlightQualifiedTypeIdentifiers(element.qualifiedName, holder)
    }

    private fun highlightQualifiedTypeIdentifiers(qualifiedName: YarQualifiedName?, holder: AnnotationHolder) {
        if (qualifiedName == null) return
        val identifiers = qualifiedName.node.getChildren(null)
            .filter { it.elementType == YarTypes.IDENTIFIER }
        val file = qualifiedName.containingFile as? YarFile
        for ((index, identifier) in identifiers.withIndex()) {
            val ident = identifier.psi
            val isPackage = index == 0 && identifiers.size > 1 &&
                file != null && YarReference.hasImport(file, ident.text)
            val key = when {
                isPackage -> NAMESPACE
                ident.text in BUILTIN_TYPES -> BUILTIN_TYPE
                else -> TYPE_NAME
            }
            highlight(ident, key, holder)
        }
    }

    private fun highlightMapKey(element: YarMapEntry, holder: AnnotationHolder) {
        val keyExpression = element.expressionList.firstOrNull() ?: return
        highlight(keyExpression, FIELD, holder)
    }

    private fun highlightMatchArm(element: YarMatchArm, holder: AnnotationHolder) {
        element.qualifiedName?.let { qualifiedName ->
            highlightQualifiedTypeIdentifiers(qualifiedName, holder)
        }
        highlightDeclName(element.identifier, VARIABLE, holder)
    }

    private fun highlightPackagePrefix(postfix: YarPostfixExpr, holder: AnnotationHolder) {
        val children = postfix.children
        if (children.getOrNull(1) !is YarDotAccess) return
        val prefix = (children[0] as? YarPrimaryExpr)?.identExpr ?: return
        val file = postfix.containingFile as? YarFile ?: return
        if (YarReference.hasImport(file, prefix.text) && prefix.reference?.resolve() == null) {
            highlight(prefix, NAMESPACE, holder)
        }
    }

    private fun highlightEscapes(token: PsiElement, holder: AnnotationHolder) {
        for (match in ESCAPE.findAll(token.text)) {
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange.from(token.textRange.startOffset + match.range.first, match.value.length))
                .textAttributes(STRING_ESCAPE)
                .create()
        }
    }

    private fun highlightCallTargets(postfix: YarPostfixExpr, holder: AnnotationHolder) {
        val children = postfix.children
        for (i in children.indices) {
            if (children[i] !is YarCallArgs) continue
            val target = callTargetBefore(children, i) ?: continue
            when (target) {
                is YarDotAccess -> {
                    val ident = target.identifier ?: continue
                    highlight(ident, FUNCTION_METHOD_CALL, holder)
                }
                is YarPrimaryExpr -> {
                    val identExpr = target.identExpr ?: continue
                    val key = if (identExpr.text in BUILTIN_FUNCTIONS) FUNCTION_BUILTIN else FUNCTION_CALL
                    highlight(identExpr, key, holder)
                }
            }
        }
    }

    private fun callTargetBefore(children: Array<PsiElement>, callIndex: Int): PsiElement? {
        var index = callIndex - 1
        while (index >= 0 && children[index] is YarTypeArgList) {
            index--
        }
        return children.getOrNull(index)
    }

    private fun highlightDeclName(ident: PsiElement?, key: TextAttributesKey, holder: AnnotationHolder) {
        if (ident == null) return
        highlight(ident, key, holder)
    }

    private fun highlightChildToken(
        element: PsiElement,
        tokenType: IElementType,
        key: TextAttributesKey,
        holder: AnnotationHolder,
    ) {
        val child = element.node.findChildByType(tokenType)?.psi ?: return
        highlight(child, key, holder)
    }

    private fun highlight(element: PsiElement, key: TextAttributesKey, holder: AnnotationHolder) {
        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
            .range(element)
            .textAttributes(key)
            .create()
    }

    companion object {
        val NAMESPACE = createTextAttributesKey("YAR_NAMESPACE", DefaultLanguageHighlighterColors.CLASS_NAME)
        val PATH_STRING = createTextAttributesKey("YAR_PATH_STRING", DefaultLanguageHighlighterColors.STRING)
        val TYPE_NAME = createTextAttributesKey("YAR_TYPE_NAME", DefaultLanguageHighlighterColors.CLASS_NAME)
        val BUILTIN_TYPE = createTextAttributesKey("YAR_SEMANTIC_BUILTIN_TYPE", YarSyntaxHighlighter.BUILTIN_TYPE)
        val TYPE_PARAMETER = createTextAttributesKey("YAR_TYPE_PARAMETER", DefaultLanguageHighlighterColors.CLASS_NAME)
        val FUNCTION_NAME = createTextAttributesKey("YAR_FUNCTION_NAME", DefaultLanguageHighlighterColors.FUNCTION_DECLARATION)
        val FUNCTION_METHOD = createTextAttributesKey("YAR_FUNCTION_METHOD", DefaultLanguageHighlighterColors.FUNCTION_DECLARATION)
        val FUNCTION_CALL = createTextAttributesKey("YAR_FUNCTION_CALL", DefaultLanguageHighlighterColors.FUNCTION_CALL)
        val FUNCTION_METHOD_CALL = createTextAttributesKey("YAR_FUNCTION_METHOD_CALL", DefaultLanguageHighlighterColors.FUNCTION_CALL)
        val FUNCTION_BUILTIN = createTextAttributesKey("YAR_FUNCTION_BUILTIN", DefaultLanguageHighlighterColors.KEYWORD)
        val STRING_ESCAPE = createTextAttributesKey("YAR_STRING_ESCAPE", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE)
        val PARAMETER = createTextAttributesKey("YAR_PARAMETER", DefaultLanguageHighlighterColors.PARAMETER)
        val VARIABLE = createTextAttributesKey("YAR_VARIABLE", DefaultLanguageHighlighterColors.LOCAL_VARIABLE)
        val FIELD = createTextAttributesKey("YAR_FIELD", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
        val CONSTANT = createTextAttributesKey("YAR_CONSTANT", DefaultLanguageHighlighterColors.CONSTANT)
        val ATTRIBUTE = createTextAttributesKey("YAR_ATTRIBUTE", DefaultLanguageHighlighterColors.METADATA)
        val KEYWORD_MODIFIER = createTextAttributesKey("YAR_SEMANTIC_KEYWORD_MODIFIER", YarSyntaxHighlighter.KEYWORD_MODIFIER)

        private val ESCAPE = Regex("""\\.|\$\{""")
        private val BUILTIN_TYPES = setOf("bool", "i32", "i64", "str", "void", "noreturn", "error", "task")
        private val BUILTIN_FUNCTIONS = setOf(
            "print",
            "panic",
            "len",
            "append",
            "has",
            "delete",
            "keys",
            "to_str",
            "chr",
            "i32_to_i64",
            "i64_to_i32",
            "sb_new",
            "sb_write",
            "sb_string",
            "sb_finish",
            "sb_discard",
            "clone",
            "chan_new",
            "chan_send",
            "chan_recv",
            "chan_close",
        )
    }
}
