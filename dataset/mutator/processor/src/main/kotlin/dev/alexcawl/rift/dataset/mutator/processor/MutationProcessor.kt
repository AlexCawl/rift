package dev.alexcawl.rift.dataset.mutator.processor

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.*
import com.google.devtools.ksp.symbol.*
import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.ksp.*

private const val domain = "dev.alexcawl.rift.dataset.domain"
private const val engine = "dev.alexcawl.rift.dataset.mutator.engine"
private const val annotationPackage = "dev.alexcawl.rift.dataset.mutator.annotations"

class MutationProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor = MutationProcessor(environment)
}

private class MutationProcessor(private val env: SymbolProcessorEnvironment) : SymbolProcessor {
    private var generated = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        if (generated) return emptyList()
        fun type(name: String) = requireNotNull(resolver.getClassDeclarationByName(name))
        val fieldType = type("$engine.MutationField")
        if (fieldType.origin != Origin.KOTLIN) return emptyList()
        val contract = type("$annotationPackage.Mutator")
        val root = type("$domain.components.UiElement")
        val style = type("$domain.UiStyle")
        val nodes = root.leaves().sortedBy { it.simpleName.asString() }
        val copy = FunSpec.builder("copyNode").addModifiers(KModifier.INTERNAL)
            .receiver(root.toClassName()).addParameter("id", STRING).returns(root.toClassName())
            .beginControlFlow("return when (this)")
        for (node in nodes) copy.addStatement("is %T -> copy(id = id)", node.toClassName())

        val fields = FunSpec.builder("mutationFields")
            .returns(LIST.parameterizedBy(fieldType.toClassName().parameterizedBy(STAR, STAR)))
            .addCode("return listOf(\n")
        val keys = mutableSetOf<String>()
        for (node in nodes + style) {
            val name = node.simpleName.asString()
            if (Modifier.DATA !in node.modifiers || node.annotation("Mutatable") == null) {
                env.logger.error("$name must be a @Mutatable data class", node)
                continue
            }
            val isStyle = node == style
            val owner = if (isStyle) root else node
            val prefix = if (isStyle) "" else name.removePrefix("Ui").replaceFirstChar(Char::lowercase) + "."
            for (param in node.primaryConstructor!!.parameters) {
                val field = param.name!!.asString()
                if (!isStyle && (!param.isVar || field in setOf("id", "children", "style"))) continue
                val handler = param.annotation("MutateWith")?.arguments?.single()?.value as? KSType
                if (param.annotation("IgnoreMutation") != null) {
                    if (handler != null) env.logger.error("$name.$field cannot have both @MutateWith and @IgnoreMutation", param)
                    continue
                }
                if (handler == null) {
                    env.logger.error("$name.$field requires @MutateWith or @IgnoreMutation", param)
                    continue
                }
                val expected = contract.asType(listOf(resolver.getTypeArgument(param.type, Variance.INVARIANT)))
                if ((handler.declaration as? KSClassDeclaration)?.classKind != ClassKind.OBJECT || !expected.isAssignableFrom(handler)) {
                    env.logger.error("$name.$field requires an object implementing Mutator<${param.type.toTypeName()}>", param)
                    continue
                }
                val key = prefix + field
                if (!keys.add(key)) {
                    env.logger.error("Duplicate mutation field '$key'", param)
                    continue
                }
                val read = CodeBlock.of(if (isStyle) "it.style.%N" else "it.%N", field)
                val write = CodeBlock.of(if (isStyle) "style = style.copy(%N = it)" else "%N = it", field)
                fields.addCode("  %T(%S, %T::class.java, { %L }, %T, { %L }),\n",
                    fieldType.toClassName(), key, owner.toClassName(), read, handler.toTypeName(), write)
            }
        }
        FileSpec.builder(engine, "GeneratedMutations")
            .addFunction(copy.endControlFlow().build())
            .addFunction(fields.addCode(")\n").build())
            .build().writeTo(env.codeGenerator, Dependencies.ALL_FILES)
        generated = true
        return emptyList()
    }

    private fun KSAnnotated.annotation(name: String) =
        annotations.firstOrNull { it.annotationType.resolve().declaration.qualifiedName?.asString() == "$annotationPackage.$name" }

    private fun KSClassDeclaration.leaves(): List<KSClassDeclaration> =
        if (Modifier.SEALED in modifiers) getSealedSubclasses().flatMap { it.leaves() }.toList() else listOf(this)
}
