package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Hugeicons Stroke Rounded icon set (24×24 grid, 1.5–1.65 stroke, rounded caps & joins)
 * matching the style showcased at https://21st.dev/community/icons/hugeicons.
 *
 * Each vector is built lazily and cached once for zero allocation overhead during recomposition.
 */
object HugeIcons {

    private fun buildStrokeIcon(
        name: String,
        paths: List<String>,
        strokeWidth: Float = 1.6f,
        fillPaths: List<String> = emptyList(),
        autoMirror: Boolean = false,
    ): ImageVector {
        val builder = ImageVector.Builder(
            name = "HugeIcons.$name",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = autoMirror,
        )
        paths.forEach { d ->
            builder.addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        fillPaths.forEach { d ->
            builder.addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = SolidColor(Color.Black),
                stroke = null,
            )
        }
        return builder.build()
    }

    // --- Navigation & Chrome ---

    val Menu02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Menu02",
            paths = listOf("M4 5L20 5M4 12L16 12M4 19L12 19"),
            strokeWidth = 1.75f,
        )
    }

    val MenuThreeLine: ImageVector by lazy {
        buildStrokeIcon(
            name = "MenuThreeLine",
            paths = listOf("M4 5.5L20 5.5M4 12L20 12M4 18.5L14 18.5"),
            strokeWidth = 1.75f,
        )
    }

    val BubbleChat: ImageVector by lazy {
        buildStrokeIcon(
            name = "BubbleChat",
            paths = listOf(
                "M12 21.5A9.5 9.5 0 1 0 2.5 12c0 1.338 0.164 2.56 0.619 3.695c0.699 1.742 0.563 3.23 -0.619 4.805c1.361 0.664 3.368 0.642 4.5 -0.427a9.44 9.44 0 0 0 5 1.427Z",
            ),
        )
    }

    val BubbleChatWave: ImageVector by lazy {
        buildStrokeIcon(
            name = "BubbleChatWave",
            paths = listOf(
                "M12 21.5A9.5 9.5 0 1 0 2.5 12c0 1.338 0.164 2.56 0.619 3.695c0.699 1.742 0.563 3.23 -0.619 4.805c1.361 0.664 3.368 0.642 4.5 -0.427a9.44 9.44 0 0 0 5 1.427Z",
                "M7.5 12.2c0.8 -1.8 1.9 -1.8 2.7 0c0.8 1.8 1.9 1.8 2.7 0c0.8 -1.8 1.9 -1.8 2.7 0",
            ),
        )
    }

    val Task01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Task01",
            paths = listOf(
                "M13.5 2h-5a1.5 1.5 0 1 0 0 3h5a1.5 1.5 0 1 0 0 -3M7 15h3.5M7 11h8",
                "M19 13V9.483c0 -2.829 0 -4.243 -0.879 -5.122C17.48 3.722 16.553 3.548 15 3.5M14 22H9c-2.828 0 -4.243 0 -5.121 -0.88C3 20.242 3 18.828 3 16V9.482c0 -2.829 0 -4.243 0.879 -5.122C4.52 3.722 5.447 3.548 7 3.5M21 19h-6M18 22v-6",
            ),
        )
    }

    val CheckList: ImageVector by lazy {
        buildStrokeIcon(
            name = "CheckList",
            paths = listOf(
                "M11 6L21 6M11 12L21 12M11 18L21 18",
                "M3 7.393S4 8.045 4.5 9C4.5 9 6 5.25 8 4",
                "M3 16.393S4 17.045 4.5 18C4.5 18 6 14.25 8 13",
            ),
            strokeWidth = 1.65f,
        )
    }

    val TasksSliders: ImageVector by lazy {
        buildStrokeIcon(
            name = "TasksSliders",
            paths = listOf(
                "M3.5 7.8L5.6 9.8L9.2 5.8",
                "M12 7.8L20.5 7.8",
                "M3.5 16.4L13 16.4",
                "M18.2 13.9A2.5 2.5 0 1 0 18.2 18.9A2.5 2.5 0 1 0 18.2 13.9Z",
            ),
            strokeWidth = 1.7f,
        )
    }

    val NoteEdit: ImageVector by lazy {
        buildStrokeIcon(
            name = "NoteEdit",
            paths = listOf(
                "M15.5 2v3M6.5 2v3M11 2v3M19 12v-1.5c0 -3.3 0 -4.95 -1.025 -5.975S15.3 3.5 12 3.5h-2c-3.3 0 -4.95 0 -5.975 1.025S3 7.2 3 10.5V15c0 3.3 0 4.95 1.025 5.975S6.7 22 10 22h1M7 15h4M7 11h8",
                "M15.737 21.653L14 22l0.347 -1.737c0.07 -0.352 0.244 -0.676 0.499 -0.93l4.065 -4.066a0.91 0.91 0 0 1 1.288 0l0.534 0.534a0.91 0.91 0 0 1 0 1.288l-4.065 4.065a1.8 1.8 0 0 1 -0.931 0.499Z",
            ),
        )
    }

    val Laptop: ImageVector by lazy {
        buildStrokeIcon(
            name = "Laptop",
            paths = listOf(
                "M3 16h18M6 12V6c0 -1.105 0.895 -2 2 -2h8c1.105 0 2 0.895 2 2v6M2 19h20a1 1 0 0 1 1 1v0a1 1 0 0 1 -1 1H2a1 1 0 0 1 -1 -1v0a1 1 0 0 1 1 -1Z",
            ),
        )
    }

    val GridView: ImageVector by lazy {
        buildStrokeIcon(
            name = "GridView",
            paths = listOf(
                "M3.5 9V5.5C3.5 4.395 4.395 3.5 5.5 3.5H9C10.105 3.5 11 4.395 11 5.5V9C11 10.105 10.105 11 9 11H5.5C4.395 11 3.5 10.105 3.5 9Z",
                "M13 9V5.5C13 4.395 13.895 3.5 15 3.5H18.5C19.605 3.5 20.5 4.395 20.5 5.5V9C20.5 10.105 19.605 11 18.5 11H15C13.895 11 13 10.105 13 9Z",
                "M3.5 18.5V15C3.5 13.895 4.395 13 5.5 13H9C10.105 13 11 13.895 11 15V18.5C11 19.605 10.105 20.5 9 20.5H5.5C4.395 20.5 3.5 19.605 3.5 18.5Z",
                "M13 18.5V15C13 13.895 13.895 13 15 13H18.5C19.605 13 20.5 13.895 20.5 15V18.5C20.5 19.605 19.605 20.5 18.5 20.5H15C13.895 20.5 13 19.605 13 18.5Z",
            ),
        )
    }

    val Search01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Search01",
            paths = listOf(
                "M17 17L21 21",
                "M19 11a8 8 0 1 0 -16 0a8 8 0 0 0 16 0Z",
            ),
            strokeWidth = 1.7f,
        )
    }

    val FilterHorizontal: ImageVector by lazy {
        buildStrokeIcon(
            name = "FilterHorizontal",
            paths = listOf(
                "M3 7h3M3 17h6M18 17h3M15 7h6",
                "M6 7c0 -0.932 0 -1.398 0.152 -1.765a2 2 0 0 1 1.083 -1.083C7.602 4 8.068 4 9 4s1.398 0 1.765 0.152a2 2 0 0 1 1.083 1.083C12 5.602 12 6.068 12 7s0 1.398 -0.152 1.765a2 2 0 0 1 -1.083 1.083C10.398 10 9.932 10 9 10s-1.398 0 -1.765 -0.152a2 2 0 0 1 -1.083 -1.083C6 8.398 6 7.932 6 7Z",
                "M12 17c0 -0.932 0 -1.398 0.152 -1.765a2 2 0 0 1 1.083 -1.083C13.602 14 14.068 14 15 14s1.398 0 1.765 0.152a2 2 0 0 1 1.083 1.083C18 15.602 18 16.068 18 17s0 1.398 -0.152 1.765a2 2 0 0 1 -1.083 1.083C16.398 20 15.932 20 15 20s-1.398 0 -1.765 -0.152a2 2 0 0 1 -1.083 -1.083C12 18.398 12 17.932 12 17Z",
            ),
        )
    }

    val Sorting05: ImageVector by lazy {
        buildStrokeIcon(
            name = "Sorting05",
            paths = listOf(
                "M11 10h7M11 14h5M11 18h3M11 6h10",
                "M7 18.813C6.607 19.255 5.56 21 5 21M3 18.813C3.393 19.255 4.44 21 5 21M5 21v-6",
                "M3 5.188C3.393 4.745 4.44 3 5 3M7 5.188C6.607 4.745 5.56 3 5 3M5 3v6",
            ),
        )
    }

    val Add01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Add01",
            paths = listOf("M12 4L12 20M4 12L20 12"),
            strokeWidth = 1.85f,
        )
    }

    val Cancel01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Cancel01",
            paths = listOf("M19 5L5 19M5 5L19 19"),
            strokeWidth = 1.75f,
        )
    }

    val MoreHorizontal: ImageVector by lazy {
        buildStrokeIcon(
            name = "MoreHorizontal",
            paths = emptyList(),
            fillPaths = listOf(
                "M12 10.4a1.6 1.6 0 1 0 0 3.2a1.6 1.6 0 1 0 0 -3.2Z",
                "M18.5 10.4a1.6 1.6 0 1 0 0 3.2a1.6 1.6 0 1 0 0 -3.2Z",
                "M5.5 10.4a1.6 1.6 0 1 0 0 3.2a1.6 1.6 0 1 0 0 -3.2Z",
            ),
        )
    }

    val ArrowLeft01: ImageVector by lazy {
        buildStrokeIcon(
            name = "ArrowLeft01",
            paths = listOf("M15 6c0 0 -6 4.419 -6 6s6 6 6 6"),
            strokeWidth = 1.75f,
            autoMirror = true,
        )
    }

    val ArrowRight01: ImageVector by lazy {
        buildStrokeIcon(
            name = "ArrowRight01",
            paths = listOf("M9 6c0 0 6 4.419 6 6s-6 6 -6 6"),
            strokeWidth = 1.75f,
            autoMirror = true,
        )
    }

    val ArrowDown01: ImageVector by lazy {
        buildStrokeIcon(
            name = "ArrowDown01",
            paths = listOf("M18 9s-4.419 6 -6 6s-6 -6 -6 -6"),
            strokeWidth = 1.75f,
        )
    }

    // --- Composer & Voice ---

    val Mic01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Mic01",
            paths = listOf(
                "M12 15a4 4 0 0 0 4 -4V6a4 4 0 1 0 -8 0v5a4 4 0 0 0 4 4Z",
                "M19 11a7 7 0 0 1 -14 0",
                "M12 18v3M9 21h6",
            ),
        )
    }

    val MicOff01: ImageVector by lazy {
        buildStrokeIcon(
            name = "MicOff01",
            paths = listOf(
                "M8.157 4.157A4.5 4.5 0 0 1 16.5 6.5v5c0 0.31 -0.03 0.61 -0.092 0.908M7.5 7.5v4a4.5 4.5 0 0 0 7.422 3.422",
                "M2 2L22 22",
                "M12 19h-0.417A7.18 7.18 0 0 1 4.5 13M12 19h0.417a7.17 7.17 0 0 0 4.77 -1.813M12 19v3M19.5 13a7.2 7.2 0 0 1 -0.597 1.903",
            ),
        )
    }

    val AudioWave01: ImageVector by lazy {
        buildStrokeIcon(
            name = "AudioWave01",
            paths = listOf(
                "M4 10L4 14M8 6.5L8 17.5M12 4L12 20M16 7.5L16 16.5M20 10.5L20 13.5",
            ),
            strokeWidth = 1.85f,
        )
    }

    val Sent: ImageVector by lazy {
        buildStrokeIcon(
            name = "Sent",
            paths = listOf(
                "M21.048 3.053C18.87 0.707 2.486 6.453 2.5 8.55c0.015 2.379 6.398 3.11 8.167 3.607c1.064 0.299 1.349 0.604 1.594 1.72c1.111 5.052 1.67 7.566 2.94 7.622c2.027 0.09 7.972 -16.158 5.847 -18.447Z",
                "M11.5 12.5L15 9",
            ),
        )
    }

    val Attachment01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Attachment01",
            paths = listOf(
                "M5.823 12L4.28 10.456a4.367 4.367 0 1 1 6.177 -6.177l9.265 9.265a4.368 4.368 0 0 1 -6.177 6.177l-3.474 -3.475a2.73 2.73 0 0 1 3.86 -3.86l1.93 1.93",
            ),
        )
    }

    // --- Content & Actions ---

    val Mail01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Mail01",
            paths = listOf(
                "M2 6c0 -1.886 0 -2.828 0.586 -3.414S4.114 2 6 2h12c1.886 0 2.828 0 3.414 0.586S22 4.114 22 6v12c0 1.886 0 2.828 -0.586 3.414S19.886 22 18 22H6c-1.886 0 -2.828 0 -3.414 -0.586S2 19.886 2 18V6Z",
                "M2 7L10.037 11.822c1.678 1.007 2.248 1.007 3.926 0L22 7",
            ),
        )
    }

    val Calendar03: ImageVector by lazy {
        buildStrokeIcon(
            name = "Calendar03",
            paths = listOf(
                "M16 2v4M8 2v4M3 10h18",
                "M21 9v6c0 3.771 0 5.657 -1.172 6.828S16.771 22 13 22h-2c-3.771 0 -5.657 0 -6.828 -1.172S3 17.771 3 14v-5c0 -3.771 0 -5.657 1.172 -6.828S7.229 3 11 3h2c3.771 0 5.657 0 6.828 1.172S21 5.229 21 9Z",
            ),
        )
    }

    val Layers01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Layers01",
            paths = listOf(
                "M8.643 3.146l-1.705 0.788C4.313 5.147 3 5.754 3 6.75s1.313 1.603 3.938 2.816l1.705 0.788c1.652 0.764 2.478 1.146 3.357 1.146s1.705 -0.382 3.357 -1.146l1.705 -0.788C19.687 8.353 21 7.746 21 6.75s-1.313 -1.603 -3.938 -2.816l-1.705 -0.788C13.705 2.382 12.879 2 12 2s-1.705 0.382 -3.357 1.146Z",
                "M20.788 11.097c0.141 0.199 0.212 0.406 0.212 0.634c0 0.982 -1.313 1.58 -3.938 2.776l-1.705 0.777c-1.652 0.753 -2.478 1.13 -3.357 1.13s-1.705 -0.377 -3.357 -1.13l-1.705 -0.777C4.313 13.311 3 12.713 3 11.731c0 -0.228 0.07 -0.435 0.212 -0.634",
                "M20.377 16.266c0.415 0.331 0.623 0.661 0.623 1.052c0 0.981 -1.313 1.58 -3.938 2.776l-1.705 0.777C13.705 21.624 12.879 22 12 22s-1.705 -0.376 -3.357 -1.13l-1.705 -0.776C4.313 18.898 3 18.299 3 17.318c0 -0.391 0.208 -0.72 0.623 -1.052",
            ),
        )
    }

    val Briefcase01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Briefcase01",
            paths = listOf(
                "M2.001 8.5L2 13.997c-0.001 3.3 -0.002 4.951 1.023 5.977S5.698 21 9 21h6c3.3 0 4.949 0 5.974 -1.025S22 17.3 22 14.001l0.001 -5.501M8.499 6.5c0 -1.404 0 -2.107 0.337 -2.611a2 2 0 0 1 0.551 -0.552C9.892 3 10.594 3 12 3c1.404 0 2.106 0 2.61 0.337a2 2 0 0 1 0.553 0.552c0.337 0.504 0.337 1.207 0.337 2.611",
                "M3.999 6.5h15.999a2 2 0 0 1 2 2a4 4 0 0 1 -4 4H5.999a4 4 0 0 1 -4 -4a2 2 0 0 1 2 -2ZM9.999 12.5v1c0 0.465 0 0.697 0.05 0.888a1.5 1.5 0 0 0 1.061 1.06c0.191 0.052 0.424 0.052 0.889 0.052s0.697 0 0.888 -0.051a1.5 1.5 0 0 0 1.06 -1.06c0.052 -0.191 0.052 -0.424 0.052 -0.889v-1",
            ),
        )
    }

    val Sparkles: ImageVector by lazy {
        buildStrokeIcon(
            name = "Sparkles",
            paths = listOf(
                "M15 2l0.539 2.392a5.39 5.39 0 0 0 4.07 4.07L22 9l-2.392 0.539a5.39 5.39 0 0 0 -4.07 4.07L15 16l-0.539 -2.392a5.39 5.39 0 0 0 -4.07 -4.07L8 9l2.392 -0.539a5.39 5.39 0 0 0 4.07 -4.07Z",
                "M7 12l0.385 1.708a3.85 3.85 0 0 0 2.907 2.907L12 17l-1.708 0.385a3.85 3.85 0 0 0 -2.907 2.907L7 22l-0.385 -1.708a3.85 3.85 0 0 0 -2.907 -2.907L2 17l1.708 -0.385a3.85 3.85 0 0 0 2.907 -2.907Z",
            ),
            strokeWidth = 1.55f,
        )
    }

    val Bulb: ImageVector by lazy {
        buildStrokeIcon(
            name = "Bulb",
            paths = listOf(
                "M9 17.5h6M10 21h4",
                "M12 3a6.5 6.5 0 0 0 -3.8 11.77c0.53 0.39 0.8 1.02 0.8 1.68v1.05h6v-1.05c0 -0.66 0.27 -1.29 0.8 -1.68A6.5 6.5 0 0 0 12 3Z",
            ),
        )
    }

    val Cloud: ImageVector by lazy {
        buildStrokeIcon(
            name = "Cloud",
            paths = listOf(
                "M17.5 19H7a4.5 4.5 0 0 1 -0.66 -8.95A5.5 5.5 0 0 1 17 8.5a4 4 0 0 1 0.5 10.5Z",
            ),
        )
    }

    val Pin: ImageVector by lazy {
        buildStrokeIcon(
            name = "Pin",
            paths = listOf(
                "M3 21l5 -5",
                "M13.259 18.871c-3.744 -0.85 -7.28 -4.386 -8.13 -8.13c-0.135 -0.592 -0.202 -0.888 -0.007 -1.369c0.194 -0.48 0.433 -0.63 0.909 -0.927c1.076 -0.672 2.242 -0.886 3.451 -0.78c1.697 0.151 2.546 0.226 2.97 0.005c0.423 -0.22 0.71 -0.736 1.286 -1.767l0.728 -1.307c0.48 -0.86 0.72 -1.291 1.285 -1.494s0.905 -0.08 1.585 0.166a5.63 5.63 0 0 1 3.396 3.396c0.246 0.68 0.369 1.02 0.166 1.585c-0.203 0.564 -0.633 0.804 -1.494 1.285l-1.337 0.745c-1.03 0.574 -1.544 0.862 -1.765 1.289c-0.22 0.428 -0.14 1.258 0.02 2.918c0.118 1.22 -0.085 2.394 -0.766 3.484c-0.298 0.476 -0.447 0.714 -0.928 0.909c-0.48 0.194 -0.777 0.127 -1.37 -0.008Z",
            ),
        )
    }

    val PinFilled: ImageVector by lazy {
        buildStrokeIcon(
            name = "PinFilled",
            paths = listOf("M3 21l5 -5"),
            fillPaths = listOf(
                "M13.259 18.871c-3.744 -0.85 -7.28 -4.386 -8.13 -8.13c-0.135 -0.592 -0.202 -0.888 -0.007 -1.369c0.194 -0.48 0.433 -0.63 0.909 -0.927c1.076 -0.672 2.242 -0.886 3.451 -0.78c1.697 0.151 2.546 0.226 2.97 0.005c0.423 -0.22 0.71 -0.736 1.286 -1.767l0.728 -1.307c0.48 -0.86 0.72 -1.291 1.285 -1.494s0.905 -0.08 1.585 0.166a5.63 5.63 0 0 1 3.396 3.396c0.246 0.68 0.369 1.02 0.166 1.585c-0.203 0.564 -0.633 0.804 -1.494 1.285l-1.337 0.745c-1.03 0.574 -1.544 0.862 -1.765 1.289c-0.22 0.428 -0.14 1.258 0.02 2.918c0.118 1.22 -0.085 2.394 -0.766 3.484c-0.298 0.476 -0.447 0.714 -0.928 0.909c-0.48 0.194 -0.777 0.127 -1.37 -0.008Z",
            ),
            strokeWidth = 1.7f,
        )
    }

    val Copy01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Copy01",
            paths = listOf(
                "M7.5 14.5c0 -3.3 0 -4.95 1.025 -5.975S11.2 7.5 14.5 7.5s4.95 0 5.975 1.025S21.5 11.2 21.5 14.5s0 4.95 -1.025 5.975S17.8 21.5 14.5 21.5s-4.95 0 -5.975 -1.025S7.5 17.8 7.5 14.5Z",
                "M7.5 16.5c-1.396 0 -2.095 0 -2.656 -0.196a3.5 3.5 0 0 1 -2.148 -2.148C2.5 13.595 2.5 12.896 2.5 11.5v-2c0 -3.3 0 -4.95 1.025 -5.975S6.2 2.5 9.5 2.5h2c1.396 0 2.095 0 2.656 0.196a3.5 3.5 0 0 1 2.148 2.148c0.196 0.561 0.196 1.26 0.196 2.656",
            ),
        )
    }

    val PencilEdit01: ImageVector by lazy {
        buildStrokeIcon(
            name = "PencilEdit01",
            paths = listOf(
                "M15.214 5.982l1.402 -1.401a1.982 1.982 0 0 1 2.803 2.803l-1.401 1.402m-2.804 -2.804L6.98 14.216c-1.045 1.046 -1.568 1.568 -1.924 2.205S4.342 18.561 4 20c1.438 -0.342 2.942 -0.7 3.579 -1.056s1.16 -0.879 2.205 -1.924l8.234 -8.234m-2.804 -2.804l2.804 2.804",
                "M11 20h6",
            ),
        )
    }

    val Delete02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Delete02",
            paths = listOf(
                "M19.5 5.5l-0.62 10.025c-0.158 2.561 -0.237 3.842 -0.88 4.763a4 4 0 0 1 -1.2 1.128c-0.957 0.584 -2.24 0.584 -4.806 0.584c-2.57 0 -3.855 0 -4.814 -0.585a4 4 0 0 1 -1.2 -1.13c-0.642 -0.921 -0.722 -2.202 -0.88 -4.763L4.5 5.5",
                "M3 5.5h18",
                "M9 5.5V3.8c0 -0.93 0 -1.395 0.182 -1.75a1.5 1.5 0 0 1 0.658 -0.658C10.195 1.2 10.66 1.2 11.59 1.2h0.82c0.93 0 1.395 0 1.75 0.182a1.5 1.5 0 0 1 0.658 0.658c0.182 0.355 0.182 0.82 0.182 1.75V5.5",
                "M10 10.5v6M14 10.5v6",
            ),
        )
    }

    val Share08: ImageVector by lazy {
        buildStrokeIcon(
            name = "Share08",
            paths = listOf(
                "M21 6.5a2.5 2.5 0 1 0 -5 0a2.5 2.5 0 0 0 5 0Z",
                "M8 12a2.5 2.5 0 1 0 -5 0a2.5 2.5 0 0 0 5 0Z",
                "M21 17.5a2.5 2.5 0 1 0 -5 0a2.5 2.5 0 0 0 5 0Z",
                "M7.8 10.9L16.2 7.4M7.8 13.1L16.2 16.6",
            ),
        )
    }

    val Tick02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Tick02",
            paths = listOf("M5 13l4 4L19 7"),
            strokeWidth = 2.0f,
        )
    }

    val CheckmarkCircle02: ImageVector by lazy {
        buildStrokeIcon(
            name = "CheckmarkCircle02",
            paths = listOf(
                "M22 12c0 -5.523 -4.477 -10 -10 -10S2 6.477 2 12s4.477 10 10 10s10 -4.477 10 -10Z",
                "M8 12.5l2.5 2.5L16 9",
            ),
        )
    }

    val File02: ImageVector by lazy {
        buildStrokeIcon(
            name = "File02",
            paths = listOf(
                "M8 17h8M8 13h4",
                "M13 2.5V3c0 2.828 0 4.243 0.879 5.121C14.757 9 16.172 9 19 9h0.5",
                "M20 10.657V14c0 3.771 0 5.657 -1.172 6.828S15.771 22 12 22s-5.657 0 -6.828 -1.172S4 17.771 4 14V9.456c0 -3.245 0 -4.868 0.886 -5.967a4 4 0 0 1 0.603 -0.603C6.59 2 8.211 2 11.456 2c0.705 0 1.058 0 1.381 0.114c0.07 0.024 0.135 0.05 0.197 0.082c0.31 0.148 0.559 0.397 1.058 0.896l4.736 4.736c0.579 0.578 0.867 0.868 1.02 1.235c0.152 0.368 0.152 0.776 0.152 1.594Z",
            ),
        )
    }

    val Presentation01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Presentation01",
            paths = listOf(
                "M2.5 11c0 2.828 0 4.243 0.879 5.121C4.257 17 5.672 17 8.5 17h7c2.828 0 4.243 0 5.121 -0.879c0.879 -0.878 0.879 -2.293 0.879 -5.121V8c0 -2.828 0 -4.243 -0.879 -5.121C19.743 2 18.328 2 15.5 2h-7c-2.828 0 -4.243 0 -5.121 0.879C2.5 3.757 2.5 5.172 2.5 8Z",
                "M7 22l5 -3l5 3M12 17v5",
            ),
        )
    }

    val Analytics01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Analytics01",
            paths = listOf(
                "M7 17v-4M12 17V7M17 11v6",
                "M2.5 12c0 -4.478 0 -6.718 1.391 -8.109S7.521 2.5 12 2.5c4.478 0 6.718 0 8.109 1.391S21.5 7.521 21.5 12c0 4.478 0 6.718 -1.391 8.109S16.479 21.5 12 21.5c-4.478 0 -6.718 0 -8.109 -1.391S2.5 16.479 2.5 12Z",
            ),
        )
    }

    val Brain02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Brain02",
            paths = listOf(
                "M12 4.5v15",
                "M12 6.5a3 3 0 0 0 -5.8 -0.8A3 3 0 0 0 4 10.6a3.5 3.5 0 0 0 0.8 6.4A3 3 0 0 0 10.5 18.5c0.6 0 1.1 -0.2 1.5 -0.5",
                "M12 6.5a3 3 0 0 1 5.8 -0.8A3 3 0 0 1 20 10.6a3.5 3.5 0 0 1 -0.8 6.4A3 3 0 0 1 13.5 18.5c-0.6 0 -1.1 -0.2 -1.5 -0.5",
                "M8.5 11.5h2M13.5 11.5h2",
            ),
        )
    }

    val Refresh: ImageVector by lazy {
        buildStrokeIcon(
            name = "Refresh",
            paths = listOf(
                "M20.5 8c-1.392 -3.179 -4.823 -5 -8.5 -5C7.029 3 3 7.029 3 12c0 1.487 0.36 2.89 1 4.125",
                "M21 3v5h-5",
                "M3.5 16c1.392 3.179 4.823 5 8.5 5c4.971 0 9 -4.029 9 -9c0 -1.487 -0.36 -2.89 -1 -4.125",
                "M3 21v-5h5",
            ),
        )
    }

    val BookmarkAdd01: ImageVector by lazy {
        buildStrokeIcon(
            name = "BookmarkAdd01",
            paths = listOf(
                "M12 3H8c-2.357 0 -3.536 0 -4.268 0.732S3 5.643 3 8v12.5a0.5 0.5 0 0 0 0.768 0.422L9.5 17.3l5.732 3.622A0.5 0.5 0 0 0 16 20.5V12",
                "M18 3v6M15 6h6",
            ),
        )
    }

    val Play: ImageVector by lazy {
        buildStrokeIcon(
            name = "Play",
            paths = listOf(
                "M18.891 12.846c-0.353 1.343 -2.024 2.292 -5.365 4.19c-3.23 1.835 -4.845 2.752 -6.146 2.384c-0.538 -0.152 -1.028 -0.442 -1.424 -0.841C5 17.614 5 15.743 5 12s0 -5.614 0.956 -6.579c0.396 -0.399 0.886 -0.689 1.424 -0.841c1.301 -0.368 2.916 0.549 6.146 2.384c3.341 1.898 5.012 2.847 5.365 4.19c0.146 0.556 0.146 1.136 0 1.692Z",
            ),
        )
    }

    val Ticket01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Ticket01",
            paths = listOf(
                "M2 9V7.5C2 5.614 2 4.672 2.586 4.086S4.114 3.5 6 3.5h12c1.886 0 2.828 0 3.414 0.586S22 5.614 22 7.5V9a3 3 0 0 0 0 6v1.5c0 1.886 0 2.828 -0.586 3.414S19.886 20.5 18 20.5H6c-1.886 0 -2.828 0 -3.414 -0.586S2 18.386 2 16.5V15a3 3 0 0 0 0 -6Z",
                "M15 3.5v2M15 18.5v2M15 10v4",
            ),
        )
    }

    val Sun01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Sun01",
            paths = listOf(
                "M17 12a5 5 0 1 1 -10 0a5 5 0 0 1 10 0Z",
                "M12 2v2M12 20v2M4.929 4.929l1.414 1.414M17.657 17.657l1.414 1.414M2 12h2M20 12h2M4.929 19.071l1.414 -1.414M17.657 6.343l1.414 -1.414",
            ),
        )
    }

    val Moon02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Moon02",
            paths = listOf(
                "M21.5 14.078C20.3 14.719 18.917 15.078 17.455 15.078C12.518 15.078 8.522 11.082 8.522 6.145C8.522 4.683 8.881 3.3 9.522 2.1C5.643 3.018 2.75 6.495 2.75 10.636C2.75 15.573 6.746 19.569 11.683 19.569C15.824 19.569 19.302 16.676 21.5 14.078Z",
            ),
        )
    }

    val Settings02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Settings02",
            paths = listOf(
                "M12 15.5a3.5 3.5 0 1 0 0 -7a3.5 3.5 0 0 0 0 7Z",
                "M19.4 15a1.65 1.65 0 0 0 0.33 1.82l0.06 0.06a2 2 0 1 1 -2.83 2.83l-0.06 -0.06a1.65 1.65 0 0 0 -1.82 -0.33a1.65 1.65 0 0 0 -1 1.51V21a2 2 0 1 1 -4 0v-0.09a1.65 1.65 0 0 0 -1 -1.51a1.65 1.65 0 0 0 -1.82 0.33l-0.06 0.06a2 2 0 1 1 -2.83 -2.83l0.06 -0.06a1.65 1.65 0 0 0 0.33 -1.82a1.65 1.65 0 0 0 -1.51 -1H3a2 2 0 1 1 0 -4h0.09a1.65 1.65 0 0 0 1.51 -1a1.65 1.65 0 0 0 -0.33 -1.82l-0.06 -0.06a2 2 0 1 1 2.83 -2.83l0.06 0.06a1.65 1.65 0 0 0 1.82 0.33H9a1.65 1.65 0 0 0 1 -1.51V3a2 2 0 1 1 4 0v0.09a1.65 1.65 0 0 0 1 1.51a1.65 1.65 0 0 0 1.82 -0.33l0.06 -0.06a2 2 0 1 1 2.83 2.83l-0.06 0.06a1.65 1.65 0 0 0 -0.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-0.09a1.65 1.65 0 0 0 -1.51 1Z",
            ),
            strokeWidth = 1.55f,
        )
    }

    val Clock01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Clock01",
            paths = listOf(
                "M12 22a10 10 0 1 0 0 -20a10 10 0 0 0 0 20Z",
                "M12 6v6l4 2",
            ),
        )
    }

    val Image01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Image01",
            paths = listOf(
                "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2Z",
                "M8.5 10a1.5 1.5 0 1 0 0 -3a1.5 1.5 0 0 0 0 3Z",
                "M21 15l-5 -5L5 21",
            ),
        )
    }

    val Notification02: ImageVector by lazy {
        buildStrokeIcon(
            name = "Notification02",
            paths = listOf(
                "M18 8a6 6 0 0 0 -12 0c0 7 -3 9 -3 9h18s-3 -2 -3 -9",
                "M13.73 21a2 2 0 0 1 -3.46 0",
            ),
        )
    }

    val Logout01: ImageVector by lazy {
        buildStrokeIcon(
            name = "Logout01",
            paths = listOf(
                "M9 21H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2h4",
                "M16 17l5 -5l-5 -5",
                "M21 12H9",
            ),
            autoMirror = true,
        )
    }

    val StopCircle: ImageVector by lazy {
        buildStrokeIcon(
            name = "StopCircle",
            paths = listOf(
                "M12 22a10 10 0 1 0 0 -20a10 10 0 0 0 0 20Z",
                "M9 9h6v6H9Z",
            ),
        )
    }
}
