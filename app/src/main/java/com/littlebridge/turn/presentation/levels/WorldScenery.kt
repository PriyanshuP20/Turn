package com.littlebridge.turn.presentation.levels

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedurally generated scenery that turns each world section into a
 * layered sunset diorama (reference: "sunset journey" map).
 *
 * Every world gets a deterministic composition — a big cream sun, flat
 * mauve clouds, distant plum mesas, a winding river and fresh green hills
 * with corner foliage — seeded from the world index so it is stable across
 * recompositions and identical between sessions.
 *
 * Depth model (back → front):
 *  1. Sun + halo              (parallax ×6)
 *  2. Flat clouds             (parallax ×10, gentle drift)
 *  3. Distant mesas           (parallax ×12)
 *  4. River                   (parallax ×20)
 *  5. Green hills + foliage   (parallax ×30)
 *  6. Depth fog into the horizon
 *
 * Perf contract (matches the map's ambient-motion rules):
 *  - All geometry is precomputed once per section in [buildWorldScenery]
 *    (remembered) — the draw phase only replays stored [Path]s.
 *  - Cloud drift animates ONLY where the ambient breath phase is non-null
 *    (the current world, motion enabled); every other section is still.
 *  - Parallax is supplied as a lambda and read during the draw phase, so
 *    scrolling never recomposes — it only repaints, which scrolling does
 *    anyway.
 */
internal class WorldScenery(
    val mesasPath: Path,
    val hillsPath: Path,
    val riverPath: Path,
    val riverWidth: Float,
    val sun: Sun,
    val clouds: List<Cloud>,
    val foliage: List<Leaf>,
    val foliagePaths: List<Pair<Path, Color>>,
) {
    /** The world's sun — big, cream, low over the horizon. */
    internal data class Sun(
        val cx: Float,
        val cy: Float,
        val r: Float,
    )

    /** A flat rounded cloud drifting horizontally; [phase] offsets its loop. */
    internal data class Cloud(
        val cy: Float,
        val halfW: Float,
        val halfH: Float,
        val phase: Float,
        val drift: Float,
    )

    /** One broad tropical leaf rising from a bottom corner. */
    internal data class Leaf(
        val cornerX: Float,
        val baseY: Float,
        val angleDeg: Float,
        val length: Float,
        val width: Float,
        val color: Color,
    )
}

/**
 * Builds the deterministic scenery for one world. [width]/[height] are the
 * section canvas dimensions in pixels.
 */
internal fun buildWorldScenery(
    worldIndex: Int,
    width: Float,
    height: Float,
): WorldScenery {
    val random = Random(worldIndex * 7919 + 31)

    val mesasPath =
        ridgePath(
            width = width,
            height = height,
            baseFraction = 0.52f,
            ampFraction = 0.16f,
            segments = 6,
            jagged = true,
            random = random,
        )
    val hillsPath =
        ridgePath(
            width = width,
            height = height,
            baseFraction = 0.76f,
            ampFraction = 0.06f,
            segments = 4,
            jagged = false,
            random = random,
        )

    // A river winding in from the right edge, widening toward the hills.
    val riverPath =
        Path().apply {
            val startX = width * 1.02f
            val startY = height * 0.56f
            moveTo(startX, startY)
            cubicTo(
                width * 0.78f,
                height * 0.60f,
                width * 0.88f,
                height * 0.68f,
                width * 0.62f,
                height * 0.74f,
            )
            cubicTo(
                width * 0.44f,
                height * 0.79f,
                width * 0.52f,
                height * 0.86f,
                width * 0.30f,
                height * 0.92f,
            )
        }

    val sun =
        WorldScenery.Sun(
            cx = width * (0.66f + random.nextFloat() * 0.16f),
            cy = height * (0.30f + random.nextFloat() * 0.08f),
            r = width * (0.085f + random.nextFloat() * 0.025f),
        )

    val clouds =
        List(3) {
            WorldScenery.Cloud(
                cy = height * (0.10f + random.nextFloat() * 0.22f),
                halfW = width * (0.09f + random.nextFloat() * 0.07f),
                halfH = width * (0.026f + random.nextFloat() * 0.014f),
                phase = random.nextFloat(),
                drift = width * (0.08f + random.nextFloat() * 0.12f),
            )
        }

    val foliage = buildCornerFoliage(width, height)
    val foliagePaths = foliage.map { leaf -> buildLeafPath(leaf) to leaf.color.copy(alpha = 0.92f) }

    return WorldScenery(mesasPath, hillsPath, riverPath, width * 0.05f, sun, clouds, foliage, foliagePaths)
}

/** A small fan of broad tropical leaves on each bottom corner. */
private fun buildCornerFoliage(
    width: Float,
    height: Float,
): List<WorldScenery.Leaf> {
    val leafColors =
        listOf(
            Color(0xFF5FAE5A),
            Color(0xFF3E7A46),
            Color(0xFFE8654F),
            Color(0xFFF09A4A),
        )
    return buildList {
        listOf(64f, 42f, 40f, 18f).forEachIndexed { i, angle ->
            add(
                WorldScenery.Leaf(
                    cornerX = width * 0.02f,
                    baseY = height * 0.985f,
                    angleDeg = angle,
                    length = width * (0.16f + 0.05f * (i % 2)),
                    width = width * 0.05f,
                    color = leafColors[i % leafColors.size],
                ),
            )
        }
        listOf(116f, 138f, 140f, 162f).forEachIndexed { i, angle ->
            add(
                WorldScenery.Leaf(
                    cornerX = width * 0.98f,
                    baseY = height * 0.985f,
                    angleDeg = angle,
                    length = width * (0.16f + 0.05f * (i % 2)),
                    width = width * 0.05f,
                    color = leafColors[(i + 1) % leafColors.size],
                ),
            )
        }
    }
}

/**
 * One terrain silhouette filling from [baseFraction] of the canvas height
 * down to the bottom. Jagged ridges are sharp mesa lines; smooth ones roll
 * through quadratic midpoints.
 */
private fun ridgePath(
    width: Float,
    height: Float,
    baseFraction: Float,
    ampFraction: Float,
    segments: Int,
    jagged: Boolean,
    random: Random,
): Path {
    val baseY = height * baseFraction
    val amp = height * ampFraction
    val points =
        List(segments + 1) { i ->
            Offset(
                x = width * i / segments.toFloat(),
                y = baseY - random.nextFloat() * amp,
            )
        }
    return Path().apply {
        moveTo(0f, height)
        lineTo(points.first().x, points.first().y)
        if (jagged) {
            points.drop(1).forEach { point -> lineTo(point.x, point.y) }
        } else {
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val cur = points[i]
                quadraticBezierTo(
                    prev.x,
                    prev.y,
                    (prev.x + cur.x) / 2f,
                    (prev.y + cur.y) / 2f,
                )
            }
            lineTo(points.last().x, points.last().y)
        }
        lineTo(width, height)
        close()
    }
}

/**
 * Paints one world's diorama over its sky. [breath] is the ambient phase
 * (null = draw everything still); [parallax] is the section's viewport
 * position in [-1, 1] used to shift the layers at different rates.
 * [skyTop]/[skyBottom] are the world's own sky colors — clouds and fog
 * blend from them so every region reads as its own atmosphere.
 */
internal fun DrawScope.drawWorldScenery(
    scenery: WorldScenery,
    skyTop: Color,
    skyBottom: Color,
    breath: Float?,
    parallax: Float,
) {
    val mesaColor = lerp(skyBottom, Color(0xFF6E4460), 0.32f).copy(alpha = 0.78f)
    val cloudColor = lerp(skyTop, skyBottom, 0.55f).copy(alpha = 0.45f)
    val hillFar = lerp(Color(0xFF8FC878), skyBottom, 0.22f)
    val hillNear = lerp(Color(0xFF6FB354), skyBottom, 0.12f)
    val riverColor = lerp(Color(0xFFA8D8E8), skyTop, 0.22f)

    drawSun(scenery.sun, parallax)
    drawClouds(scenery.clouds, cloudColor, breath, parallax)
    drawRidge(scenery.mesasPath, mesaColor, parallax * 12f)
    drawRiver(scenery.riverPath, scenery.riverWidth, riverColor, parallax * 20f)
    drawRidge(scenery.hillsPath, hillFar, parallax * 26f)
    drawRidge(scenery.hillsPath, hillNear, parallax * 30f)
    drawFoliage(scenery.foliagePaths, parallax * 30f)
    drawDepthFog(skyBottom)
}

/** Big cream sun with a soft warm halo, low over the horizon. */
private fun DrawScope.drawSun(
    sun: WorldScenery.Sun,
    parallax: Float,
) {
    translate(0f, -parallax * 6f) {
        val center = Offset(sun.cx, sun.cy)
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE9B8).copy(alpha = 0.55f), Color.Transparent),
                    center = center,
                    radius = sun.r * 2.1f,
                ),
            radius = sun.r * 2.1f,
            center = center,
        )
        drawCircle(Color(0xFFFFF3D6), sun.r, center)
    }
}

/** Flat mauve cloud puffs drifting sideways. */
private fun DrawScope.drawClouds(
    clouds: List<WorldScenery.Cloud>,
    color: Color,
    breath: Float?,
    parallax: Float,
) {
    translate(0f, -parallax * 10f) {
        clouds.forEach { cloud ->
            val drift =
                if (breath != null) {
                    sin((breath + cloud.phase) * 2f * PI.toFloat()) * cloud.drift
                } else {
                    0f
                }
            val cx = size.width / 2f + drift
            val cy = cloud.cy
            // Three overlapping puffs read as one flat cloud.
            drawOval(color, Offset(cx - cloud.halfW, cy - cloud.halfH), Size(cloud.halfW * 2f, cloud.halfH * 2f))
            drawOval(
                color,
                Offset(cx - cloud.halfW * 0.55f, cy - cloud.halfH * 1.7f),
                Size(cloud.halfW * 1.1f, cloud.halfH * 1.6f),
            )
            drawOval(
                color,
                Offset(cx + cloud.halfW * 0.15f, cy - cloud.halfH * 1.1f),
                Size(cloud.halfW * 0.9f, cloud.halfH * 1.3f),
            )
        }
    }
}

private fun DrawScope.drawRidge(
    path: Path,
    color: Color,
    parallaxShift: Float,
) {
    translate(0f, -parallaxShift) { drawPath(path, color) }
}

/** The river — a soft light-blue band winding in from the right edge. */
private fun DrawScope.drawRiver(
    path: Path,
    widthPx: Float,
    color: Color,
    parallaxShift: Float,
) {
    translate(0f, -parallaxShift) {
        drawPath(
            path,
            color.copy(alpha = 0.9f),
            style =
                androidx.compose.ui.graphics.drawscope.Stroke(
                    width = widthPx,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
        )
    }
}

/** Precomputes the quadratic-bezier leaf path so the draw phase never allocates. */
private fun buildLeafPath(leaf: WorldScenery.Leaf): Path {
    val rad = Math.toRadians(leaf.angleDeg.toDouble())
    val dir = Offset(cos(rad).toFloat(), -sin(rad).toFloat())
    val tip = Offset(leaf.cornerX, leaf.baseY) + dir * leaf.length
    val delta = tip - Offset(leaf.cornerX, leaf.baseY)
    val len = kotlin.math.sqrt(delta.x * delta.x + delta.y * delta.y)
    if (len <= 0f) return Path()
    val unit = delta / len
    val perp = Offset(-unit.y, unit.x)
    val mid = Offset(leaf.cornerX, leaf.baseY) + unit * (len * 0.5f)
    return Path().apply {
        moveTo(leaf.cornerX, leaf.baseY)
        quadraticBezierTo(
            mid.x + perp.x * leaf.width,
            mid.y + perp.y * leaf.width,
            tip.x,
            tip.y,
        )
        quadraticBezierTo(
            mid.x - perp.x * leaf.width,
            mid.y - perp.y * leaf.width,
            leaf.cornerX,
            leaf.baseY,
        )
        close()
    }
}

/** Broad tropical leaves fanning up from the bottom corners. */
private fun DrawScope.drawFoliage(
    foliagePaths: List<Pair<Path, Color>>,
    parallaxShift: Float,
) {
    translate(0f, -parallaxShift) {
        foliagePaths.forEach { (path, color) ->
            drawPath(path, color)
        }
    }
}

/**
 * A gradient veil over the lower part of the section so consecutive worlds
 * read as separate regions sinking into their own horizon.
 */
private fun DrawScope.drawDepthFog(skyBottom: Color) {
    val fogTop = size.height * 0.86f
    drawRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(Color.Transparent, skyBottom.copy(alpha = 0.55f)),
                startY = fogTop,
                endY = size.height,
            ),
        topLeft = Offset(0f, fogTop),
        size = Size(size.width, size.height - fogTop),
    )
}
