package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight local Material-style vector icons used across Wearly.
 * Keeps APK/AAB release bundling fast without depending on material-icons-extended.
 */
object WearlyIcons {

    private fun buildIcon(
        name: String,
        pathData: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.NonZero,
            pathBuilder = pathData
        )
    }.build()

    val AddAPhoto: ImageVector by lazy {
        buildIcon("AddAPhoto") {
            // Plus sign top-left
            moveTo(3f, 4f); verticalLineTo(1f); horizontalLineTo(5f); verticalLineTo(4f)
            horizontalLineTo(8f); verticalLineTo(6f); horizontalLineTo(5f); verticalLineTo(9f)
            horizontalLineTo(3f); verticalLineTo(6f); horizontalLineTo(0f); verticalLineTo(4f)
            horizontalLineTo(3f); close()
            // Camera body
            moveTo(6f, 10f); verticalLineTo(7f); horizontalLineTo(9f); verticalLineTo(4f)
            horizontalLineTo(16f); lineTo(17.83f, 6f); horizontalLineTo(21f)
            curveTo(22.1f, 6f, 23f, 6.9f, 23f, 8f); verticalLineTo(20f)
            curveTo(23f, 21.1f, 22.1f, 22f, 21f, 22f); horizontalLineTo(5f)
            curveTo(3.9f, 22f, 3f, 21.1f, 3f, 20f); verticalLineTo(10f); horizontalLineTo(6f); close()
            // Lens cutout
            moveTo(13f, 19f)
            curveTo(15.76f, 19f, 18f, 16.76f, 18f, 14f)
            curveTo(18f, 11.24f, 15.76f, 9f, 13f, 9f)
            curveTo(10.24f, 9f, 8f, 11.24f, 8f, 14f)
            curveTo(8f, 16.76f, 10.24f, 19f, 13f, 19f); close()
            // Inner lens circle
            moveTo(9.8f, 14f)
            curveTo(9.8f, 15.77f, 11.23f, 17.2f, 13f, 17.2f)
            curveTo(14.77f, 17.2f, 16.2f, 15.77f, 16.2f, 14f)
            curveTo(16.2f, 12.23f, 14.77f, 10.8f, 13f, 10.8f)
            curveTo(11.23f, 10.8f, 9.8f, 12.23f, 9.8f, 14f); close()
        }
    }

    val AutoAwesome: ImageVector by lazy {
        buildIcon("AutoAwesome") {
            moveTo(19f, 9f); lineTo(20.25f, 6.25f); lineTo(23f, 5f); lineTo(20.25f, 3.75f)
            lineTo(19f, 1f); lineTo(17.75f, 3.75f); lineTo(15f, 5f); lineTo(17.75f, 6.25f); close()
            moveTo(19f, 15f); lineTo(17.75f, 17.75f); lineTo(15f, 19f); lineTo(17.75f, 20.25f)
            lineTo(19f, 23f); lineTo(20.25f, 20.25f); lineTo(23f, 19f); lineTo(20.25f, 17.75f); close()
            moveTo(11.5f, 9.5f); lineTo(9f, 4f); lineTo(6.5f, 9.5f); lineTo(1f, 12f)
            lineTo(6.5f, 14.5f); lineTo(9f, 20f); lineTo(11.5f, 14.5f); lineTo(17f, 12f); close()
            moveTo(9.99f, 12.99f); lineTo(9f, 15.17f); lineTo(8.01f, 12.99f); lineTo(5.83f, 12f)
            lineTo(8.01f, 11.01f); lineTo(9f, 8.83f); lineTo(9.99f, 11.01f); lineTo(12.17f, 12f); close()
        }
    }

    val AutoAwesomeFilled: ImageVector by lazy {
        buildIcon("AutoAwesomeFilled") {
            moveTo(19f, 9f); lineTo(20.25f, 6.25f); lineTo(23f, 5f); lineTo(20.25f, 3.75f)
            lineTo(19f, 1f); lineTo(17.75f, 3.75f); lineTo(15f, 5f); lineTo(17.75f, 6.25f); close()
            moveTo(11.5f, 9.5f); lineTo(9f, 4f); lineTo(6.5f, 9.5f); lineTo(1f, 12f)
            lineTo(6.5f, 14.5f); lineTo(9f, 20f); lineTo(11.5f, 14.5f); lineTo(17f, 12f); close()
            moveTo(19f, 15f); lineTo(17.75f, 17.75f); lineTo(15f, 19f); lineTo(17.75f, 20.25f)
            lineTo(19f, 23f); lineTo(20.25f, 20.25f); lineTo(23f, 19f); lineTo(20.25f, 17.75f); close()
        }
    }

    val BookmarkAdd: ImageVector by lazy {
        buildIcon("BookmarkAdd") {
            moveTo(21f, 7f); horizontalLineTo(19f); verticalLineTo(9f); horizontalLineTo(17f)
            verticalLineTo(7f); horizontalLineTo(15f); verticalLineTo(5f); horizontalLineTo(17f)
            verticalLineTo(3f); horizontalLineTo(19f); verticalLineTo(5f); horizontalLineTo(21f)
            verticalLineTo(7f); close()
            moveTo(19f, 21f); lineTo(12f, 18f); lineTo(5f, 21f); verticalLineTo(5f)
            curveTo(5f, 3.9f, 5.9f, 3f, 7f, 3f); horizontalLineTo(14f)
            curveTo(13.37f, 3.84f, 13f, 4.88f, 13f, 6f)
            curveTo(13f, 8.76f, 15.24f, 11f, 18f, 11f)
            curveTo(18.34f, 11f, 18.67f, 10.97f, 19f, 10.9f); verticalLineTo(21f); close()
        }
    }

    val CalendarMonth: ImageVector by lazy {
        buildIcon("CalendarMonth") {
            moveTo(19f, 4f); horizontalLineTo(18f); verticalLineTo(2f); horizontalLineTo(16f)
            verticalLineTo(4f); horizontalLineTo(8f); verticalLineTo(2f); horizontalLineTo(6f)
            verticalLineTo(4f); horizontalLineTo(5f); curveTo(3.89f, 4f, 3f, 4.9f, 3f, 6f)
            verticalLineTo(20f); curveTo(3f, 21.1f, 3.89f, 22f, 5f, 22f); horizontalLineTo(19f)
            curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f); verticalLineTo(6f)
            curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f); close()
            moveTo(19f, 20f); horizontalLineTo(5f); verticalLineTo(10f); horizontalLineTo(19f)
            verticalLineTo(20f); close()
            moveTo(19f, 8f); horizontalLineTo(5f); verticalLineTo(6f); horizontalLineTo(19f)
            verticalLineTo(8f); close()
            moveTo(9f, 14f); horizontalLineTo(7f); verticalLineTo(12f); horizontalLineTo(9f); verticalLineTo(14f); close()
            moveTo(13f, 14f); horizontalLineTo(11f); verticalLineTo(12f); horizontalLineTo(13f); verticalLineTo(14f); close()
            moveTo(17f, 14f); horizontalLineTo(15f); verticalLineTo(12f); horizontalLineTo(17f); verticalLineTo(14f); close()
            moveTo(9f, 18f); horizontalLineTo(7f); verticalLineTo(16f); horizontalLineTo(9f); verticalLineTo(18f); close()
            moveTo(13f, 18f); horizontalLineTo(11f); verticalLineTo(16f); horizontalLineTo(13f); verticalLineTo(18f); close()
            moveTo(17f, 18f); horizontalLineTo(15f); verticalLineTo(16f); horizontalLineTo(17f); verticalLineTo(18f); close()
        }
    }

    val CalendarMonthFilled: ImageVector by lazy {
        buildIcon("CalendarMonthFilled") {
            moveTo(19f, 4f); horizontalLineTo(18f); verticalLineTo(2f); horizontalLineTo(16f)
            verticalLineTo(4f); horizontalLineTo(8f); verticalLineTo(2f); horizontalLineTo(6f)
            verticalLineTo(4f); horizontalLineTo(5f); curveTo(3.89f, 4f, 3f, 4.9f, 3f, 6f)
            verticalLineTo(20f); curveTo(3f, 21.1f, 3.89f, 22f, 5f, 22f); horizontalLineTo(19f)
            curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f); verticalLineTo(6f)
            curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f); close()
            moveTo(9f, 14f); horizontalLineTo(7f); verticalLineTo(12f); horizontalLineTo(9f); verticalLineTo(14f); close()
            moveTo(13f, 14f); horizontalLineTo(11f); verticalLineTo(12f); horizontalLineTo(13f); verticalLineTo(14f); close()
            moveTo(17f, 14f); horizontalLineTo(15f); verticalLineTo(12f); horizontalLineTo(17f); verticalLineTo(14f); close()
            moveTo(9f, 18f); horizontalLineTo(7f); verticalLineTo(16f); horizontalLineTo(9f); verticalLineTo(18f); close()
            moveTo(13f, 18f); horizontalLineTo(11f); verticalLineTo(16f); horizontalLineTo(13f); verticalLineTo(18f); close()
            moveTo(17f, 18f); horizontalLineTo(15f); verticalLineTo(16f); horizontalLineTo(17f); verticalLineTo(18f); close()
            moveTo(19f, 9f); horizontalLineTo(5f); verticalLineTo(8f); horizontalLineTo(19f); verticalLineTo(9f); close()
        }
    }

    val CalendarToday: ImageVector by lazy {
        buildIcon("CalendarToday") {
            moveTo(20f, 3f); horizontalLineTo(19f); verticalLineTo(1f); horizontalLineTo(17f)
            verticalLineTo(3f); horizontalLineTo(7f); verticalLineTo(1f); horizontalLineTo(5f)
            verticalLineTo(3f); horizontalLineTo(4f); curveTo(2.9f, 3f, 2f, 3.9f, 2f, 5f)
            verticalLineTo(21f); curveTo(2f, 22.1f, 2.9f, 23f, 4f, 23f); horizontalLineTo(20f)
            curveTo(21.1f, 23f, 22f, 22.1f, 22f, 21f); verticalLineTo(5f)
            curveTo(22f, 3.9f, 21.1f, 3f, 20f, 3f); close()
            moveTo(20f, 21f); horizontalLineTo(4f); verticalLineTo(10f); horizontalLineTo(20f)
            verticalLineTo(21f); close()
            moveTo(20f, 8f); horizontalLineTo(4f); verticalLineTo(5f); horizontalLineTo(20f)
            verticalLineTo(8f); close()
        }
    }

    val Checkroom: ImageVector by lazy {
        buildIcon("Checkroom") {
            moveTo(21.6f, 18.2f); lineTo(13f, 11.75f); verticalLineTo(10.93f)
            curveTo(14.76f, 10.48f, 16f, 8.9f, 16f, 7f)
            curveTo(16f, 4.79f, 14.21f, 3f, 12f, 3f)
            curveTo(9.79f, 3f, 8f, 4.79f, 8f, 7f); horizontalLineTo(10f)
            curveTo(10f, 5.9f, 10.9f, 5f, 12f, 5f)
            curveTo(13.1f, 5f, 14f, 5.9f, 14f, 7f)
            curveTo(14f, 8.1f, 13.1f, 9f, 12f, 9f)
            curveTo(11.45f, 9f, 11f, 9.45f, 11f, 10f); verticalLineTo(11.75f)
            lineTo(2.4f, 18.2f)
            curveTo(1.63f, 18.78f, 2.04f, 20f, 3f, 20f); horizontalLineTo(21f)
            curveTo(21.96f, 20f, 22.37f, 18.78f, 21.6f, 18.2f); close()
            moveTo(6f, 18f); lineTo(12f, 13.5f); lineTo(18f, 18f); horizontalLineTo(6f); close()
        }
    }

    val CheckroomFilled: ImageVector by lazy {
        buildIcon("CheckroomFilled") {
            moveTo(21.6f, 18.2f); lineTo(13f, 11.75f); verticalLineTo(10.93f)
            curveTo(14.76f, 10.48f, 16f, 8.9f, 16f, 7f)
            curveTo(16f, 4.79f, 14.21f, 3f, 12f, 3f)
            curveTo(9.79f, 3f, 8f, 4.79f, 8f, 7f); horizontalLineTo(10f)
            curveTo(10f, 5.9f, 10.9f, 5f, 12f, 5f)
            curveTo(13.1f, 5f, 14f, 5.9f, 14f, 7f)
            curveTo(14f, 8.1f, 13.1f, 9f, 12f, 9f)
            curveTo(11.45f, 9f, 11f, 9.45f, 11f, 10f); verticalLineTo(11.75f)
            lineTo(2.4f, 18.2f)
            curveTo(1.63f, 18.78f, 2.04f, 20f, 3f, 20f); horizontalLineTo(21f)
            curveTo(21.96f, 20f, 22.37f, 18.78f, 21.6f, 18.2f); close()
        }
    }

    val CloudDownload: ImageVector by lazy {
        buildIcon("CloudDownload") {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveTo(0f, 17.31f, 2.69f, 20f, 6f, 20f); horizontalLineTo(19f)
            curveTo(21.76f, 20f, 24f, 17.76f, 24f, 15f)
            curveTo(24f, 12.36f, 21.95f, 10.22f, 19.35f, 10.04f); close()
            moveTo(19f, 18f); horizontalLineTo(6f)
            curveTo(3.79f, 18f, 2f, 16.21f, 2f, 14f)
            curveTo(2f, 11.95f, 3.53f, 10.24f, 5.56f, 10.03f)
            lineTo(6.63f, 9.92f); lineTo(7.13f, 8.97f)
            curveTo(8.08f, 7.14f, 9.94f, 6f, 12f, 6f)
            curveTo(14.62f, 6f, 16.88f, 7.86f, 17.39f, 10.43f)
            lineTo(17.69f, 11.93f); lineTo(19.22f, 12.04f)
            curveTo(20.78f, 12.14f, 22f, 13.45f, 22f, 15f)
            curveTo(22f, 16.65f, 20.65f, 18f, 19f, 18f); close()
            moveTo(13.45f, 10f); horizontalLineTo(10.55f); verticalLineTo(13f)
            horizontalLineTo(8f); lineTo(12f, 17f); lineTo(16f, 13f)
            horizontalLineTo(13.45f); verticalLineTo(10f); close()
        }
    }

    val CollectionsBookmark: ImageVector by lazy {
        buildIcon("CollectionsBookmark") {
            moveTo(4f, 6f); horizontalLineTo(2f); verticalLineTo(20f)
            curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f); horizontalLineTo(18f)
            verticalLineTo(20f); horizontalLineTo(4f); verticalLineTo(6f); close()
            moveTo(20f, 2f); horizontalLineTo(8f); curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f)
            verticalLineTo(16f); curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f); horizontalLineTo(20f)
            curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
            curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
            moveTo(17f, 4f); verticalLineTo(9f); lineTo(15f, 7.5f); lineTo(13f, 9f)
            verticalLineTo(4f); horizontalLineTo(17f); close()
            moveTo(20f, 16f); horizontalLineTo(8f); verticalLineTo(4f); horizontalLineTo(11f)
            verticalLineTo(12f); lineTo(15f, 9.75f); lineTo(19f, 12f); verticalLineTo(4f)
            horizontalLineTo(20f); verticalLineTo(16f); close()
        }
    }

    val ContentCopy: ImageVector by lazy {
        buildIcon("ContentCopy") {
            moveTo(16f, 1f); horizontalLineTo(4f); curveTo(2.9f, 1f, 2f, 1.9f, 2f, 3f)
            verticalLineTo(17f); horizontalLineTo(4f); verticalLineTo(3f); horizontalLineTo(16f)
            verticalLineTo(1f); close()
            moveTo(19f, 5f); horizontalLineTo(8f); curveTo(6.9f, 5f, 6f, 5.9f, 6f, 7f)
            verticalLineTo(21f); curveTo(6f, 22.1f, 6.9f, 23f, 8f, 23f); horizontalLineTo(19f)
            curveTo(20.1f, 23f, 21f, 22.1f, 21f, 21f); verticalLineTo(7f)
            curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f); close()
            moveTo(19f, 21f); horizontalLineTo(8f); verticalLineTo(7f); horizontalLineTo(19f)
            verticalLineTo(21f); close()
        }
    }

    val DirectionsWalk: ImageVector by lazy {
        buildIcon("DirectionsWalk") {
            moveTo(13.5f, 5.5f)
            curveTo(14.6f, 5.5f, 15.5f, 4.6f, 15.5f, 3.5f)
            curveTo(15.5f, 2.4f, 14.6f, 1.5f, 13.5f, 1.5f)
            curveTo(12.4f, 1.5f, 11.5f, 2.4f, 11.5f, 3.5f)
            curveTo(11.5f, 4.6f, 12.4f, 5.5f, 13.5f, 5.5f); close()
            moveTo(9.8f, 8.9f); lineTo(7f, 23f); horizontalLineTo(9.1f); lineTo(10.9f, 15f)
            lineTo(13f, 17f); verticalLineTo(23f); horizontalLineTo(15f); verticalLineTo(15.5f)
            lineTo(12.9f, 13.5f); lineTo(13.5f, 10.5f)
            curveTo(14.8f, 12f, 16.8f, 13f, 19f, 13f); verticalLineTo(11f)
            curveTo(17.1f, 11f, 15.5f, 10f, 14.7f, 8.6f); lineTo(13.7f, 7f)
            curveTo(13.3f, 6.4f, 12.7f, 6f, 12f, 6f)
            curveTo(11.7f, 6f, 11.5f, 6.1f, 11.2f, 6.1f); lineTo(6f, 8.3f)
            verticalLineTo(13f); horizontalLineTo(8f); verticalLineTo(9.6f); lineTo(9.8f, 8.9f); close()
        }
    }

    val Download: ImageVector by lazy {
        buildIcon("Download") {
            moveTo(19f, 9f); horizontalLineTo(15f); verticalLineTo(3f); horizontalLineTo(9f)
            verticalLineTo(9f); horizontalLineTo(5f); lineTo(12f, 16f); lineTo(19f, 9f); close()
            moveTo(11f, 11f); verticalLineTo(5f); horizontalLineTo(13f); verticalLineTo(11f)
            horizontalLineTo(14.17f); lineTo(12f, 13.17f); lineTo(9.83f, 11f); horizontalLineTo(11f); close()
            moveTo(5f, 18f); horizontalLineTo(19f); verticalLineTo(20f); horizontalLineTo(5f)
            verticalLineTo(18f); close()
        }
    }

    val DryCleaning: ImageVector by lazy {
        buildIcon("DryCleaning") {
            moveTo(19.56f, 11.36f); lineTo(13f, 8.44f); verticalLineTo(7f)
            curveTo(13f, 6.45f, 12.55f, 6f, 12f, 6f)
            curveTo(11.45f, 6f, 11f, 5.55f, 11f, 5f)
            curveTo(11f, 4.45f, 11.45f, 4f, 12f, 4f)
            curveTo(12.55f, 4f, 13f, 4.45f, 13f, 5f); horizontalLineTo(15f)
            curveTo(15f, 3.34f, 13.66f, 2f, 12f, 2f)
            curveTo(10.34f, 2f, 9f, 3.34f, 9f, 5f)
            curveTo(9f, 6.3f, 9.84f, 7.4f, 11f, 7.82f); verticalLineTo(8.44f)
            lineTo(4.44f, 11.36f)
            curveTo(3.56f, 11.75f, 3f, 12.62f, 3f, 13.58f)
            curveTo(3f, 14.92f, 4.08f, 16f, 5.42f, 16f); horizontalLineTo(7f)
            verticalLineTo(22f); horizontalLineTo(17f); verticalLineTo(16f); horizontalLineTo(18.58f)
            curveTo(19.92f, 16f, 21f, 14.92f, 21f, 13.58f)
            curveTo(21f, 12.62f, 20.44f, 11.75f, 19.56f, 11.36f); close()
            moveTo(15f, 20f); horizontalLineTo(9f); verticalLineTo(14f); horizontalLineTo(15f)
            verticalLineTo(20f); close()
            moveTo(18.56f, 14f); horizontalLineTo(17f); verticalLineTo(12f); horizontalLineTo(7f)
            verticalLineTo(14f); horizontalLineTo(5.44f)
            curveTo(5.2f, 14f, 5f, 13.8f, 5f, 13.56f)
            curveTo(5f, 13.38f, 5.1f, 13.22f, 5.26f, 13.15f); lineTo(12f, 10.16f)
            lineTo(18.74f, 13.15f)
            curveTo(18.9f, 13.22f, 19f, 13.38f, 19f, 13.56f)
            curveTo(19f, 13.8f, 18.8f, 14f, 18.56f, 14f); close()
        }
    }

    val EventAvailable: ImageVector by lazy {
        buildIcon("EventAvailable") {
            moveTo(19f, 3f); horizontalLineTo(18f); verticalLineTo(1f); horizontalLineTo(16f)
            verticalLineTo(3f); horizontalLineTo(8f); verticalLineTo(1f); horizontalLineTo(6f)
            verticalLineTo(3f); horizontalLineTo(5f); curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineTo(19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(19f)
            curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); close()
            moveTo(19f, 19f); horizontalLineTo(5f); verticalLineTo(9f); horizontalLineTo(19f)
            verticalLineTo(19f); close()
            moveTo(19f, 7f); horizontalLineTo(5f); verticalLineTo(5f); horizontalLineTo(19f)
            verticalLineTo(7f); close()
            moveTo(10.56f, 17.46f); lineTo(16.49f, 11.53f); lineTo(15.43f, 10.47f)
            lineTo(10.56f, 15.34f); lineTo(8.45f, 13.23f); lineTo(7.39f, 14.29f)
            lineTo(10.56f, 17.46f); close()
        }
    }

    val Fingerprint: ImageVector by lazy {
        buildIcon("Fingerprint") {
            // Outer top arc
            moveTo(12f, 2f)
            curveTo(8.14f, 2f, 5f, 5.14f, 5f, 9f); horizontalLineTo(7f)
            curveTo(7f, 6.24f, 9.24f, 4f, 12f, 4f)
            curveTo(14.76f, 4f, 17f, 6.24f, 17f, 9f); verticalLineTo(13f)
            curveTo(17f, 15.21f, 16.1f, 17.21f, 14.65f, 18.65f); lineTo(16.07f, 20.07f)
            curveTo(17.88f, 18.26f, 19f, 15.76f, 19f, 13f); verticalLineTo(9f)
            curveTo(19f, 5.14f, 15.86f, 2f, 12f, 2f); close()
            // Middle arc
            moveTo(12f, 6f)
            curveTo(10.34f, 6f, 9f, 7.34f, 9f, 9f); verticalLineTo(13f)
            curveTo(9f, 14.66f, 8.33f, 16.16f, 7.24f, 17.24f); lineTo(8.66f, 18.66f)
            curveTo(10.1f, 17.21f, 11f, 15.21f, 11f, 13f); verticalLineTo(9f)
            curveTo(11f, 8.45f, 11.45f, 8f, 12f, 8f)
            curveTo(12.55f, 8f, 13f, 8.45f, 13f, 9f); verticalLineTo(13f)
            curveTo(13f, 16.31f, 11.66f, 19.31f, 9.49f, 21.49f); lineTo(10.9f, 22.9f)
            curveTo(13.43f, 20.37f, 15f, 16.87f, 15f, 13f); verticalLineTo(9f)
            curveTo(15f, 7.34f, 13.66f, 6f, 12f, 6f); close()
            // Left lower arc
            moveTo(5f, 11f); verticalLineTo(13f)
            curveTo(5f, 14.1f, 4.55f, 15.1f, 3.83f, 15.83f); lineTo(5.24f, 17.24f)
            curveTo(6.33f, 16.16f, 7f, 14.66f, 7f, 13f); verticalLineTo(11f); horizontalLineTo(5f); close()
        }
    }

    val History: ImageVector by lazy {
        buildIcon("History") {
            moveTo(13f, 3f)
            curveTo(8.03f, 3f, 4f, 7.03f, 4f, 12f); horizontalLineTo(1f)
            lineTo(4.89f, 15.89f); lineTo(4.96f, 16.03f); lineTo(9f, 12f); horizontalLineTo(6f)
            curveTo(6f, 8.13f, 9.13f, 5f, 13f, 5f)
            curveTo(16.87f, 5f, 20f, 8.13f, 20f, 12f)
            curveTo(20f, 15.87f, 16.87f, 19f, 13f, 19f)
            curveTo(11.07f, 19f, 9.32f, 18.21f, 8.06f, 16.94f); lineTo(6.64f, 18.36f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveTo(17.97f, 21f, 22f, 16.97f, 22f, 12f)
            curveTo(22f, 7.03f, 17.97f, 3f, 13f, 3f); close()
            moveTo(12f, 8f); verticalLineTo(13f); lineTo(16.25f, 15.52f)
            lineTo(17.02f, 14.24f); lineTo(13.5f, 12.15f); verticalLineTo(8f); horizontalLineTo(12f); close()
        }
    }

    val Image: ImageVector by lazy {
        buildIcon("Image") {
            moveTo(19f, 5f); verticalLineTo(19f); horizontalLineTo(5f); verticalLineTo(5f)
            horizontalLineTo(19f); close()
            moveTo(19f, 3f); horizontalLineTo(5f); curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineTo(19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(19f)
            curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); close()
            moveTo(14.14f, 11.86f); lineTo(11.14f, 15.73f); lineTo(9f, 13.14f)
            lineTo(6f, 17f); horizontalLineTo(18f); lineTo(14.14f, 11.86f); close()
        }
    }

    val Insights: ImageVector by lazy {
        buildIcon("Insights") {
            moveTo(21f, 8f)
            curveTo(19.55f, 8f, 18.74f, 9.44f, 19.07f, 10.51f); lineTo(15.52f, 14.07f)
            curveTo(15.22f, 13.98f, 14.78f, 13.98f, 14.48f, 14.07f); lineTo(11.93f, 11.52f)
            curveTo(12.27f, 10.45f, 11.46f, 9f, 10f, 9f)
            curveTo(8.55f, 9f, 7.73f, 10.44f, 8.07f, 11.52f); lineTo(3.51f, 16.07f)
            curveTo(2.44f, 15.74f, 1f, 16.55f, 1f, 18f)
            curveTo(1f, 19.1f, 1.9f, 20f, 3f, 20f)
            curveTo(4.45f, 20f, 5.26f, 18.56f, 4.93f, 17.49f); lineTo(9.48f, 12.93f)
            curveTo(9.78f, 13.02f, 10.22f, 13.02f, 10.52f, 12.93f); lineTo(13.07f, 15.48f)
            curveTo(12.73f, 16.55f, 13.54f, 18f, 15f, 18f)
            curveTo(16.45f, 18f, 17.27f, 16.56f, 16.93f, 15.48f); lineTo(20.49f, 11.93f)
            curveTo(21.56f, 12.26f, 23f, 11.45f, 23f, 10f)
            curveTo(23f, 8.9f, 22.1f, 8f, 21f, 8f); close()
            moveTo(15f, 9f); lineTo(15.94f, 6.93f); lineTo(18f, 6f); lineTo(15.94f, 5.07f)
            lineTo(15f, 3f); lineTo(14.08f, 5.07f); lineTo(12f, 6f); lineTo(14.08f, 6.93f); close()
            moveTo(3.5f, 11f); lineTo(4f, 9f); lineTo(6f, 8.5f); lineTo(4f, 8f)
            lineTo(3.5f, 6f); lineTo(3f, 8f); lineTo(1f, 8.5f); lineTo(3f, 9f); close()
        }
    }

    val Luggage: ImageVector by lazy {
        buildIcon("Luggage") {
            moveTo(17f, 6f); horizontalLineTo(15f); verticalLineTo(3f)
            curveTo(15f, 2.45f, 14.55f, 2f, 14f, 2f); horizontalLineTo(10f)
            curveTo(9.45f, 2f, 9f, 2.45f, 9f, 3f); verticalLineTo(6f); horizontalLineTo(7f)
            curveTo(5.9f, 6f, 5f, 6.9f, 5f, 8f); verticalLineTo(19f)
            curveTo(5f, 20.1f, 5.9f, 21f, 7f, 21f)
            curveTo(7f, 21.55f, 7.45f, 22f, 8f, 22f)
            curveTo(8.55f, 22f, 9f, 21.55f, 9f, 21f); horizontalLineTo(15f)
            curveTo(15f, 21.55f, 15.45f, 22f, 16f, 22f)
            curveTo(16.55f, 22f, 17f, 21.55f, 17f, 21f)
            curveTo(18.1f, 21f, 19f, 20.1f, 19f, 19f); verticalLineTo(8f)
            curveTo(19f, 6.9f, 18.1f, 6f, 17f, 6f); close()
            moveTo(10.5f, 3.5f); horizontalLineTo(13.5f); verticalLineTo(6f)
            horizontalLineTo(10.5f); verticalLineTo(3.5f); close()
            moveTo(17f, 19f); horizontalLineTo(7f); verticalLineTo(8f); horizontalLineTo(17f)
            verticalLineTo(19f); close()
            moveTo(9.5f, 18f); horizontalLineTo(8f); verticalLineTo(9f); horizontalLineTo(9.5f); verticalLineTo(18f); close()
            moveTo(12.75f, 18f); horizontalLineTo(11.25f); verticalLineTo(9f); horizontalLineTo(12.75f); verticalLineTo(18f); close()
            moveTo(16f, 18f); horizontalLineTo(14.5f); verticalLineTo(9f); horizontalLineTo(16f); verticalLineTo(18f); close()
        }
    }

    val PhotoCamera: ImageVector by lazy {
        buildIcon("PhotoCamera") {
            moveTo(14.12f, 4f); lineTo(15.95f, 6f); horizontalLineTo(20f); verticalLineTo(18f)
            horizontalLineTo(4f); verticalLineTo(6f); horizontalLineTo(8.05f); lineTo(9.88f, 4f)
            horizontalLineTo(14.12f); close()
            moveTo(15f, 2f); horizontalLineTo(9f); lineTo(7.17f, 4f); horizontalLineTo(4f)
            curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f); verticalLineTo(18f)
            curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f); horizontalLineTo(20f)
            curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f); verticalLineTo(6f)
            curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f); horizontalLineTo(16.83f); lineTo(15f, 2f); close()
            moveTo(12f, 9f)
            curveTo(13.65f, 9f, 15f, 10.35f, 15f, 12f)
            curveTo(15f, 13.65f, 13.65f, 15f, 12f, 15f)
            curveTo(10.35f, 15f, 9f, 13.65f, 9f, 12f)
            curveTo(9f, 10.35f, 10.35f, 9f, 12f, 9f); close()
            moveTo(12f, 7f)
            curveTo(9.24f, 7f, 7f, 9.24f, 7f, 12f)
            curveTo(7f, 14.76f, 9.24f, 17f, 12f, 17f)
            curveTo(14.76f, 17f, 17f, 14.76f, 17f, 12f)
            curveTo(17f, 9.24f, 14.76f, 7f, 12f, 7f); close()
        }
    }

    val PhotoLibrary: ImageVector by lazy {
        buildIcon("PhotoLibrary") {
            moveTo(20f, 4f); verticalLineTo(16f); horizontalLineTo(8f); verticalLineTo(4f)
            horizontalLineTo(20f); close()
            moveTo(20f, 2f); horizontalLineTo(8f); curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f)
            verticalLineTo(16f); curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f); horizontalLineTo(20f)
            curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
            curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
            moveTo(11.5f, 11.67f); lineTo(13.19f, 13.93f); lineTo(15.67f, 10.83f)
            lineTo(19f, 15f); horizontalLineTo(9f); lineTo(11.5f, 11.67f); close()
            moveTo(2f, 6f); verticalLineTo(20f); curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f)
            horizontalLineTo(18f); verticalLineTo(20f); horizontalLineTo(4f); verticalLineTo(6f)
            horizontalLineTo(2f); close()
        }
    }

    val PictureAsPdf: ImageVector by lazy {
        buildIcon("PictureAsPdf") {
            moveTo(20f, 2f); horizontalLineTo(8f); curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f)
            verticalLineTo(16f); curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f); horizontalLineTo(20f)
            curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f); verticalLineTo(4f)
            curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f); close()
            moveTo(20f, 16f); horizontalLineTo(8f); verticalLineTo(4f); horizontalLineTo(20f)
            verticalLineTo(16f); close()
            moveTo(4f, 6f); horizontalLineTo(2f); verticalLineTo(20f)
            curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f); horizontalLineTo(18f); verticalLineTo(20f)
            horizontalLineTo(4f); verticalLineTo(6f); close()
            // Simple document lines inside badge
            moveTo(10f, 7f); horizontalLineTo(18f); verticalLineTo(9f); horizontalLineTo(10f); verticalLineTo(7f); close()
            moveTo(10f, 11f); horizontalLineTo(18f); verticalLineTo(13f); horizontalLineTo(10f); verticalLineTo(11f); close()
        }
    }

    val Restore: ImageVector by lazy {
        buildIcon("Restore") {
            moveTo(13f, 3f)
            curveTo(8.03f, 3f, 4f, 7.03f, 4f, 12f); horizontalLineTo(1f)
            lineTo(4.89f, 15.89f); lineTo(4.96f, 16.03f); lineTo(9f, 12f); horizontalLineTo(6f)
            curveTo(6f, 8.13f, 9.13f, 5f, 13f, 5f)
            curveTo(16.87f, 5f, 20f, 8.13f, 20f, 12f)
            curveTo(20f, 15.87f, 16.87f, 19f, 13f, 19f)
            curveTo(11.07f, 19f, 9.32f, 18.21f, 8.06f, 16.94f); lineTo(6.64f, 18.36f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveTo(17.97f, 21f, 22f, 16.97f, 22f, 12f)
            curveTo(22f, 7.03f, 17.97f, 3f, 13f, 3f); close()
            moveTo(12f, 8f); verticalLineTo(13f); lineTo(16.25f, 15.52f)
            lineTo(17.02f, 14.24f); lineTo(13.5f, 12.15f); verticalLineTo(8f); horizontalLineTo(12f); close()
        }
    }

    val ShoppingBag: ImageVector by lazy {
        buildIcon("ShoppingBag") {
            moveTo(18f, 6f); horizontalLineTo(16f)
            curveTo(16f, 3.79f, 14.21f, 2f, 12f, 2f)
            curveTo(9.79f, 2f, 8f, 3.79f, 8f, 6f); horizontalLineTo(6f)
            curveTo(4.9f, 6f, 4f, 6.9f, 4f, 8f); verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f)
            curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f); verticalLineTo(8f)
            curveTo(20f, 6.9f, 19.1f, 6f, 18f, 6f); close()
            moveTo(12f, 4f)
            curveTo(13.1f, 4f, 14f, 4.9f, 14f, 6f); horizontalLineTo(10f)
            curveTo(10f, 4.9f, 10.9f, 4f, 12f, 4f); close()
            moveTo(18f, 20f); horizontalLineTo(6f); verticalLineTo(8f); horizontalLineTo(8f)
            verticalLineTo(10f); curveTo(8f, 10.55f, 8.45f, 11f, 9f, 11f)
            curveTo(9.55f, 11f, 10f, 10.55f, 10f, 10f); verticalLineTo(8f); horizontalLineTo(14f)
            verticalLineTo(10f); curveTo(14f, 10.55f, 14.45f, 11f, 15f, 11f)
            curveTo(15.55f, 11f, 16f, 10.55f, 16f, 10f); verticalLineTo(8f); horizontalLineTo(18f)
            verticalLineTo(20f); close()
        }
    }

    val Straighten: ImageVector by lazy {
        buildIcon("Straighten") {
            moveTo(21f, 6f); horizontalLineTo(3f); curveTo(1.9f, 6f, 1f, 6.9f, 1f, 8f)
            verticalLineTo(16f); curveTo(1f, 17.1f, 1.9f, 18f, 3f, 18f); horizontalLineTo(21f)
            curveTo(22.1f, 18f, 23f, 17.1f, 23f, 16f); verticalLineTo(8f)
            curveTo(23f, 6.9f, 22.1f, 6f, 21f, 6f); close()
            moveTo(21f, 16f); horizontalLineTo(3f); verticalLineTo(8f); horizontalLineTo(5f)
            verticalLineTo(12f); horizontalLineTo(7f); verticalLineTo(8f); horizontalLineTo(9f)
            verticalLineTo(12f); horizontalLineTo(11f); verticalLineTo(8f); horizontalLineTo(13f)
            verticalLineTo(12f); horizontalLineTo(15f); verticalLineTo(8f); horizontalLineTo(17f)
            verticalLineTo(12f); horizontalLineTo(19f); verticalLineTo(8f); horizontalLineTo(21f)
            verticalLineTo(16f); close()
        }
    }

    val Style: ImageVector by lazy {
        buildIcon("Style") {
            moveTo(2.53f, 19.65f); lineTo(3.87f, 20.21f); verticalLineTo(11.18f)
            lineTo(1.44f, 17.04f)
            curveTo(1.03f, 18.06f, 1.52f, 19.23f, 2.53f, 19.65f); close()
            moveTo(22.03f, 15.95f); lineTo(17.07f, 3.98f)
            curveTo(16.76f, 3.23f, 16.03f, 2.77f, 15.26f, 2.75f)
            curveTo(15f, 2.75f, 14.73f, 2.79f, 14.47f, 2.9f); lineTo(7.1f, 5.95f)
            curveTo(6.35f, 6.26f, 5.89f, 6.98f, 5.87f, 7.75f)
            curveTo(5.86f, 8.02f, 5.91f, 8.29f, 6.02f, 8.55f); lineTo(10.98f, 20.52f)
            curveTo(11.29f, 21.28f, 12.03f, 21.74f, 12.81f, 21.75f)
            curveTo(13.07f, 21.75f, 13.33f, 21.7f, 13.58f, 21.6f); lineTo(20.94f, 18.55f)
            curveTo(21.96f, 18.13f, 22.45f, 16.96f, 22.03f, 15.95f); close()
            moveTo(12.83f, 19.75f); lineTo(7.87f, 7.79f); lineTo(15.22f, 4.74f)
            lineTo(20.18f, 16.7f); lineTo(12.83f, 19.75f); close()
            moveTo(11f, 9f)
            curveTo(11.55f, 9f, 12f, 8.55f, 12f, 8f)
            curveTo(12f, 7.45f, 11.55f, 7f, 11f, 7f)
            curveTo(10.45f, 7f, 10f, 7.45f, 10f, 8f)
            curveTo(10f, 8.55f, 10.45f, 9f, 11f, 9f); close()
        }
    }

    val Tune: ImageVector by lazy {
        buildIcon("Tune") {
            moveTo(3f, 17f); verticalLineTo(19f); horizontalLineTo(9f); verticalLineTo(17f)
            horizontalLineTo(3f); close()
            moveTo(3f, 5f); verticalLineTo(7f); horizontalLineTo(13f); verticalLineTo(5f)
            horizontalLineTo(3f); close()
            moveTo(13f, 21f); verticalLineTo(19f); horizontalLineTo(21f); verticalLineTo(17f)
            horizontalLineTo(13f); verticalLineTo(15f); horizontalLineTo(11f); verticalLineTo(21f)
            horizontalLineTo(13f); close()
            moveTo(7f, 9f); verticalLineTo(11f); horizontalLineTo(3f); verticalLineTo(13f)
            horizontalLineTo(7f); verticalLineTo(15f); horizontalLineTo(9f); verticalLineTo(9f)
            horizontalLineTo(7f); close()
            moveTo(21f, 13f); verticalLineTo(11f); horizontalLineTo(11f); verticalLineTo(13f)
            horizontalLineTo(21f); close()
            moveTo(15f, 9f); horizontalLineTo(17f); verticalLineTo(7f); horizontalLineTo(21f)
            verticalLineTo(5f); horizontalLineTo(17f); verticalLineTo(3f); horizontalLineTo(15f)
            verticalLineTo(9f); close()
        }
    }

    val Watch: ImageVector by lazy {
        buildIcon("Watch") {
            moveTo(20f, 12f)
            curveTo(20f, 9.46f, 18.81f, 7.21f, 16.95f, 5.74f); lineTo(16f, 0f)
            horizontalLineTo(8f); lineTo(7.05f, 5.74f)
            curveTo(5.19f, 7.21f, 4f, 9.46f, 4f, 12f)
            curveTo(4f, 14.54f, 5.19f, 16.79f, 7.05f, 18.26f); lineTo(8f, 24f)
            horizontalLineTo(16f); lineTo(16.95f, 18.26f)
            curveTo(18.81f, 16.79f, 20f, 14.54f, 20f, 12f); close()
            moveTo(6f, 12f)
            curveTo(6f, 8.69f, 8.69f, 6f, 12f, 6f)
            curveTo(15.31f, 6f, 18f, 8.69f, 18f, 12f)
            curveTo(18f, 15.31f, 15.31f, 18f, 12f, 18f)
            curveTo(8.69f, 18f, 6f, 15.31f, 6f, 12f); close()
        }
    }

    val GridView: ImageVector by lazy {
        buildIcon("GridView") {
            moveTo(3f, 3f); verticalLineTo(11f); horizontalLineTo(11f); verticalLineTo(3f); horizontalLineTo(3f); close()
            moveTo(9f, 9f); horizontalLineTo(5f); verticalLineTo(5f); horizontalLineTo(9f); verticalLineTo(9f); close()
            moveTo(3f, 13f); verticalLineTo(21f); horizontalLineTo(11f); verticalLineTo(13f); horizontalLineTo(3f); close()
            moveTo(9f, 19f); horizontalLineTo(5f); verticalLineTo(15f); horizontalLineTo(9f); verticalLineTo(19f); close()
            moveTo(13f, 3f); verticalLineTo(11f); horizontalLineTo(21f); verticalLineTo(3f); horizontalLineTo(13f); close()
            moveTo(19f, 9f); horizontalLineTo(15f); verticalLineTo(5f); horizontalLineTo(19f); verticalLineTo(9f); close()
            moveTo(13f, 13f); verticalLineTo(21f); horizontalLineTo(21f); verticalLineTo(13f); horizontalLineTo(13f); close()
            moveTo(19f, 19f); horizontalLineTo(15f); verticalLineTo(15f); horizontalLineTo(19f); verticalLineTo(19f); close()
        }
    }

    val ViewAgenda: ImageVector by lazy {
        buildIcon("ViewAgenda") {
            moveTo(19f, 13f); horizontalLineTo(5f)
            curveTo(3.9f, 13f, 3f, 13.9f, 3f, 15f); verticalLineTo(19f)
            curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(19f)
            curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); verticalLineTo(15f)
            curveTo(21f, 13.9f, 20.1f, 13f, 19f, 13f); close()
            moveTo(19f, 19f); horizontalLineTo(5f); verticalLineTo(15f); horizontalLineTo(19f); verticalLineTo(19f); close()
            moveTo(19f, 3f); horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f); verticalLineTo(9f)
            curveTo(3f, 10.1f, 3.9f, 11f, 5f, 11f); horizontalLineTo(19f)
            curveTo(20.1f, 11f, 21f, 10.1f, 21f, 9f); verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); close()
            moveTo(19f, 9f); horizontalLineTo(5f); verticalLineTo(5f); horizontalLineTo(19f); verticalLineTo(9f); close()
        }
    }

    val StarFilled: ImageVector by lazy {
        buildIcon("StarFilled") {
            moveTo(12f, 17.27f); lineTo(18.18f, 21f); lineTo(16.54f, 13.97f)
            lineTo(22f, 9.24f); lineTo(14.81f, 8.63f); lineTo(12f, 2f)
            lineTo(9.19f, 8.63f); lineTo(2f, 9.24f); lineTo(7.46f, 13.97f)
            lineTo(5.82f, 21f); close()
        }
    }

    val StarOutline: ImageVector by lazy {
        buildIcon("StarOutline") {
            moveTo(22f, 9.24f); lineTo(14.81f, 8.62f); lineTo(12f, 2f)
            lineTo(9.19f, 8.63f); lineTo(2f, 9.24f); lineTo(7.46f, 13.97f)
            lineTo(5.82f, 21f); lineTo(12f, 17.27f); lineTo(18.18f, 21f)
            lineTo(16.55f, 13.97f); lineTo(22f, 9.24f); close()
            moveTo(12f, 15.4f); lineTo(8.24f, 17.67f); lineTo(9.24f, 13.39f)
            lineTo(5.92f, 10.51f); lineTo(10.3f, 10.13f); lineTo(12f, 6.1f)
            lineTo(13.71f, 10.14f); lineTo(18.09f, 10.52f); lineTo(14.77f, 13.4f)
            lineTo(15.77f, 17.68f); lineTo(12f, 15.4f); close()
        }
    }

    val StreakFlame: ImageVector by lazy {
        buildIcon("StreakFlame") {
            moveTo(13.5f, 0.67f); lineTo(14.24f, 1.28f)
            curveTo(14.24f, 1.28f, 18.5f, 5.28f, 18.5f, 10.5f)
            curveTo(18.5f, 12.61f, 17.71f, 14.52f, 16.4f, 16f)
            curveTo(17.1f, 14.92f, 17.5f, 13.63f, 17.5f, 12.25f)
            curveTo(17.5f, 8.98f, 15.1f, 6.26f, 12f, 5.75f)
            curveTo(10.5f, 8.5f, 10.5f, 11.5f, 12.1f, 13.6f)
            curveTo(10.6f, 12.8f, 9.75f, 11.2f, 9.75f, 9.5f)
            curveTo(9.75f, 8.6f, 10f, 7.75f, 10.4f, 7f)
            curveTo(7.8f, 8.3f, 6f, 11f, 6f, 14.1f)
            curveTo(6f, 18.46f, 9.13f, 22f, 13f, 22f)
            curveTo(16.87f, 22f, 20f, 18.46f, 20f, 14.1f)
            curveTo(20f, 7.9f, 14.8f, 2f, 13.5f, 0.67f); close()
        }
    }
}
