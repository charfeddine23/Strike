package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DayCyan
import com.example.ui.theme.DayPurple
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalAppDarkTheme
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet

/**
 * AGSL RuntimeShader for live optical backdrop refraction (Android 13+ / API 33+).
 * Uniforms driven in real time by [LiquidGlassConfig]:
 * - uCornerRadius, uEdgeFalloff: smooth rounded-rectangle SDF & inward edge proximity mask
 * - uRefraction, uRefractionCurve, uLensZoom: center lens magnification + radial/normal edge warp
 * - uDispersion: RGB channel separation along edge normal for realistic chromatic dispersion
 * - uTintScrim, uAccentGlow, uSpecularRim: translucent tinting, perimeter glow, specular rim
 */
const val LIQUID_GLASS_REFRACTION_AGSL = """
uniform shader uBackground;
uniform float2 uSize;
uniform float uCornerRadius;
uniform float uRefraction;
uniform float uSpecularRim;
uniform float uTintScrim;
uniform float uAccentGlow;
uniform float uEdgeFalloff;
uniform float uLensZoom;
uniform float uRefractionCurve;
uniform float uDispersion;
uniform float4 uTintColor;
uniform float4 uAccentColor;

float sdRoundedBox(float2 p, float2 halfExtents, float r) {
    float2 q = abs(p) - halfExtents + float2(r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 main(float2 fragCoord) {
    float2 safeSize = max(uSize, float2(2.0));
    float2 center = safeSize * 0.5;
    float minDim = min(safeSize.x, safeSize.y);
    float r = clamp(uCornerRadius, 1.0, minDim * 0.5 - 1.0);
    float2 halfExtents = center - float2(0.5);
    float2 p = fragCoord - center;

    float sd = sdRoundedBox(p, halfExtents, r);
    float insideMask = 1.0 - smoothstep(-0.85, 0.85, sd);
    if (insideMask <= 0.001) {
        return half4(0.0);
    }

    // 1. Smooth rounded-rectangle SDF / edge proximity mask using uCornerRadius & uEdgeFalloff
    float falloffDist = max(minDim * 0.5 * clamp(uEdgeFalloff, 0.10, 0.60), 2.0);
    float inwardDist = max(-sd, 0.0);
    float edgeFactor = smoothstep(0.0, 1.0, clamp(1.0 - (inwardDist / falloffDist), 0.0, 1.0));

    // Smooth outward SDF normal
    float2 grad = float2(
        sdRoundedBox(p + float2(1.0, 0.0), halfExtents, r) - sdRoundedBox(p - float2(1.0, 0.0), halfExtents, r),
        sdRoundedBox(p + float2(0.0, 1.0), halfExtents, r) - sdRoundedBox(p - float2(0.0, 1.0), halfExtents, r)
    );
    float2 edgeNormal = normalize(grad + float2(0.0001));
    float2 radialDir = normalize(p + float2(0.0001));
    float2 warpDir = normalize(mix(edgeNormal, radialDir, 0.30));

    // 2. Exponential refraction curve & center lens magnification
    float curve = clamp(uRefractionCurve, 1.0, 4.0);
    float curvedEdge = (edgeFactor > 0.0001) ? pow(edgeFactor, curve) : 0.0;
    float zoom = clamp(uLensZoom, 0.90, 1.15);
    float2 zoomedCoord = center + p / zoom;
    float warpPx = clamp(uRefraction, 0.0, 1.0) * minDim * 0.22 * curvedEdge;
    float2 refractedCoord = zoomedCoord - warpDir * warpPx;

    // 3. Separate R, G, B sampling along edge normal for chromatic dispersion
    float dispPx = clamp(uDispersion, 0.0, 0.30) * minDim * 0.15 * (0.25 * edgeFactor + 0.75 * curvedEdge);
    float2 maxCoord = safeSize - float2(1.0);
    float2 coordR = clamp(refractedCoord + edgeNormal * dispPx, float2(0.0), maxCoord);
    float2 coordG = clamp(refractedCoord, float2(0.0), maxCoord);
    float2 coordB = clamp(refractedCoord - edgeNormal * dispPx, float2(0.0), maxCoord);

    half rCh = uBackground.eval(coordR).r;
    half gCh = uBackground.eval(coordG).g;
    half bCh = uBackground.eval(coordB).b;
    half3 refractedRgb = half3(rCh, gCh, bCh);

    // 4. Translucent glass tint scrim, perimeter accent glow & directional specular rim
    half3 tintedRgb = mix(refractedRgb, half3(uTintColor.rgb), half(clamp(uTintScrim, 0.0, 0.85)));

    float glowBand = 0.22 + 0.78 * edgeFactor;
    half3 glowRgb = half3(uAccentColor.rgb) * half(clamp(uAccentGlow, 0.0, 1.0) * 0.32 * glowBand);

    float rimMask = smoothstep(3.2, 0.0, abs(sd));
    float lightDir = clamp(dot(edgeNormal, normalize(float2(-0.55, -1.0))) * 0.5 + 0.5, 0.25, 1.0);
    float topArcBoost = smoothstep(0.65, 0.0, abs(sd - (-1.2))) * clamp((-edgeNormal.y) * 0.7 + 0.3, 0.0, 1.0);
    half3 specularRgb = half3(1.0) * half(clamp(uSpecularRim, 0.0, 1.0) * (rimMask * 0.65 * lightDir + topArcBoost * 0.35));

    half3 finalRgb = clamp(tintedRgb + glowRgb + specularRgb, half3(0.0), half3(1.0));
    return half4(finalRgb * half(insideMask), half(insideMask));
}
"""

/**
 * Standalone AGSL optical glass surface shader (ShaderBrush) used by buttons & containers
 * app-wide when Custom Liquid Glass Mode is active, keeping foreground text 100% crisp.
 */
const val LIQUID_GLASS_SURFACE_AGSL = """
uniform float2 uSize;
uniform float uCornerRadius;
uniform float uRefraction;
uniform float uSpecularRim;
uniform float uTintScrim;
uniform float uAccentGlow;
uniform float uEdgeFalloff;
uniform float uLensZoom;
uniform float uRefractionCurve;
uniform float uDispersion;
uniform float uBlurIntensity;
uniform float4 uTintColor;
uniform float4 uAccentColor;
uniform float4 uSecondaryColor;

float sdRoundedBox(float2 p, float2 halfExtents, float r) {
    float2 q = abs(p) - halfExtents + float2(r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 main(float2 fragCoord) {
    float2 safeSize = max(uSize, float2(2.0));
    float2 center = safeSize * 0.5;
    float minDim = min(safeSize.x, safeSize.y);
    float r = clamp(uCornerRadius, 1.0, minDim * 0.5 - 1.0);
    float2 halfExtents = center - float2(0.5);
    float2 p = fragCoord - center;

    float sd = sdRoundedBox(p, halfExtents, r);
    float insideMask = 1.0 - smoothstep(-0.75, 0.75, sd);
    if (insideMask <= 0.001) {
        return half4(0.0);
    }

    float falloffDist = max(minDim * 0.5 * clamp(uEdgeFalloff, 0.10, 0.60), 2.0);
    float inwardDist = max(-sd, 0.0);
    float edgeFactor = smoothstep(0.0, 1.0, clamp(1.0 - (inwardDist / falloffDist), 0.0, 1.0));
    float curve = clamp(uRefractionCurve, 1.0, 4.0);
    float curvedEdge = (edgeFactor > 0.0001) ? pow(edgeFactor, curve) : 0.0;

    float2 grad = float2(
        sdRoundedBox(p + float2(1.0, 0.0), halfExtents, r) - sdRoundedBox(p - float2(1.0, 0.0), halfExtents, r),
        sdRoundedBox(p + float2(0.0, 1.0), halfExtents, r) - sdRoundedBox(p - float2(0.0, 1.0), halfExtents, r)
    );
    float2 edgeNormal = normalize(grad + float2(0.0001));

    // Optical depth & lens dome shading driven by uLensZoom, uRefraction, and uBlurIntensity
    float blurNorm = clamp(uBlurIntensity, 0.0, 1.0);
    float radialNorm = clamp(length(p) / max(length(center), 1.0), 0.0, 1.0);
    float lensHighlight = clamp((uLensZoom - 0.90) * 1.4, 0.0, 0.45) * (1.0 - radialNorm * (0.75 - blurNorm * 0.25));
    float topSheen = clamp((-p.y / max(safeSize.y, 1.0)) + 0.5, 0.0, 1.0);

    half3 frostTint = mix(half3(uTintColor.rgb), half3(0.92, 0.96, 1.0), half(blurNorm * 0.14));
    half3 baseRgb = mix(frostTint, half3(uAccentColor.rgb), half(0.16 * topSheen + 0.20 * curvedEdge * uRefraction + blurNorm * 0.06));
    baseRgb = mix(baseRgb, half3(uSecondaryColor.rgb), half(0.18 * (1.0 - topSheen) * uAccentGlow));

    // Chromatic edge prism dispersion along perimeter
    float dispStrength = clamp(uDispersion, 0.0, 0.30) * 3.0 * curvedEdge;
    float prismPhase = dot(edgeNormal, float2(0.7, -0.7));
    half3 prismRgb = half3(
        max(0.0, prismPhase),
        0.35 * (1.0 - abs(prismPhase)),
        max(0.0, -prismPhase)
    ) * half(dispStrength * 0.55);

    // Anisotropic specular rim (softens slightly as blur intensity rises)
    float rimWidth = 2.6 + blurNorm * 1.6;
    float rimMask = smoothstep(rimWidth, 0.0, abs(sd));
    float lightDot = clamp(dot(edgeNormal, normalize(float2(-0.55, -1.0))) * 0.5 + 0.5, 0.25, 1.0);
    half3 specRgb = half3(1.0) * half(clamp(uSpecularRim, 0.0, 1.0) * (rimMask * 0.70 * lightDot + lensHighlight * 0.24));

    float baseAlpha = clamp(uTintScrim * 0.85 + 0.12 + blurNorm * 0.10 + curvedEdge * uRefraction * 0.22 + rimMask * uSpecularRim * 0.35 + uAccentGlow * 0.10, 0.12, 0.86);
    half3 finalRgb = clamp(baseRgb + prismRgb + specRgb, half3(0.0), half3(1.0));
    return half4(finalRgb * half(baseAlpha * insideMask), half(baseAlpha * insideMask));
}
"""

internal fun isRobolectricTestRuntime(): Boolean {
    return Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
        Build.HARDWARE.contains("robolectric", ignoreCase = true)
}

internal fun isAgslDeviceSupported(): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isRobolectricTestRuntime()
}

/**
 * Holds a live captured backdrop [GraphicsLayer] and its root [LayoutCoordinates]
 * so floating chrome (TopBar, BottomBar, SettingsDrawer) can refract real scrolling content
 * using the AGSL [RuntimeShader] when Custom Liquid Glass Mode is active.
 */
data class AppBackdropCapture(
    val layer: GraphicsLayer,
    val getRootCoordinates: () -> LayoutCoordinates?
)

val LocalAppBackdropCapture = compositionLocalOf<AppBackdropCapture?> { null }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun configureLiquidGlassBackdropShader(
    shader: RuntimeShader,
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    config: LiquidGlassConfig,
    isDarkTheme: Boolean,
    accentColor: Color
) {
    val safe = config.clamped()
    val tint = if (isDarkTheme) Color(0xFF0A162B) else Color(0xFFF6FAFF)
    shader.setFloatUniform("uSize", widthPx.coerceAtLeast(2f), heightPx.coerceAtLeast(2f))
    shader.setFloatUniform("uCornerRadius", cornerRadiusPx.coerceAtLeast(1f))
    shader.setFloatUniform("uRefraction", safe.refraction)
    shader.setFloatUniform("uSpecularRim", safe.specularRim)
    shader.setFloatUniform("uTintScrim", safe.tintScrim)
    shader.setFloatUniform("uAccentGlow", safe.accentGlow)
    shader.setFloatUniform("uEdgeFalloff", safe.edgeFalloff)
    shader.setFloatUniform("uLensZoom", safe.lensZoom)
    shader.setFloatUniform("uRefractionCurve", safe.refractionCurve)
    shader.setFloatUniform("uDispersion", safe.dispersion)
    shader.setFloatUniform("uTintColor", tint.red, tint.green, tint.blue, 1f)
    shader.setFloatUniform("uAccentColor", accentColor.red, accentColor.green, accentColor.blue, 1f)
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun createLiquidGlassBackdropRenderEffect(
    shader: RuntimeShader,
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    blurRadiusPx: Float,
    config: LiquidGlassConfig,
    isDarkTheme: Boolean,
    accentColor: Color
): ComposeRenderEffect {
    configureLiquidGlassBackdropShader(
        shader = shader,
        widthPx = widthPx,
        heightPx = heightPx,
        cornerRadiusPx = cornerRadiusPx,
        config = config,
        isDarkTheme = isDarkTheme,
        accentColor = accentColor
    )
    val agslEffect = AndroidRenderEffect.createRuntimeShaderEffect(shader, "uBackground")
    val safeBlur = blurRadiusPx.coerceIn(0f, 96f)
    val finalEffect = if (safeBlur >= 0.8f) {
        val blurEffect = AndroidRenderEffect.createBlurEffect(
            safeBlur,
            safeBlur,
            Shader.TileMode.CLAMP
        )
        AndroidRenderEffect.createChainEffect(agslEffect, blurEffect)
    } else {
        agslEffect
    }
    return finalEffect.asComposeRenderEffect()
}

/**
 * Draws a live refracted + blurred slice of [backdropLayer] (sampled from [backdropCoords] or [offsetInBackdropPx])
 * behind the composable using our AGSL RuntimeShader RenderEffect at 60–90 FPS on API 33+,
 * with a crisp optical fallback on older APIs & Robolectric.
 */
fun Modifier.liquidGlassBackdropRefraction(
    backdropLayer: GraphicsLayer?,
    backdropCoordsProvider: (() -> LayoutCoordinates?)? = null,
    explicitOffsetInBackdropPx: Offset? = null,
    cornerRadiusDp: Dp? = null,
    config: LiquidGlassConfig? = null,
    accentColor: Color? = null,
    isDarkTheme: Boolean? = null
): Modifier = composed {
    val activeConfig = (config ?: LocalLiquidGlassConfig.current).clamped()
    val dark = isDarkTheme ?: LocalAppDarkTheme.current
    val resolvedAccent = accentColor ?: if (dark) NeonCyan else DayCyan
    val resolvedCornerDp = cornerRadiusDp ?: activeConfig.cornerRadiusDp.dp
    val density = LocalDensity.current
    val cornerPx = with(density) { resolvedCornerDp.toPx() }
    val blurPx = with(density) { activeConfig.blurIntensityDp.dp.toPx() }

    if (backdropLayer == null || !isAgslDeviceSupported() || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return@composed this.liquidGlassSurface(
            shape = RoundedCornerShape(resolvedCornerDp),
            accentColor = resolvedAccent,
            isDarkTheme = dark,
            configOverride = activeConfig,
            forceGlass = true
        )
    }

    val lensLayer = rememberGraphicsLayer()
    val runtimeShader = remember { RuntimeShader(LIQUID_GLASS_REFRACTION_AGSL) }
    val holder = remember {
        object {
            var selfCoords: LayoutCoordinates? = null
            var lastKey: Int = 0
            var cachedEffect: ComposeRenderEffect? = null
        }
    }

    this
        .onGloballyPositioned { holder.selfCoords = it }
        .clip(RoundedCornerShape(resolvedCornerDp))
        .drawBehind {
            val w = size.width
            val h = size.height
            if (w < 2f || h < 2f) return@drawBehind

            val localOrigin = explicitOffsetInBackdropPx ?: run {
                val root = backdropCoordsProvider?.invoke()
                val self = holder.selfCoords
                if (root != null && self != null && root.isAttached && self.isAttached) {
                    root.localPositionOf(self, Offset.Zero)
                } else {
                    Offset.Zero
                }
            }

            val effectKey = (((w.toInt() * 31 + h.toInt()) * 31 + activeConfig.hashCode()) * 31 + dark.hashCode()) * 31 +
                resolvedAccent.hashCode() + (cornerPx.toInt() * 17)
            val renderEffect = if (holder.lastKey == effectKey && holder.cachedEffect != null) {
                holder.cachedEffect!!
            } else {
                createLiquidGlassBackdropRenderEffect(
                    shader = runtimeShader,
                    widthPx = w,
                    heightPx = h,
                    cornerRadiusPx = cornerPx,
                    blurRadiusPx = blurPx,
                    config = activeConfig,
                    isDarkTheme = dark,
                    accentColor = resolvedAccent
                ).also {
                    holder.lastKey = effectKey
                    holder.cachedEffect = it
                }
            }

            lensLayer.renderEffect = renderEffect
            lensLayer.record(size = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1))) {
                translate(left = -localOrigin.x, top = -localOrigin.y) {
                    drawLayer(backdropLayer)
                }
            }
            clipRect {
                drawLayer(lensLayer)
            }
        }
}

/**
 * Genuine Liquid Glass surface modifier used for all cards, panels, and buttons when
 * [LiquidGlassConfig.customGlassEnabled] is true (or [forceGlass] is true).
 * On API 33+, uses an AGSL [RuntimeShader] via [ShaderBrush] to compute SDF edge falloff,
 * chromatic prism rim dispersion, specular sheen, and lens dome depth in GPU at 60–90 FPS.
 */
fun Modifier.liquidGlassSurface(
    shape: Shape? = null,
    accentColor: Color? = null,
    secondaryColor: Color? = null,
    isDarkTheme: Boolean? = null,
    isButton: Boolean = false,
    configOverride: LiquidGlassConfig? = null,
    cornerRadiusOverrideDp: Dp? = null,
    forceGlass: Boolean = false
): Modifier = composed {
    val activeConfig = (configOverride ?: LocalLiquidGlassConfig.current).clamped()
    if (!forceGlass && !activeConfig.customGlassEnabled) {
        return@composed this
    }

    val dark = isDarkTheme ?: LocalAppDarkTheme.current
    val resolvedAccent = accentColor ?: if (dark) NeonCyan else DayCyan
    val resolvedSecondary = secondaryColor ?: if (dark) NeonViolet else DayPurple
    val effectiveCornerDp = cornerRadiusOverrideDp ?: if (isButton) {
        (activeConfig.cornerRadiusDp * 0.72f).coerceIn(10f, 24f).dp
    } else {
        activeConfig.cornerRadiusDp.dp
    }
    val resolvedShape = shape ?: RoundedCornerShape(effectiveCornerDp)
    val density = LocalDensity.current
    val cornerPx = with(density) { effectiveCornerDp.toPx() }
    val tintColor = if (dark) Color(0xFF0B162C) else Color(0xFFF6FAFF)

    val useAgslBrush = isAgslDeviceSupported() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val surfaceShader = if (useAgslBrush) {
        remember { RuntimeShader(LIQUID_GLASS_SURFACE_AGSL) }
    } else {
        null
    }

    val borderAlpha = (0.28f + activeConfig.specularRim * 0.55f).coerceIn(0.22f, 0.90f)
    val glassBorderBrush = remember(dark, resolvedAccent, resolvedSecondary, activeConfig.dispersion, activeConfig.specularRim) {
        if (activeConfig.dispersion > 0.02f) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.45f + activeConfig.specularRim * 0.45f).coerceIn(0.3f, 0.95f)),
                    resolvedAccent.copy(alpha = borderAlpha),
                    Color(0xFFEC4899).copy(alpha = (activeConfig.dispersion * 2.2f).coerceIn(0.15f, 0.65f)),
                    resolvedSecondary.copy(alpha = borderAlpha * 0.85f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.45f + activeConfig.specularRim * 0.45f).coerceIn(0.3f, 0.95f)),
                    resolvedAccent.copy(alpha = borderAlpha),
                    resolvedSecondary.copy(alpha = borderAlpha * 0.75f)
                )
            )
        }
    }

    this
        .clip(resolvedShape)
        .drawWithCache {
            val w = size.width.coerceAtLeast(2f)
            val h = size.height.coerceAtLeast(2f)
            val agslBrush = if (surfaceShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                surfaceShader.setFloatUniform("uSize", w, h)
                surfaceShader.setFloatUniform("uCornerRadius", cornerPx.coerceAtLeast(1f))
                surfaceShader.setFloatUniform("uRefraction", activeConfig.refraction)
                surfaceShader.setFloatUniform("uSpecularRim", activeConfig.specularRim)
                surfaceShader.setFloatUniform("uTintScrim", activeConfig.tintScrim)
                surfaceShader.setFloatUniform("uAccentGlow", activeConfig.accentGlow)
                surfaceShader.setFloatUniform("uEdgeFalloff", activeConfig.edgeFalloff)
                surfaceShader.setFloatUniform("uLensZoom", activeConfig.lensZoom)
                surfaceShader.setFloatUniform("uRefractionCurve", activeConfig.refractionCurve)
                surfaceShader.setFloatUniform("uDispersion", activeConfig.dispersion)
                surfaceShader.setFloatUniform("uBlurIntensity", (activeConfig.blurIntensityDp / 32f).coerceIn(0f, 1f))
                surfaceShader.setFloatUniform("uTintColor", tintColor.red, tintColor.green, tintColor.blue, 1f)
                surfaceShader.setFloatUniform("uAccentColor", resolvedAccent.red, resolvedAccent.green, resolvedAccent.blue, 1f)
                surfaceShader.setFloatUniform("uSecondaryColor", resolvedSecondary.red, resolvedSecondary.green, resolvedSecondary.blue, 1f)
                ShaderBrush(surfaceShader)
            } else {
                null
            }

            val blurFactor = (activeConfig.blurIntensityDp / 32f).coerceIn(0f, 1f)
            val fallbackFillAlpha = (activeConfig.tintScrim * 0.82f + blurFactor * 0.10f + if (dark) 0.16f else 0.24f).coerceIn(0.14f, 0.78f)
            val fallbackBrush = Brush.verticalGradient(
                colors = listOf(
                    tintColor.copy(alpha = (fallbackFillAlpha + activeConfig.specularRim * 0.14f).coerceIn(0.15f, 0.85f)),
                    resolvedAccent.copy(alpha = (fallbackFillAlpha * 0.42f + activeConfig.accentGlow * 0.14f).coerceIn(0.08f, 0.45f)),
                    tintColor.copy(alpha = fallbackFillAlpha)
                )
            )

            onDrawBehind {
                if (agslBrush != null) {
                    drawRect(brush = agslBrush)
                } else {
                    drawRect(brush = fallbackBrush)
                    // Specular top caustic sheen + subtle chromatic edge in fallback path
                    val rimAlpha = (0.18f + activeConfig.specularRim * 0.55f).coerceIn(0.1f, 0.8f)
                    drawLine(
                        color = Color.White.copy(alpha = rimAlpha),
                        start = Offset(cornerPx.coerceAtMost(w * 0.25f), 1.2.dp.toPx()),
                        end = Offset(w - cornerPx.coerceAtMost(w * 0.25f), 1.2.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx()
                    )
                    if (activeConfig.dispersion > 0.01f) {
                        val edgeInset = (minOf(w, h) * activeConfig.edgeFalloff * 0.35f).coerceAtLeast(2f)
                        drawRoundRect(
                            color = resolvedAccent.copy(alpha = (activeConfig.dispersion * 1.1f).coerceIn(0.05f, 0.32f)),
                            topLeft = Offset(edgeInset * 0.2f, edgeInset * 0.2f),
                            size = Size((w - edgeInset * 0.4f).coerceAtLeast(1f), (h - edgeInset * 0.4f).coerceAtLeast(1f)),
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }
        }
        .border(if (isButton) 1.dp else 1.1.dp, glassBorderBrush, resolvedShape)
}
