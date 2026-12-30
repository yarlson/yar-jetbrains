package dev.yarlson.yar.highlighting

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import dev.yarlson.yar.YarIcons
import javax.swing.Icon

class YarColorSettingsPage : ColorSettingsPage {

    override fun getIcon(): Icon = YarIcons.FILE

    override fun getHighlighter(): SyntaxHighlighter = YarSyntaxHighlighter()

    override fun getDemoText(): String = DEMO_TEXT

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey> =
        ADDITIONAL_TAGS

    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = DESCRIPTORS

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY

    override fun getDisplayName(): String = "Yar"

    companion object {
        private val DESCRIPTORS = arrayOf(
            AttributesDescriptor("Keyword", YarSyntaxHighlighter.KEYWORD),
            AttributesDescriptor("Function keyword", YarSyntaxHighlighter.KEYWORD_FUNCTION),
            AttributesDescriptor("Coroutine keyword", YarSyntaxHighlighter.KEYWORD_COROUTINE),
            AttributesDescriptor("Modifier keyword", YarSyntaxHighlighter.KEYWORD_MODIFIER),
            AttributesDescriptor("Built-in type", YarSyntaxHighlighter.BUILTIN_TYPE),
            AttributesDescriptor("Boolean", YarSyntaxHighlighter.BOOLEAN),
            AttributesDescriptor("Built-in constant", YarSyntaxHighlighter.CONSTANT_BUILTIN),
            AttributesDescriptor("Number", YarSyntaxHighlighter.NUMBER),
            AttributesDescriptor("String", YarSyntaxHighlighter.STRING),
            AttributesDescriptor("String escape", YarAnnotator.STRING_ESCAPE),
            AttributesDescriptor("Character", YarSyntaxHighlighter.CHARACTER),
            AttributesDescriptor("Line comment", YarSyntaxHighlighter.COMMENT),
            AttributesDescriptor("Operator", YarSyntaxHighlighter.OPERATOR),
            AttributesDescriptor("Parentheses", YarSyntaxHighlighter.PARENTHESES),
            AttributesDescriptor("Braces", YarSyntaxHighlighter.BRACES),
            AttributesDescriptor("Brackets", YarSyntaxHighlighter.BRACKETS),
            AttributesDescriptor("Comma", YarSyntaxHighlighter.COMMA),
            AttributesDescriptor("Dot", YarSyntaxHighlighter.DOT),
            AttributesDescriptor("Colon", YarSyntaxHighlighter.COLON),
            AttributesDescriptor("Semicolon", YarSyntaxHighlighter.SEMICOLON),
            AttributesDescriptor("Namespace", YarAnnotator.NAMESPACE),
            AttributesDescriptor("Import path", YarAnnotator.PATH_STRING),
            AttributesDescriptor("Type name", YarAnnotator.TYPE_NAME),
            AttributesDescriptor("Type parameter", YarAnnotator.TYPE_PARAMETER),
            AttributesDescriptor("Function name", YarAnnotator.FUNCTION_NAME),
            AttributesDescriptor("Method name", YarAnnotator.FUNCTION_METHOD),
            AttributesDescriptor("Function call", YarAnnotator.FUNCTION_CALL),
            AttributesDescriptor("Method call", YarAnnotator.FUNCTION_METHOD_CALL),
            AttributesDescriptor("Built-in function", YarAnnotator.FUNCTION_BUILTIN),
            AttributesDescriptor("Parameter", YarAnnotator.PARAMETER),
            AttributesDescriptor("Variable", YarAnnotator.VARIABLE),
            AttributesDescriptor("Field", YarAnnotator.FIELD),
            AttributesDescriptor("Constant", YarAnnotator.CONSTANT),
        )

        private val ADDITIONAL_TAGS = mapOf(
            "namespace" to YarAnnotator.NAMESPACE,
            "path" to YarAnnotator.PATH_STRING,
            "typeName" to YarAnnotator.TYPE_NAME,
            "builtinType" to YarAnnotator.BUILTIN_TYPE,
            "typeParam" to YarAnnotator.TYPE_PARAMETER,
            "funcName" to YarAnnotator.FUNCTION_NAME,
            "methodName" to YarAnnotator.FUNCTION_METHOD,
            "funcCall" to YarAnnotator.FUNCTION_CALL,
            "methodCall" to YarAnnotator.FUNCTION_METHOD_CALL,
            "builtinFunc" to YarAnnotator.FUNCTION_BUILTIN,
            "param" to YarAnnotator.PARAMETER,
            "variable" to YarAnnotator.VARIABLE,
            "field" to YarAnnotator.FIELD,
            "constant" to YarAnnotator.CONSTANT,
            "escape" to YarAnnotator.STRING_ESCAPE,
            "modifier" to YarAnnotator.KEYWORD_MODIFIER,
        )

        private val DEMO_TEXT = """
package <namespace>main</namespace>

import <path>"strings"</path>

// A simple struct with fields
<modifier>pub</modifier> struct <typeName>User</typeName>[<typeParam>T</typeParam>] {
    <field>name</field> <builtinType>str</builtinType>
    <field>age</field> <builtinType>i32</builtinType>
    <field>payload</field> <typeParam>T</typeParam>
}

enum <typeName>Status</typeName> {
    <typeName>Active</typeName>
    <typeName>Inactive</typeName> { <field>reason</field> <builtinType>str</builtinType> }
}

interface <typeName>Greeter</typeName> {
    <methodName>greet</methodName>(<param>name</param> <builtinType>str</builtinType>) !<builtinType>str</builtinType>
}

fn (<param>u</param> <typeName>User</typeName>[<builtinType>str</builtinType>]) <funcName>greet</funcName>(<param>name</param> <builtinType>str</builtinType>) !<builtinType>str</builtinType> {
    if <namespace>strings</namespace>.<methodCall>contains</methodCall>(<param>name</param>, " ") {
        return error.<constant>InvalidName</constant>
    }
    return <param>u</param>.<field>name</field> + ": hello, " + <param>name</param>
}

fn <funcName>classify</funcName>(<param>ch</param> <builtinType>i32</builtinType>) <builtinType>str</builtinType> {
    // Character literals produce i32 values
    if <param>ch</param> >= 'a' && <param>ch</param> <= 'z' {
        return "lower"
    }
    return "other"
}

<modifier>pub</modifier> fn <funcName>main</funcName>() <builtinType>i32</builtinType> {
    ch := chan[<builtinType>i32</builtinType>]
    queue := <builtinFunc>chan_new</builtinFunc>[<builtinType>i32</builtinType>](1)
    scores := map[<builtinType>str</builtinType>]<builtinType>i32</builtinType>{<field>"alice"</field>: 1}
    user := <typeName>User</typeName>[<builtinType>str</builtinType>]{<field>name</field>: "Alice", <field>age</field>: 30, <field>payload</field>: "x"}
    msg := user.<methodCall>greet</methodCall>("Bob") or |<variable>err</variable>| {
        <builtinFunc>print</builtinFunc>("error<escape>\n</escape>")
        return 1
    }
    <builtinFunc>print</builtinFunc>(msg)
    taskgroup <builtinType>void</builtinType> {
        spawn <builtinFunc>print</builtinFunc>(msg)
    }
    // Implicit pointer dereference: p.field works for *Struct
    p := &<typeName>User</typeName>[<builtinType>str</builtinType>]{<field>name</field>: "Bob", <field>age</field>: 25, <field>payload</field>: "y"}
    <builtinFunc>print</builtinFunc>(p.<field>name</field>)
    return 0
}
""".trimIndent()
    }
}
