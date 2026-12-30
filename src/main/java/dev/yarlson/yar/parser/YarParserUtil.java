package dev.yarlson.yar.parser;

import com.intellij.lang.PsiBuilder;
import com.intellij.lang.parser.GeneratedParserUtilBase;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import dev.yarlson.yar.psi.YarTypes;

public class YarParserUtil extends GeneratedParserUtilBase {

    /** True when no line break separates the current token from the token before it. */
    public static boolean sameLine(PsiBuilder builder, int level) {
        CharSequence text = builder.getOriginalText();
        int end = builder.rawTokenTypeStart(0);
        for (int step = -1; ; step--) {
            IElementType type = builder.rawLookup(step);
            if (type != TokenType.WHITE_SPACE && type != YarTypes.LINE_COMMENT) {
                return true;
            }
            int start = builder.rawTokenTypeStart(step);
            for (int offset = start; offset < end; offset++) {
                if (text.charAt(offset) == '\n') {
                    return false;
                }
            }
            end = start;
        }
    }
}
