package dev.alexcawl.rift.dataset.mutator.processor

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.*
import com.google.devtools.ksp.symbol.*
import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.ksp.*

private const val domain = "dev.alexcawl.rift.dataset.domain"
private const val annotationPackage = "dev.alexcawl.rift.dataset.mutator.annotations"
private const val engine = "dev.alexcawl.rift.dataset.mutator.engine"
private val accessorType = ClassName(engine, "MutationAccessor")
private val scopeType = ClassName(annotationPackage, "MutationScope")
private val compositeType = ClassName(engine, "CompositeMutator")

class MutationProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor = MutationProcessor(environment)
}

private class MutationProcessor(private val env: SymbolProcessorEnvironment) : SymbolProcessor {
    @OptIn(ExperimentalKotlinPoetApi::class)
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val sources = resolver.getNewFiles().toSet()
        val components = resolver.getClassDeclarationByName("$domain.components.UiElement")?.leaves().orEmpty()
        val annotated = resolver.getSymbolsWithAnnotation("$annotationPackage.Mutatable")
            .filterIsInstance<KSClassDeclaration>()
        val contract = requireNotNull(resolver.getClassDeclarationByName("$annotationPackage.Mutator"))
        for (node in (components + annotated).distinct()) {
            val source = node.containingFile ?: continue
            if (source !in sources) continue
            val type = node.toClassName()
            val name = type.simpleName
            if (Modifier.DATA !in node.modifiers || node.annotation("Mutatable") == null) {
                env.logger.error("$name must be a @Mutatable data class", node)
                continue
            }
            val component = node in components
            val accessorTypeForNode = accessorType.parameterizedBy(type, STAR)
            val accessors = CodeBlock.builder().add("listOf<%T>(\n", accessorTypeForNode)
            for (param in node.primaryConstructor!!.parameters) {
                val field = param.name!!.asString()
                if (!param.isVal) {
                    env.logger.error("$name.$field must be a val", param)
                    continue
                }
                val handler = param.annotation("MutateWith")?.arguments?.single()?.value as? KSType
                if (param.annotation("IgnoreMutation") != null) {
                    if (handler != null) env.logger.error("$name.$field cannot have both @MutateWith and @IgnoreMutation", param)
                    continue
                }
                val fieldMutator = if (handler != null) {
                    val expected = contract.asType(listOf(resolver.getTypeArgument(param.type, Variance.INVARIANT)))
                    if ((handler.declaration as? KSClassDeclaration)?.classKind != ClassKind.OBJECT || !expected.isAssignableFrom(handler)) {
                        env.logger.error("$name.$field requires an object implementing Mutator<${param.type.toTypeName()}>", param)
                        continue
                    }
                    handler.toTypeName()
                } else {
                    val nested = param.type.resolve()
                    val child = nested.declaration as? KSClassDeclaration
                    if (nested.isMarkedNullable || child?.annotation("Mutatable") == null) {
                        env.logger.error("$name.$field requires @MutateWith or @IgnoreMutation", param)
                        continue
                    }
                    child.toClassName().mutator()
                }
                accessors.add("  %T(%S, %T, %T::%N) { copy(%N = it) },\n",
                    accessorType, "$name.$field", fieldMutator, type, field, field)
            }
            accessors.add(")")
            val mutator = type.mutator()
            val implementation = TypeSpec.objectBuilder(mutator)
                .superclass(compositeType.parameterizedBy(type))
                .addSuperclassConstructorParameter("accessors = %L", accessors.build())
                .build()
            val file = FileSpec.builder(type.packageName, "${name}Mutations").addType(implementation)
            val defaults = when {
                !component -> CodeBlock.of("")
                name == "UiText" -> CodeBlock.of("id = %S + seed, text = %S", "$name-", "Rift")
                else -> CodeBlock.of("id = %S + seed", "$name-")
            }
            file.addFunction(FunSpec.builder(name)
                .contextParameter(scopeType)
                .addParameter("seed", LONG).addParameter("strength", INT).returns(type)
                .addStatement("return %T(%L).mutate(seed, strength)", type, defaults)
                .build())
            file.addFunction(FunSpec.builder("mutate").receiver(type)
                .contextParameter(scopeType)
                .addParameter("seed", LONG).addParameter("strength", INT).returns(type)
                .addStatement("return %T.mutate(this, seed, strength)", mutator).build())
            file.build().writeTo(env.codeGenerator, Dependencies(aggregating = false, source))
        }
        return emptyList()
    }

    private fun ClassName.mutator() = peerClass("${simpleName}Mutator")

    private fun KSAnnotated.annotation(name: String) =
        annotations.firstOrNull { it.annotationType.resolve().declaration.qualifiedName?.asString() == "$annotationPackage.$name" }

    private fun KSClassDeclaration.leaves(): List<KSClassDeclaration> =
        if (Modifier.SEALED in modifiers) getSealedSubclasses().flatMap { it.leaves() }.toList() else listOf(this)
}
