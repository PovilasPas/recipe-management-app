package com.povilaspas.recipemanagementapp.utils.services

import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.models.IngredientUnitConversionData

class ConversionResolutionService {
    fun resolveAllConversions(
        directConversions: List<IngredientUnitConversionData>
    ): List<IngredientUnitConversionData> {
        val conversionEdgesMap = directConversions.associate {
            (it.sourceDimension to it.targetDimension) to it
        }

        val adjacency = mutableMapOf<UnitDimensionsEnum, MutableSet<UnitDimensionsEnum>>()

        directConversions.forEach { conversion ->
            adjacency
                .getOrPut(conversion.sourceDimension) { mutableSetOf() }
                .add(conversion.targetDimension)

            adjacency
                .getOrPut(conversion.targetDimension) { mutableSetOf() }
                .add(conversion.sourceDimension)
        }

        val allConversions = directConversions.toMutableList()

        adjacency.keys.forEach { start ->
            val paths = runSearch(start, adjacency)
                .filter { path -> path.size > 1 }
                .filter { path -> path.first().first < path.last().second }

            for (path in paths) {
                var resolvedConversion: IngredientUnitConversionData? = null

                for (edge in path) {
                    val directConversion = conversionEdgesMap[edge]
                    val inverseConversion = conversionEdgesMap[edge.second to edge.first]

                    if (directConversion != null) {
                        if (resolvedConversion == null) {
                            resolvedConversion = IngredientUnitConversionData(
                                id = null,
                                ingredientId = directConversion.ingredientId,
                                targetDimension = directConversion.targetDimension,
                                targetUnit = directConversion.targetUnit,
                                targetAmount = directConversion.targetAmount,
                                sourceDimension = directConversion.sourceDimension,
                                sourceUnit = directConversion.sourceUnit,
                                sourceAmount = directConversion.sourceAmount,
                                directFactor = directConversion.directFactor,
                                inverseFactor = directConversion.inverseFactor,
                                isDirect = false
                            )
                        } else {
                            resolvedConversion = IngredientUnitConversionData(
                                id = null,
                                ingredientId = resolvedConversion.ingredientId,
                                targetDimension = directConversion.targetDimension,
                                targetUnit = directConversion.targetUnit,
                                targetAmount = resolvedConversion.targetAmount
                                        * resolvedConversion.targetUnit.baseFactor
                                        * directConversion.directFactor
                                        / directConversion.targetUnit.baseFactor,
                                sourceDimension = resolvedConversion.sourceDimension,
                                sourceUnit = resolvedConversion.sourceUnit,
                                sourceAmount = resolvedConversion.sourceAmount,
                                directFactor = resolvedConversion.directFactor
                                        * directConversion.directFactor,
                                inverseFactor = resolvedConversion.inverseFactor
                                        * directConversion.inverseFactor,
                                isDirect = false
                            )
                        }

                        continue
                    }

                    if (inverseConversion != null) {
                        if (resolvedConversion == null) {
                            resolvedConversion = IngredientUnitConversionData(
                                id = null,
                                ingredientId = inverseConversion.ingredientId,
                                targetDimension = inverseConversion.sourceDimension,
                                targetUnit = inverseConversion.sourceUnit,
                                targetAmount = inverseConversion.sourceAmount,
                                sourceDimension = inverseConversion.targetDimension,
                                sourceUnit = inverseConversion.targetUnit,
                                sourceAmount = inverseConversion.targetAmount,
                                directFactor = inverseConversion.inverseFactor,
                                inverseFactor = inverseConversion.directFactor,
                                isDirect = false
                            )
                        } else {
                            resolvedConversion = IngredientUnitConversionData(
                                id = null,
                                ingredientId = resolvedConversion.ingredientId,
                                targetDimension = inverseConversion.sourceDimension,
                                targetUnit = inverseConversion.sourceUnit,
                                targetAmount = resolvedConversion.targetAmount
                                        * resolvedConversion.targetUnit.baseFactor
                                        * inverseConversion.inverseFactor
                                        / inverseConversion.sourceUnit.baseFactor,
                                sourceDimension = resolvedConversion.sourceDimension,
                                sourceUnit = resolvedConversion.sourceUnit,
                                sourceAmount = resolvedConversion.sourceAmount,
                                directFactor = resolvedConversion.directFactor
                                        * inverseConversion.inverseFactor,
                                inverseFactor = resolvedConversion.inverseFactor
                                        * inverseConversion.directFactor,
                                isDirect = false
                            )
                        }

                        continue
                    }
                }

                if (resolvedConversion == null) {
                    continue
                }

                allConversions.add(resolvedConversion)
            }
        }

        return allConversions
    }

    private fun runSearch(
        start: UnitDimensionsEnum,
        adjacency: Map<UnitDimensionsEnum, Set<UnitDimensionsEnum>>
    ): List<List<Pair<UnitDimensionsEnum, UnitDimensionsEnum>>> {
        val queue = ArrayDeque<UnitDimensionsEnum>()
        val visited = mutableSetOf<UnitDimensionsEnum>()
        val parents = mutableMapOf<UnitDimensionsEnum, UnitDimensionsEnum>()

        queue.add(start)
        visited.add(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            for (next in adjacency[current].orEmpty()) {
                if (!visited.add(next)) {
                    continue
                }

                parents[next] = current
                queue.add(next)
            }
        }

        val paths = mutableListOf<List<Pair<UnitDimensionsEnum, UnitDimensionsEnum>>>()

        for (node in parents.keys) {
            val path = mutableListOf<Pair<UnitDimensionsEnum, UnitDimensionsEnum>>()

            var current = node

            while (true) {
                val previous = parents[current] ?: break

                path.add(Pair(previous, current))

                current = previous
            }

            path.reverse()
            paths.add(path)
        }

        return paths
    }
}