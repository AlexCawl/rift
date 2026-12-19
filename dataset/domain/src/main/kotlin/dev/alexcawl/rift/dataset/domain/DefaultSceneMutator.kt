package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.domain.components.*
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.MutationTarget
import dev.alexcawl.rift.dataset.mutator.annotations.collectMutation
import kotlin.random.Random

private val factories = listOf<context(MutationScope) (Long) -> UiElement>(
    { UiBox(it, strength = 0) },
    { UiButton(it, strength = 0) },
    { UiCard(it, strength = 0) },
    { UiCheckbox(it, strength = 0) },
    { UiColumn(it, strength = 0) },
    { UiIcon(it, strength = 0) },
    { UiImage(it, strength = 0) },
    { UiRow(it, strength = 0) },
    { UiSwitch(it, strength = 0) },
    { UiText(it, strength = 0) },
)

class DefaultSceneMutator : SceneMutator {
    context(scope: MutationScope)
    override fun mutate(original: UiScene, targets: List<MutationTarget>, seed: Long, strength: Int): List<UiScene> =
        targets.map { target ->
            val node = original.requireElement(target.targetId)
            val localSeed = node.id.fold(seed) { acc, c -> 31L * acc + c.code }
            when (target.mutation) {
                Mutation.Add -> original.insert(node, Random(localSeed), strength)
                Mutation.Remove -> collectMutation(node.id) { original.replace(node.id, null) }
                Mutation.Modify -> collectMutation(node.id) {
                    original.replace(node.id, modify(node, localSeed, strength))
                }
            }
        }

    context(_: MutationScope)
    private fun UiScene.insert(parent: UiElement, random: Random, strength: Int): UiScene {
        require(parent is UiContainer) { "Target '${parent.id}' must be a container" }
        val factory = factories.random(random)
        val ids = requireNotNull(root).walk().map { it.id }.toSet()
        val (seed, child) = context(MutationScope.Empty) {
            generateSequence { random.nextLong() }
                .map { it to factory(it) }
                .first { (_, node) -> node.id !in ids }
        }
        return collectMutation(child.id) {
            val inserted = modify(child, seed, strength)
            val children = buildList {
                addAll(parent.children)
                add(random.nextInt(size + 1), inserted)
            }
            replace(parent.id, parent.withChildren(children))
        }
    }

    context(_: MutationScope)
    private fun modify(node: UiElement, seed: Long, strength: Int): UiElement = when (node) {
        is UiBox -> node.mutate(seed, strength)
        is UiButton -> node.mutate(seed, strength)
        is UiCard -> node.mutate(seed, strength)
        is UiCheckbox -> node.mutate(seed, strength)
        is UiColumn -> node.mutate(seed, strength)
        is UiIcon -> node.mutate(seed, strength)
        is UiImage -> node.mutate(seed, strength)
        is UiRow -> node.mutate(seed, strength)
        is UiSwitch -> node.mutate(seed, strength)
        is UiText -> node.mutate(seed, strength)
    }
}
