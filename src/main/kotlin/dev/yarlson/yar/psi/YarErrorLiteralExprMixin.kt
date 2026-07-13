package dev.yarlson.yar.psi

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiReference
import dev.yarlson.yar.references.YarReference

abstract class YarErrorLiteralExprMixin(node: ASTNode) : ASTWrapperPsiElement(node) {

    override fun getReference(): PsiReference? {
        val identifier = node.findChildByType(YarTypes.IDENTIFIER)?.psi ?: return null
        val offset = identifier.startOffsetInParent
        return YarReference(this, TextRange(offset, offset + identifier.textLength))
    }
}
