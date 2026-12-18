package com.povilaspas.recipemanagementapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.povilaspas.recipemanagementapp.data.models.IngredientUnitConversionData
import com.povilaspas.recipemanagementapp.ui.components.actionbar.ActionBar
import com.povilaspas.recipemanagementapp.ui.icons.ArrowRange
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.viewmodels.ConversionListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversionListScreen(viewModel: ConversionListViewModel) {
    val conversions by viewModel.conversions.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ActionBar(
                content = {
                    Text(
                        text = "Conversions",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                },
                actions = {
                    IconButton(
                        onClick = viewModel::onConversionAddButtonClick,
                        modifier = Modifier.size(ExtendedTheme.dimensions.iconButtonLg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(ExtendedTheme.dimensions.iconLg)
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                itemsIndexed(
                    items = conversions,
                ) { index: Int, conversion: IngredientUnitConversionData ->

                    ListItem(
                        modifier = Modifier.height(IntrinsicSize.Min),
                        overlineContent = {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = when {
                                        conversion.id == null -> "Transitive".uppercase()
                                        else -> "Direct".uppercase()
                                    }
                                )
                            }
                        },
                        trailingContent = {
                            Row(
                                modifier = Modifier.fillMaxHeight(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        conversion.id?.let {
                                            viewModel.onConversionEditButtonClick(it)
                                        }
                                    },
                                    enabled = conversion.id != null
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = Color.Transparent.takeIf { conversion.id == null }
                                            ?: LocalContentColor.current
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        conversion.id?.let {
                                            viewModel.onConversionDeleteButtonClick(it)
                                        }
                                    },
                                    enabled = conversion.id != null
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color.Transparent.takeIf { conversion.id == null }
                                            ?: LocalContentColor.current
                                    )
                                }
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = conversion.sourceUnit.text,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = conversion.sourceAmount.toString(),
                                    fontSize = 12.sp
                                )
                            }
                            Column(
                                modifier = Modifier.weight(0.5f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = ArrowRange,
                                    contentDescription = null
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = conversion.targetUnit.text,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = conversion.targetAmount.toString(),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    if (index < conversions.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}