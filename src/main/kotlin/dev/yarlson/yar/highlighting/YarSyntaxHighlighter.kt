package dev.yarlson.yar.highlighting

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import dev.yarlson.yar.lexer.YarLexerAdapter
import dev.yarlson.yar.psi.YarTokenSets
import dev.yarlson.yar.psi.YarTypes

class YarSyntaxHighlighter : SyntaxHighlighterBase() {

    override fun getHighlightingLexer(): Lexer = YarLexerAdapter()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> {
        return when {
            tokenType == YarTypes.TRUE_KW || tokenType == YarTypes.FALSE_KW -> BOOLEAN_KEYS
            tokenType == YarTypes.NIL_KW -> CONSTANT_BUILTIN_KEYS
            tokenType == YarTypes.FN_KW -> KEYWORD_FUNCTION_KEYS
            tokenType == YarTypes.PUB_KW -> KEYWORD_MODIFIER_KEYS
            tokenType == YarTypes.TASKGROUP_KW -> KEYWORD_COROUTINE_KEYS
            tokenType == YarTypes.MAP_KW || tokenType == YarTypes.CHAN_KW || tokenType == YarTypes.ERROR_KW -> BUILTIN_TYPE_KEYS
            tokenType in YarTokenSets.KEYWORDS -> KEYWORD_KEYS
            tokenType == YarTypes.INTEGER_LITERAL -> NUMBER_KEYS
            tokenType == YarTypes.CHAR_LITERAL -> CHARACTER_KEYS
            tokenType in YarTokenSets.STRING_PARTS -> STRING_KEYS
            tokenType == YarTypes.LINE_COMMENT -> COMMENT_KEYS
            tokenType == YarTypes.LPAREN || tokenType == YarTypes.RPAREN -> PAREN_KEYS
            tokenType == YarTypes.LBRACE || tokenType == YarTypes.RBRACE ||
                tokenType == YarTypes.INTERPOLATION_END -> BRACE_KEYS
            tokenType == YarTypes.LBRACKET || tokenType == YarTypes.RBRACKET || tokenType == YarTypes.PIPE -> BRACKET_KEYS
            tokenType == YarTypes.COMMA -> COMMA_KEYS
            tokenType == YarTypes.DOT -> DOT_KEYS
            tokenType == YarTypes.COLON -> COLON_KEYS
            tokenType == YarTypes.SEMICOLON -> SEMICOLON_KEYS
            isOperator(tokenType) -> OPERATOR_KEYS
            tokenType == TokenType.BAD_CHARACTER -> BAD_CHAR_KEYS
            else -> EMPTY_KEYS
        }
    }

    private fun isOperator(tokenType: IElementType): Boolean = tokenType in OPERATOR_TOKENS

    companion object {
        val KEYWORD = createTextAttributesKey("YAR_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
        val KEYWORD_FUNCTION = createTextAttributesKey("YAR_KEYWORD_FUNCTION", DefaultLanguageHighlighterColors.KEYWORD)
        val KEYWORD_COROUTINE = createTextAttributesKey("YAR_KEYWORD_COROUTINE", DefaultLanguageHighlighterColors.KEYWORD)
        val KEYWORD_MODIFIER = createTextAttributesKey("YAR_KEYWORD_MODIFIER", DefaultLanguageHighlighterColors.KEYWORD)
        val BUILTIN_TYPE = createTextAttributesKey("YAR_BUILTIN_TYPE", DefaultLanguageHighlighterColors.CLASS_NAME)
        val BOOLEAN = createTextAttributesKey("YAR_BOOLEAN", DefaultLanguageHighlighterColors.CONSTANT)
        val CONSTANT_BUILTIN = createTextAttributesKey("YAR_CONSTANT_BUILTIN", DefaultLanguageHighlighterColors.CONSTANT)
        val NUMBER = createTextAttributesKey("YAR_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
        val STRING = createTextAttributesKey("YAR_STRING", DefaultLanguageHighlighterColors.STRING)
        val CHARACTER = createTextAttributesKey("YAR_CHARACTER", DefaultLanguageHighlighterColors.STRING)
        val COMMENT = createTextAttributesKey("YAR_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
        val OPERATOR = createTextAttributesKey("YAR_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        val PARENTHESES = createTextAttributesKey("YAR_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES)
        val BRACES = createTextAttributesKey("YAR_BRACES", DefaultLanguageHighlighterColors.BRACES)
        val BRACKETS = createTextAttributesKey("YAR_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS)
        val COMMA = createTextAttributesKey("YAR_COMMA", DefaultLanguageHighlighterColors.COMMA)
        val DOT = createTextAttributesKey("YAR_DOT", DefaultLanguageHighlighterColors.DOT)
        val COLON = createTextAttributesKey("YAR_COLON", DefaultLanguageHighlighterColors.SEMICOLON)
        val SEMICOLON = createTextAttributesKey("YAR_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON)
        val BAD_CHARACTER = createTextAttributesKey("YAR_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER)

        private val KEYWORD_KEYS = arrayOf(KEYWORD)
        private val KEYWORD_FUNCTION_KEYS = arrayOf(KEYWORD_FUNCTION)
        private val KEYWORD_COROUTINE_KEYS = arrayOf(KEYWORD_COROUTINE)
        private val KEYWORD_MODIFIER_KEYS = arrayOf(KEYWORD_MODIFIER)
        private val BUILTIN_TYPE_KEYS = arrayOf(BUILTIN_TYPE)
        private val BOOLEAN_KEYS = arrayOf(BOOLEAN)
        private val CONSTANT_BUILTIN_KEYS = arrayOf(CONSTANT_BUILTIN)
        private val NUMBER_KEYS = arrayOf(NUMBER)
        private val STRING_KEYS = arrayOf(STRING)
        private val CHARACTER_KEYS = arrayOf(CHARACTER)
        private val COMMENT_KEYS = arrayOf(COMMENT)
        private val OPERATOR_KEYS = arrayOf(OPERATOR)
        private val PAREN_KEYS = arrayOf(PARENTHESES)
        private val BRACE_KEYS = arrayOf(BRACES)
        private val BRACKET_KEYS = arrayOf(BRACKETS)
        private val COMMA_KEYS = arrayOf(COMMA)
        private val DOT_KEYS = arrayOf(DOT)
        private val COLON_KEYS = arrayOf(COLON)
        private val SEMICOLON_KEYS = arrayOf(SEMICOLON)
        private val BAD_CHAR_KEYS = arrayOf(BAD_CHARACTER)
        private val EMPTY_KEYS = emptyArray<TextAttributesKey>()

        private val OPERATOR_TOKENS = setOf(
            YarTypes.EQ, YarTypes.COLON_ASSIGN,
            YarTypes.PLUS_EQ, YarTypes.MINUS_EQ, YarTypes.STAR_EQ, YarTypes.SLASH_EQ, YarTypes.PERCENT_EQ,
            YarTypes.AMP_EQ, YarTypes.PIPE_EQ, YarTypes.CARET_EQ, YarTypes.SHL_EQ, YarTypes.SHR_EQ, YarTypes.USHR_EQ,
            YarTypes.BANG, YarTypes.QUESTION,
            YarTypes.AMP, YarTypes.CARET, YarTypes.SHL, YarTypes.SHR, YarTypes.USHR, YarTypes.AT,
            YarTypes.PLUS, YarTypes.MINUS, YarTypes.STAR, YarTypes.SLASH, YarTypes.PERCENT,
            YarTypes.LT, YarTypes.GT, YarTypes.LT_EQ, YarTypes.GT_EQ,
            YarTypes.EQ_EQ, YarTypes.BANG_EQ,
            YarTypes.AMP_AMP, YarTypes.PIPE_PIPE,
        )
    }
}
