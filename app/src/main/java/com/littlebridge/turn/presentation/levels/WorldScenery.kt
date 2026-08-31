package com.littlebridge.turn.presentation.levels

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import com.littlebridge.turn.ui.theme.Snow
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedurally generated scenery that turns each world section into a
 * layered diorama (doc: "premium atmospheric puzzle-game world map").
 *
 * Every world gets a deterministic composition — far jagged peaks, a
 * floating-island midground, near rolling hills, a celestial orb, stars
 * and drifting motes — seeded from the world index so it is stable across
 * recompositions and identical between sessions.
 *
 * Depth model (back → front):
 *  1. Orb + star field        (parallax ×1)
 *  2. Far jagged ridge        (parallax ×2)
 *  3. Floating islands        (parallax ×3.5, gentle bob)
 *  4. Mid rounded ridge       (parallax ×3)
 *  5. Drifting motes          (parallax ×4)
 *  6. Near ridge + depth fog  (parallax ×5)
 *
 * Perf contract (matches the map's ambient-motion rules):
 *  - All geometry is precomputed once per section in [buildWorldScenery]
 *    (remembered) — the draw phase only replays stored [Path]s.
 *  - Twinkle/bob/drift animate ONLY where the ambient breath phase is
 *    non-null (the current world, motion enabled); every other section is
 *    perfectly still.
 *  - Parallax is supplied as a lambda and read during the draw phase, so
 *    scrolling never recomposes — it only repaints, which scrolling does
 *    anyway.
 */
internal class WorldScenery(
    val farPath: Path,
    val midPath: Path,
    val nearPath: Path,
    val islands: List<Island>,
    val motes: List<Mote>,
    val stars: List<Star>,
    val orb: Orb,
    val clouds: List<Cloud>,
) {
    /** A floating rock with a keel; [phase] offsets its bob cycle. */
    internal data class Island(
        val cx: Float,
        val cy: Float,
        val halfW: Float,
        val halfH: Float,
        val phase: Float,
    )

    /** A dust mote drifting vertically around [cy] by ±[drift] px. */
    internal data class Mote(
        val cx: Float,
        val cy: Float,
        val r: Float,
        val phase: Float,
        val drift: Float,
    )

    /** A tiny background star; [phase] offsets its twinkle cycle. */
    internal data class Star(
        val cx: Float,
        val cy: Float,
        val r: Float,
        val phase: Float,
    )

    /** The world's celestial body — sun, moon or distant portal. */
    internal data class Orb(val cx: Float, val cy: Float, val r: Float)

    /** A soft cloud drifting horizontally; [phase] offsets its loop. */
    internal data class Cloud(
        val cy: Float,
        val halfW: Float,
        val halfH: Float,
        val phase: Float,
        val drift: Float,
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

    val farPath =
        ridgePath(
            width = width,
            height = height,
            baseFraction = 0.44f,
            ampFraction = 0.15f,
            segments = 7,
            jagged = true,
            random = random,
        )
    val midPath =
        ridgePath(
            width = width,
            height = height,
            baseFraction = 0.60f,
            ampFraction = 0.09f,
            segments = 5,
            jagged = false,
            random = random,
        )
    val nearPath =
        ridgePath(
            width = width,
            height = height,
            baseFraction = 0.82f,
            ampFraction = 0.05f,
            segments = 4,
            jagged = false,
            random = random,
        )

    val islands =
        List(2 + random.nextInt(2)) {
            WorldScenery.Island(
                cx = width * (0.14f + random.nextFloat() * 0.72f),
                cy = height * (0.16f + random.nextFloat() * 0.28f),
                halfW = width * (0.045f + random.nextFloat() * 0.045f),
                halfH = width * (0.018f + random.nextFloat() * 0.014f),
                phase = random.nextFloat(),
            )
        }

    val motes =
        List(9) {
            WorldScenery.Mote(
                cx = random.nextFloat() * width,
                cy = height * (0.08f + random.nextFloat() * 0.62f),
                r = 1.4f + random.nextFloat() * 2.4f,
                phase = random.nextFloat(),
                drift = 5f + random.nextFloat() * 9f,
            )
        }

    val stars =
        List(10 + (worldIndex % 4) * 6) {
            WorldScenery.Star(
                cx = random.nextFloat() * width,
                cy = height * random.nextFloat() * 0.40f,
                r = 0.8f + random.nextFloat() * 1.3f,
                phase = random.nextFloat(),
            )
        }

    val orb =
        WorldScenery.Orb(
            cx = width * (0.18f + random.nextFloat() * 0.64f),
            cy = height * (0.06f + random.nextFloat() * 0.09f),
            r = width * (0.045f + random.nextFloat() * 0.035f),
        )

    val clouds =
        List(3) {
            WorldScenery.Cloud(
                cy = height * (0.10f + random.nextFloat() * 0.26f),
                halfW = width * (0.10f + random.nextFloat() * 0.08f),
                halfH = width * (0.028f + random.nextFloat() * 0.018f),
                phase = random.nextFloat(),
                drift = width * (0.10f + random.nextFloat() * 0.14f),
            )
        }

    return WorldScenery(farPath, midPath, nearPath, islands, motes, stars, orb, clouds)
}

/**
 * One terrain silhouette filling from [baseFraction] of the canvas height
 * down to the bottom. Jagged ridges are sharp mountain lines; smooth ones
 * roll through quadratic midpoints.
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
 * [skyTop]/[skyBottom] are the world's own sky colors — terrain and fog
 * blend from them so every region reads as its own atmosphere.
 */
internal fun DrawScope.drawWorldScenery(
    scenery: WorldScenery,
    accent: Color,
    skyTop: Color,
    skyBottom: Color,
    breath: Float?,
    parallax: Float,
) {
    val farColor = lerp(skyBottom, accent, 0.30f).copy(alpha = 0.55f)
    val midColor = lerp(skyBottom, accent, 0.22f).copy(alpha = 0.70f)
    val nearColor = lerp(skyBottom, accent, 0.16f).copy(alpha = 0.88f)
    val islandColor = lerp(skyBottom, accent, 0.38f).copy(alpha = 0.72f)
    val cloudColor = lerp(skyTop, Color.White, 0.28f).copy(alpha = 0.16f)

    drawOrb(scenery.orb, accent, parallax)
    drawStarField(scenery.stars, breath, parallax)
    drawClouds(scenery.clouds, cloudColor, breath, parallax)
    drawRidge(scenery.farPath, farColor, parallax * 12f)
    drawIslands(scenery.islands, islandColor, accent, breath, parallax)
    drawRidge(scenery.midPath, midColor, parallax * 20f)
    drawMotes(scenery.motes, breath, parallax)
    drawRidge(scenery.nearPath, nearColor, parallax * 30f)
    drawDepthFog(skyBottom)
}

/** Soft cloud puffs drifting sideways — the sky breathes even when still. */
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
            // Three overlapping puffs read as one cloud.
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

private fun DrawScope.drawOrb(
    orb: WorldScenery.Orb,
    accent: Color,
    parallax: Float,
) {
    translate(0f, -parallax * 6f) {
        val center = Offset(orb.cx, orb.cy)
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
                    center = center,
                    radius = orb.r * 2.4f,
                ),
            radius = orb.r * 2.4f,
            center = center,
        )
        drawCircle(accent.copy(alpha = 0.30f), orb.r * 0.55f, center)
    }
}

private fun DrawScope.drawStarField(
    stars: List<WorldScenery.Star>,
    breath: Float?,
    parallax: Float,
) {
    translate(0f, -parallax * 8f) {
        stars.forEach { star ->
            val alpha =
                if (breath != null) {
                    0.12f + 0.14f * (0.5f + 0.5f * sin((breath + star.phase) * 2f * PI.toFloat()))
                } else {
                    0.16f
                }
            drawCircle(Snow.copy(alpha = alpha), star.r, Offset(star.cx, star.cy))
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

private fun DrawScope.drawIslands(
    islands: List<WorldScenery.Island>,
    bodyColor: Color,
    accent: Color,
    breath: Float?,
    parallax: Float,
) {
    translate(0f, -parallax * 22f) {
        islands.forEach { island ->
            val bob =
                if (breath != null) {
                    sin((breath + island.phase) * 2f * PI.toFloat()) * 4f
                } else {
                    0f
                }
            val c = Offset(island.cx, island.cy + bob)

            // Soft drop shadow sells the float.
            drawOval(
                Color.Black.copy(alpha = 0.16f),
                topLeft = Offset(c.x - island.halfW * 0.85f, c.y + island.halfH * 1.7f),
                size = Size(island.halfW * 1.7f, island.halfH * 0.55f),
            )
            // Rock body + keel.
            drawOval(
                bodyColor,
                topLeft = Offset(c.x - island.halfW, c.y - island.halfH),
                size = Size(island.halfW * 2f, island.halfH * 2f),
            )
            drawPath(
                Path().apply {
                    moveTo(c.x - island.halfW * 0.55f, c.y + island.halfH * 0.45f)
                    lineTo(c.x, c.y + island.halfH * 1.9f)
                    lineTo(c.x + island.halfW * 0.55f, c.y + island.halfH * 0.45f)
                    close()
                },
                bodyColor.copy(alpha = 0.85f),
            )
            // Mossy top light.
            drawOval(
                accent.copy(alpha = 0.16f),
                topLeft = Offset(c.x - island.halfW * 0.72f, c.y - island.halfH * 0.92f),
                size = Size(island.halfW * 1.44f, island.halfH * 0.72f),
            )
        }
    }
}

private fun DrawScope.drawMotes(
    motes: List<WorldScenery.Mote>,
    breath: Float?,
    parallax: Float,
) {
    translate(0f, -parallax * 26f) {
        motes.forEach { mote ->
            val drift =
                if (breath != null) {
                    sin((breath + mote.phase) * 2f * PI.toFloat()) * mote.drift
                } else {
                    0f
                }
            drawCircle(Snow.copy(alpha = 0.10f), mote.r, Offset(mote.cx, mote.cy + drift))
        }
    }
}

/**
 * A gradient veil over the lower part of the section so consecutive worlds
 * read as separate regions sinking into their own horizon.
 */
private fun DrawScope.drawDepthFog(skyBottom: Color) {
    val fogTop = size.height * 0.78f
    drawRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(Color.Transparent, skyBottom.copy(alpha = 0.9f)),
                startY = fogTop,
                endY = size.height,
            ),
        topLeft = Offset(0f, fogTop),
        size = Size(size.width, size.height - fogTop),
    )
}
