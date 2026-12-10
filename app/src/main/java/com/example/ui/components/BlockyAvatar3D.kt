package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.AvatarCatalog
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class VoxelBox(
    val cx: Float,
    val cy: Float,
    val cz: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val color: Color,
    val outlineAlpha: Float = 0.22f
)

private data class ProjectedQuad(
    val p0: Offset,
    val p1: Offset,
    val p2: Offset,
    val p3: Offset,
    val depth: Float,
    val color: Color,
    val outlineAlpha: Float
)

private fun shadeColor(color: Color, factor: Float): Color {
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}

private fun rotatePoint(p: Vec3, yawRad: Float, pitchRad: Float): Vec3 {
    val cosY = cos(yawRad)
    val sinY = sin(yawRad)
    val x1 = p.x * cosY + p.z * sinY
    val z1 = -p.x * sinY + p.z * cosY

    val cosP = cos(pitchRad)
    val sinP = sin(pitchRad)
    val y2 = p.y * cosP - z1 * sinP
    val z2 = p.y * sinP + z1 * cosP
    return Vec3(x1, y2, z2)
}

private fun projectPoint(
    p: Vec3,
    centerX: Float,
    centerY: Float,
    scale: Float
): Offset {
    val perspective = 7.2f / (7.2f - p.z * 0.45f)
    return Offset(
        x = centerX + p.x * scale * perspective,
        y = centerY - p.y * scale * perspective
    )
}

private fun appendBoxQuads(
    box: VoxelBox,
    yawRad: Float,
    pitchRad: Float,
    centerX: Float,
    centerY: Float,
    scale: Float,
    out: MutableList<ProjectedQuad>
) {
    val hx = box.sx / 2f
    val hy = box.sy / 2f
    val hz = box.sz / 2f

    // 8 local vertices
    val v = arrayOf(
        Vec3(box.cx - hx, box.cy - hy, box.cz - hz), // 0: L B Back
        Vec3(box.cx + hx, box.cy - hy, box.cz - hz), // 1: R B Back
        Vec3(box.cx + hx, box.cy + hy, box.cz - hz), // 2: R T Back
        Vec3(box.cx - hx, box.cy + hy, box.cz - hz), // 3: L T Back
        Vec3(box.cx - hx, box.cy - hy, box.cz + hz), // 4: L B Front
        Vec3(box.cx + hx, box.cy - hy, box.cz + hz), // 5: R B Front
        Vec3(box.cx + hx, box.cy + hy, box.cz + hz), // 6: R T Front
        Vec3(box.cx - hx, box.cy + hy, box.cz + hz)  // 7: L T Front
    )

    val rv = Array(8) { i -> rotatePoint(v[i], yawRad, pitchRad) }
    val pv = Array(8) { i -> projectPoint(rv[i], centerX, centerY, scale) }

    // Faces with counter-clockwise winding when viewed from outside
    // (indices, brightness factor)
    val faces = arrayOf(
        intArrayOf(4, 5, 6, 7) to 1.00f, // Front (+Z)
        intArrayOf(1, 0, 3, 2) to 0.78f, // Back (-Z)
        intArrayOf(5, 1, 2, 6) to 0.88f, // Right (+X)
        intArrayOf(0, 4, 7, 3) to 0.84f, // Left (-X)
        intArrayOf(7, 6, 2, 3) to 1.08f, // Top (+Y)
        intArrayOf(0, 1, 5, 4) to 0.68f  // Bottom (-Y)
    )

    for ((idx, light) in faces) {
        val a = rv[idx[0]]
        val b = rv[idx[1]]
        val c = rv[idx[2]]
        val d = rv[idx[3]]

        // Screen-space / rotated normal Z via cross product (b - a) x (c - a)
        val abx = b.x - a.x
        val aby = b.y - a.y
        val acx = c.x - a.x
        val acy = c.y - a.y
        val nz = abx * acy - aby * acx

        if (nz > 0.0001f) {
            val avgDepth = (a.z + b.z + c.z + d.z) * 0.25f
            out.add(
                ProjectedQuad(
                    p0 = pv[idx[0]],
                    p1 = pv[idx[1]],
                    p2 = pv[idx[2]],
                    p3 = pv[idx[3]],
                    depth = avgDepth,
                    color = shadeColor(box.color, light),
                    outlineAlpha = box.outlineAlpha
                )
            )
        }
    }
}

@Composable
fun BlockyAvatar3D(
    skinId: String,
    hairId: String,
    outfitId: String,
    accessoryId: String,
    accentId: String,
    expression: String,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    autoSpin: Boolean = false,
    initialYawDeg: Float = 26f
) {
    val skinColor = remember(skinId) {
        AvatarCatalog.findById(skinId)?.previewColor ?: Color(0xFFFFD8BE)
    }
    val accentColor = remember(accentId) {
        AvatarCatalog.findById(accentId)?.previewColor ?: Color(0xFF6B7BFF)
    }
    val outfitOption = remember(outfitId) { AvatarCatalog.findById(outfitId) }
    val outfitMain = outfitOption?.previewColor ?: Color(0xFF6B7BFF)
    val outfitSub = outfitOption?.secondaryColor ?: Color.White

    var userYawDeg by remember { mutableFloatStateOf(initialYawDeg) }
    var userPitchDeg by remember { mutableFloatStateOf(-12f) }

    val jumpOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "avatar_idle")
    val bobbing by infiniteTransition.animateFloat(
        initialValue = -0.05f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )
    val buddyOrbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    LaunchedEffect(skinId, hairId, outfitId, accessoryId, accentId, expression) {
        if (interactive) {
            jumpOffset.snapTo(0f)
            jumpOffset.animateTo(0.18f, tween(130))
            jumpOffset.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 360f))
        }
    }

    val effectiveYawDeg = if (autoSpin) userYawDeg + spinAngle else userYawDeg

    Box(
        modifier = modifier
            .then(
                if (interactive) {
                    Modifier
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                userYawDeg = (userYawDeg + dragAmount.x * 0.55f) % 360f
                                userPitchDeg = (userPitchDeg + dragAmount.y * 0.25f).coerceIn(-28f, 18f)
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures {
                                scope.launch {
                                    jumpOffset.animateTo(0.28f, tween(140))
                                    jumpOffset.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 340f))
                                }
                            }
                        }
                } else {
                    Modifier
                }
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val scale = minDim * 0.22f
            val centerX = size.width / 2f
            val centerY = size.height * 0.54f

            // Soft pastel pedestal halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.24f),
                        accentColor.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY + minDim * 0.16f),
                    radius = minDim * 0.42f
                ),
                radius = minDim * 0.42f,
                center = Offset(centerX, centerY + minDim * 0.16f)
            )

            // Shadow under feet
            drawOval(
                color = Color(0xFF211F3B).copy(alpha = 0.14f),
                topLeft = Offset(centerX - scale * 1.15f, centerY + scale * 1.48f),
                size = androidx.compose.ui.geometry.Size(scale * 2.3f, scale * 0.52f)
            )

            val yShift = bobbing + jumpOffset.value
            val yawRad = Math.toRadians(effectiveYawDeg.toDouble()).toFloat()
            val pitchRad = Math.toRadians(userPitchDeg.toDouble()).toFloat()

            val boxes = buildAvatarVoxels(
                skinColor = skinColor,
                hairId = hairId,
                outfitId = outfitId,
                outfitMain = outfitMain,
                outfitSub = outfitSub,
                accessoryId = accessoryId,
                accentColor = accentColor,
                expression = expression,
                yShift = yShift,
                buddyOrbit = buddyOrbit
            )

            val quads = ArrayList<ProjectedQuad>(boxes.size * 3)
            for (box in boxes) {
                appendBoxQuads(
                    box = box,
                    yawRad = yawRad,
                    pitchRad = pitchRad,
                    centerX = centerX,
                    centerY = centerY,
                    scale = scale,
                    out = quads
                )
            }

            // Painter's algorithm: farthest depth drawn first
            quads.sortBy { it.depth }

            for (q in quads) {
                drawProjectedQuad(q)
            }
        }
    }
}

private fun DrawScope.drawProjectedQuad(q: ProjectedQuad) {
    val path = Path().apply {
        moveTo(q.p0.x, q.p0.y)
        lineTo(q.p1.x, q.p1.y)
        lineTo(q.p2.x, q.p2.y)
        lineTo(q.p3.x, q.p3.y)
        close()
    }
    drawPath(path = path, color = q.color)
    if (q.outlineAlpha > 0f) {
        drawPath(
            path = path,
            color = Color(0xFF252142).copy(alpha = q.outlineAlpha),
            style = Stroke(width = 1.6f, join = StrokeJoin.Round)
        )
    }
}

private fun buildAvatarVoxels(
    skinColor: Color,
    hairId: String,
    outfitId: String,
    outfitMain: Color,
    outfitSub: Color,
    accessoryId: String,
    accentColor: Color,
    expression: String,
    yShift: Float,
    buddyOrbit: Float
): List<VoxelBox> {
    val list = mutableListOf<VoxelBox>()

    // 1. Legs & Shoes
    val shoeColor = if (outfitId == "space_suit") accentColor else Color(0xFF47446B)
    val pantsColor = when (outfitId) {
        "space_suit" -> Color(0xFFE7ECFF)
        "cyber_tunic" -> Color(0xFF2E2A52)
        else -> Color(0xFF5D6A9A)
    }
    // Left leg & shoe
    list += VoxelBox(-0.27f, -0.95f + yShift, 0f, 0.36f, 0.56f, 0.42f, pantsColor)
    list += VoxelBox(-0.27f, -1.30f + yShift, 0.06f, 0.38f, 0.22f, 0.52f, shoeColor)
    // Right leg & shoe
    list += VoxelBox(0.27f, -0.95f + yShift, 0f, 0.36f, 0.56f, 0.42f, pantsColor)
    list += VoxelBox(0.27f, -1.30f + yShift, 0.06f, 0.38f, 0.22f, 0.52f, shoeColor)

    // 2. Torso & Outfit details
    list += VoxelBox(0f, -0.18f + yShift, 0f, 0.96f, 0.98f, 0.56f, outfitMain)
    when (outfitId) {
        "varsity_hoodie" -> {
            // Front pocket + stripe
            list += VoxelBox(0f, -0.44f + yShift, 0.29f, 0.58f, 0.28f, 0.08f, outfitSub)
            list += VoxelBox(0f, 0.14f + yShift, 0.29f, 0.24f, 0.26f, 0.06f, accentColor)
        }
        "cozy_cardigan" -> {
            list += VoxelBox(0f, -0.16f + yShift, 0.29f, 0.30f, 0.88f, 0.06f, outfitSub)
        }
        "explorer_vest" -> {
            list += VoxelBox(-0.28f, -0.22f + yShift, 0.29f, 0.28f, 0.34f, 0.08f, outfitSub)
            list += VoxelBox(0.28f, -0.22f + yShift, 0.29f, 0.28f, 0.34f, 0.08f, outfitSub)
        }
        "space_suit" -> {
            list += VoxelBox(0f, -0.05f + yShift, 0.30f, 0.44f, 0.34f, 0.08f, accentColor)
        }
        "cyber_tunic" -> {
            list += VoxelBox(0f, -0.16f + yShift, 0.29f, 0.82f, 0.16f, 0.07f, outfitSub)
        }
    }

    // 3. Arms & Hands (subtle swing)
    val sleeveColor = if (outfitId == "explorer_vest") Color(0xFFFFF2DB) else outfitMain
    list += VoxelBox(-0.67f, -0.08f + yShift, 0f, 0.30f, 0.64f, 0.34f, sleeveColor)
    list += VoxelBox(-0.67f, -0.48f + yShift, 0f, 0.26f, 0.20f, 0.30f, skinColor)
    list += VoxelBox(0.67f, -0.02f + yShift, 0.08f, 0.30f, 0.64f, 0.34f, sleeveColor)
    list += VoxelBox(0.67f, -0.42f + yShift, 0.08f, 0.26f, 0.20f, 0.30f, skinColor)

    // 4. Head (chunky rounded-look voxel cube)
    val headCy = 0.88f + yShift
    list += VoxelBox(0f, headCy, 0f, 1.12f, 1.04f, 1.04f, skinColor)
    // Ears
    list += VoxelBox(-0.60f, headCy - 0.04f, 0f, 0.12f, 0.28f, 0.24f, shadeColor(skinColor, 0.94f))
    list += VoxelBox(0.60f, headCy - 0.04f, 0f, 0.12f, 0.28f, 0.24f, shadeColor(skinColor, 0.94f))

    // 5. Facial Features on Front Face (z = +0.54)
    val eyeColor = Color(0xFF211E3A)
    val cheekColor = Color(0xFFFF9DB4)
    val faceZ = 0.54f

    // Cheeks
    list += VoxelBox(-0.34f, headCy - 0.18f, faceZ, 0.16f, 0.10f, 0.04f, cheekColor, outlineAlpha = 0f)
    list += VoxelBox(0.34f, headCy - 0.18f, faceZ, 0.16f, 0.10f, 0.04f, cheekColor, outlineAlpha = 0f)

    if (accessoryId == "pixel_glasses") {
        // Cool visor sunglasses
        list += VoxelBox(-0.24f, headCy + 0.04f, faceZ + 0.04f, 0.34f, 0.22f, 0.08f, Color(0xFF252344))
        list += VoxelBox(0.24f, headCy + 0.04f, faceZ + 0.04f, 0.34f, 0.22f, 0.08f, Color(0xFF252344))
        list += VoxelBox(0f, headCy + 0.06f, faceZ + 0.04f, 0.20f, 0.07f, 0.07f, Color(0xFF252344))
        list += VoxelBox(-0.28f, headCy + 0.08f, faceZ + 0.08f, 0.12f, 0.05f, 0.03f, Color(0xFF7BE8C6), outlineAlpha = 0f)
        list += VoxelBox(0.20f, headCy + 0.08f, faceZ + 0.08f, 0.12f, 0.05f, 0.03f, Color(0xFF7BE8C6), outlineAlpha = 0f)
    } else {
        when (expression) {
            "excited" -> {
                // Happy wide eyes with bright glints
                list += VoxelBox(-0.25f, headCy + 0.04f, faceZ, 0.18f, 0.22f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(0.25f, headCy + 0.04f, faceZ, 0.18f, 0.22f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(-0.22f, headCy + 0.09f, faceZ + 0.02f, 0.07f, 0.07f, 0.02f, Color.White, outlineAlpha = 0f)
                list += VoxelBox(0.28f, headCy + 0.09f, faceZ + 0.02f, 0.07f, 0.07f, 0.02f, Color.White, outlineAlpha = 0f)
            }
            "focused" -> {
                // Determined brows + crisp eyes
                list += VoxelBox(-0.25f, headCy + 0.02f, faceZ, 0.16f, 0.16f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(0.25f, headCy + 0.02f, faceZ, 0.16f, 0.16f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(-0.25f, headCy + 0.16f, faceZ + 0.01f, 0.22f, 0.05f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(0.25f, headCy + 0.16f, faceZ + 0.01f, 0.22f, 0.05f, 0.04f, eyeColor, outlineAlpha = 0f)
            }
            "cool" -> {
                // Relaxed smirk eyes
                list += VoxelBox(-0.25f, headCy + 0.04f, faceZ, 0.20f, 0.10f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(0.25f, headCy + 0.04f, faceZ, 0.20f, 0.10f, 0.04f, eyeColor, outlineAlpha = 0f)
            }
            else -> {
                // Default cute blocky eyes with pixel catchlights
                list += VoxelBox(-0.25f, headCy + 0.02f, faceZ, 0.16f, 0.19f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(0.25f, headCy + 0.02f, faceZ, 0.16f, 0.19f, 0.04f, eyeColor, outlineAlpha = 0f)
                list += VoxelBox(-0.22f, headCy + 0.07f, faceZ + 0.02f, 0.06f, 0.06f, 0.02f, Color.White, outlineAlpha = 0f)
                list += VoxelBox(0.28f, headCy + 0.07f, faceZ + 0.02f, 0.06f, 0.06f, 0.02f, Color.White, outlineAlpha = 0f)
            }
        }
    }

    // Mouth
    when (expression) {
        "excited" -> {
            list += VoxelBox(0f, headCy - 0.22f, faceZ, 0.24f, 0.13f, 0.04f, Color(0xFFFF6B8E), outlineAlpha = 0f)
        }
        "focused" -> {
            list += VoxelBox(0f, headCy - 0.22f, faceZ, 0.18f, 0.05f, 0.04f, eyeColor, outlineAlpha = 0f)
        }
        else -> {
            list += VoxelBox(0f, headCy - 0.22f, faceZ, 0.22f, 0.06f, 0.04f, eyeColor, outlineAlpha = 0f)
            list += VoxelBox(-0.11f, headCy - 0.19f, faceZ, 0.06f, 0.06f, 0.04f, eyeColor, outlineAlpha = 0f)
            list += VoxelBox(0.11f, headCy - 0.19f, faceZ, 0.06f, 0.06f, 0.04f, eyeColor, outlineAlpha = 0f)
        }
    }

    // 6. Hair & Headgear
    when (hairId) {
        "classic_cap" -> {
            list += VoxelBox(0f, headCy + 0.48f, -0.02f, 1.18f, 0.34f, 1.12f, accentColor)
            list += VoxelBox(0f, headCy + 0.36f, 0.62f, 0.96f, 0.10f, 0.44f, shadeColor(accentColor, 0.9f))
            list += VoxelBox(0f, headCy + 0.68f, -0.02f, 0.18f, 0.08f, 0.18f, Color.White)
        }
        "block_hair" -> {
            val hairColor = Color(0xFF6A4C42)
            list += VoxelBox(0f, headCy + 0.48f, -0.04f, 1.18f, 0.30f, 1.12f, hairColor)
            list += VoxelBox(-0.30f, headCy + 0.32f, 0.50f, 0.34f, 0.18f, 0.16f, hairColor)
            list += VoxelBox(0.24f, headCy + 0.35f, 0.50f, 0.42f, 0.14f, 0.16f, hairColor)
        }
        "grad_cap" -> {
            val capGreen = Color(0xFF28C397)
            val gold = Color(0xFFFFCA45)
            list += VoxelBox(0f, headCy + 0.54f, 0f, 0.88f, 0.24f, 0.88f, capGreen)
            list += VoxelBox(0f, headCy + 0.72f, 0f, 1.38f, 0.12f, 1.38f, shadeColor(capGreen, 1.06f))
            list += VoxelBox(0.54f, headCy + 0.56f, 0.52f, 0.12f, 0.34f, 0.12f, gold)
        }
        "bunny_ears" -> {
            val pink = Color(0xFFFFB5C8)
            val inner = Color(0xFFFFF5F8)
            list += VoxelBox(0f, headCy + 0.48f, 0f, 1.16f, 0.26f, 1.10f, pink)
            list += VoxelBox(-0.32f, headCy + 0.96f, 0f, 0.28f, 0.74f, 0.24f, pink)
            list += VoxelBox(0.32f, headCy + 0.96f, 0f, 0.28f, 0.74f, 0.24f, pink)
            list += VoxelBox(-0.32f, headCy + 0.94f, 0.10f, 0.14f, 0.50f, 0.06f, inner)
            list += VoxelBox(0.32f, headCy + 0.94f, 0.10f, 0.14f, 0.50f, 0.06f, inner)
        }
        "wizard_hat" -> {
            val wizPurple = Color(0xFF8C67FF)
            val gold = Color(0xFFFFCA45)
            list += VoxelBox(0f, headCy + 0.50f, 0f, 1.46f, 0.14f, 1.46f, wizPurple)
            list += VoxelBox(0f, headCy + 0.66f, 0f, 0.92f, 0.22f, 0.92f, gold)
            list += VoxelBox(0f, headCy + 0.92f, 0f, 0.68f, 0.34f, 0.68f, wizPurple)
            list += VoxelBox(0.06f, headCy + 1.22f, -0.04f, 0.38f, 0.30f, 0.38f, wizPurple)
        }
        "crown" -> {
            val gold = Color(0xFFFFCA45)
            val gem = Color(0xFFFF6B8E)
            list += VoxelBox(0f, headCy + 0.58f, 0f, 0.92f, 0.20f, 0.92f, gold)
            list += VoxelBox(-0.34f, headCy + 0.76f, 0.34f, 0.18f, 0.18f, 0.18f, gold)
            list += VoxelBox(0.34f, headCy + 0.76f, 0.34f, 0.18f, 0.18f, 0.18f, gold)
            list += VoxelBox(0f, headCy + 0.78f, 0.34f, 0.20f, 0.24f, 0.18f, gold)
            list += VoxelBox(0f, headCy + 0.60f, 0.48f, 0.16f, 0.16f, 0.06f, gem)
        }
    }

    // 7. Back / Companion Accessories
    when (accessoryId) {
        "book_satchel" -> {
            list += VoxelBox(-0.56f, -0.34f + yShift, -0.10f, 0.24f, 0.44f, 0.46f, Color(0xFFA86F4D))
            list += VoxelBox(-0.56f, -0.26f + yShift, -0.10f, 0.26f, 0.10f, 0.18f, Color(0xFFFFCA45))
        }
        "star_pack" -> {
            list += VoxelBox(0f, -0.14f + yShift, -0.44f, 0.72f, 0.78f, 0.34f, Color(0xFFFF7597))
            list += VoxelBox(-0.22f, -0.38f + yShift, -0.58f, 0.20f, 0.34f, 0.20f, Color(0xFFFFCA45))
            list += VoxelBox(0.22f, -0.38f + yShift, -0.58f, 0.20f, 0.34f, 0.20f, Color(0xFFFFCA45))
            list += VoxelBox(0f, 0.02f + yShift, -0.62f, 0.26f, 0.26f, 0.08f, Color(0xFFFFCA45))
        }
        "cube_buddy" -> {
            val bx = cos(buddyOrbit) * 1.25f
            val bz = sin(buddyOrbit) * 0.95f
            val by = 0.65f + sin(buddyOrbit * 2f) * 0.14f + yShift
            list += VoxelBox(bx, by, bz, 0.42f, 0.42f, 0.42f, Color(0xFF8C67FF))
            list += VoxelBox(bx, by + 0.26f, bz, 0.10f, 0.12f, 0.10f, Color(0xFF3DF5C8))
        }
    }

    return list
}
