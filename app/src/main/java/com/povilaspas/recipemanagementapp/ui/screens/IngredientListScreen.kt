package com.povilaspas.recipemanagementapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NoPhotography
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.povilaspas.recipemanagementapp.ui.components.actionbar.DeleteActionBar
import com.povilaspas.recipemanagementapp.ui.components.actionbar.SearchActionBar
import com.povilaspas.recipemanagementapp.ui.components.menu.ActionsMenu
import com.povilaspas.recipemanagementapp.ui.components.menu.ActionsMenuItemData
import com.povilaspas.recipemanagementapp.ui.composables.rememberWindowBreakpoints
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.viewmodels.IngredientListViewModel


@Composable
fun IngredientListScreen(
    viewModel: IngredientListViewModel,
) {
    val ingredients = viewModel.ingredients.collectAsLazyPagingItems()
    val selected by viewModel.selected.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val isSelectionMode = selected.isNotEmpty()

    val breakpoints = rememberWindowBreakpoints()

    val numOfColumns = when {
        breakpoints.isXl -> 7
        breakpoints.isLg -> 6
        breakpoints.isMd -> 5
        breakpoints.isSm -> 4
        else -> 2
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        AnimatedContent(
            modifier = Modifier.fillMaxWidth(),
            targetState = isSelectionMode
        ) { selectionMode ->
            if (selectionMode) {
                DeleteActionBar(
                    title = "Items selected: ${selected.size}",
                    onSelectionDelete = viewModel::onSelectionDelete,
                    onSelectionCancel = viewModel::onSelectionCancel
                )
            } else {
                SearchActionBar(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    actions = {
                        ActionsMenu(
                            actions = listOf(
                                ActionsMenuItemData(
                                    title = { Text(text = "Add ingredient") },
                                    icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
                                    onClick = viewModel::onIngredientAddButtonClick
                                )
                            )
                        )
                    }
                )
            }
        }

        LazyVerticalGrid(
            modifier = Modifier.fillMaxWidth().weight(1f),
            columns = GridCells.Fixed(numOfColumns),
            contentPadding = PaddingValues(ExtendedTheme.spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
        ) {
            items(ingredients.itemCount) { index ->
                ingredients[index]?.let { ingredient ->
                    Box {
                        Card(
                            modifier = Modifier
                                .combinedClickable(
                                    onClick = {
                                        viewModel.onIngredientCardClick(ingredient)
                                    },
                                    onLongClick = {
                                        viewModel.onIngredientCardLongClick(ingredient)
                                    }
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(ExtendedTheme.spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.xs)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (ingredient.image != null) {
                                        AsyncImage(
                                            model = ingredient.image.uri,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Fit
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.NoPhotography,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Text(
                                    text = ingredient.ingredient.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (ingredient.ingredient.id in selected) {
                            Icon(
                                imageVector = Icons.Default.RemoveCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = ExtendedTheme.spacing.sm, y = -ExtendedTheme.spacing.sm)
                                    .size(ExtendedTheme.dimensions.iconLg)
                                    .background(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}