package com.povilaspas.recipemanagementapp.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val ArrowRange: ImageVector
    get() {
        if (_ArrowRange != null) {
            return _ArrowRange!!
        }
        _ArrowRange =
            ImageVector.Builder(
                name = "arrow_range",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(7f, 17f)
                        lineTo(2f, 12f)
                        lineTo(7f, 7f)
                        lineTo(8.4f, 8.4f)
                        lineTo(5.83f, 11f)
                        horizontalLineTo(18.18f)
                        lineTo(15.6f, 8.4f)
                        lineTo(17f, 7f)
                        lineToRelative(5f, 5f)
                        lineToRelative(-5f, 5f)
                        lineTo(15.6f, 15.6f)
                        lineTo(18.18f, 13f)
                        horizontalLineTo(5.83f)
                        lineTo(8.4f, 15.6f)
                        lineTo(7f, 17f)
                        close()
                    }
                }
                .build()
        return _ArrowRange!!
    }

private var _ArrowRange: ImageVector? = null