package com.example.media.renderer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.opengl.GLES20
import androidx.media3.common.Effect
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import androidx.media3.effect.MatrixTransformation
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.TextureOverlay
import com.example.data.models.ChromaKeyConfig
import com.example.data.models.ClipEffects
import com.example.data.models.ColorGrading
import com.example.data.models.LutPreset
import com.example.data.models.MaskConfig
import com.example.data.models.MaskType
import com.example.data.models.ShapeType
import com.example.data.models.TextAlignmentMode
import com.example.data.models.TimelineClip
import com.example.data.models.VideoProject
import com.example.editor.keyframes.KeyframeEvaluator
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom OpenGL ES 2.0 fragment shader effect implementing Color Grading, LUT presets,
 * RGB Split, Glitch, Film Grain, VHS, Vignette, Chroma Key (Green Screen), and Masking
 * inside both real-time ExoPlayer preview and Media3 Transformer MP4 export.
 */
@UnstableApi
class AfterMotionGlEffect(
    private val colorGrading: ColorGrading,
    private val clipEffects: ClipEffects,
    private val chromaKey: ChromaKeyConfig,
    private val mask: MaskConfig
) : GlEffect {

    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return AfterMotionGlShaderProgram(
            useHdr = useHdr,
            colorGrading = colorGrading,
            clipEffects = clipEffects,
            chromaKey = chromaKey,
            mask = mask
        )
    }

    override fun isNoOp(inputWidth: Int, inputHeight: Int): Boolean {
        return colorGrading == ColorGrading() &&
            clipEffects == ClipEffects() &&
            !chromaKey.enabled &&
            mask.type == MaskType.NONE
    }
}

@UnstableApi
private class AfterMotionGlShaderProgram(
    useHdr: Boolean,
    private val colorGrading: ColorGrading,
    private val clipEffects: ClipEffects,
    private val chromaKey: ChromaKeyConfig,
    private val mask: MaskConfig
) : BaseGlShaderProgram(useHdr, 1) {

    private var glProgram: GlProgram? = null
    private var width: Int = 1
    private var height: Int = 1

    init {
        val vertexShader = """
            attribute vec4 aFramePosition;
            varying vec2 vTexSamplingCoord;
            void main() {
                gl_Position = aFramePosition;
                vTexSamplingCoord = vec2(aFramePosition.x * 0.5 + 0.5, aFramePosition.y * 0.5 + 0.5);
            }
        """.trimIndent()

        val fragmentShader = """
            precision mediump float;
            uniform sampler2D uTexSampler;
            varying vec2 vTexSamplingCoord;
            uniform float uTimeSec;
            uniform float uBrightness;
            uniform float uContrast;
            uniform float uSaturation;
            uniform float uTemperature;
            uniform float uTint;
            uniform float uHighlights;
            uniform float uShadows;
            uniform float uSharpen;
            uniform float uBlur;
            uniform float uVignette;
            uniform float uLutMode;
            uniform float uGlow;
            uniform float uRgbSplit;
            uniform float uGlitch;
            uniform float uFilmGrain;
            uniform float uVhs;
            uniform float uChromaEnabled;
            uniform vec3 uKeyColor;
            uniform float uKeySimilarity;
            uniform float uKeySmoothness;
            uniform float uMaskType;
            uniform vec2 uMaskCenter;
            uniform float uMaskScale;
            uniform float uMaskFeather;
            uniform float uMaskInverted;
            uniform vec2 uTexelSize;

            float rand(vec2 co) {
                return fract(sin(dot(co.xy, vec2(12.9898, 78.233))) * 43758.5453);
            }

            void main() {
                vec2 uv = vTexSamplingCoord;

                // Glitch horizontal displacement
                if (uGlitch > 0.01) {
                    float band = floor(uv.y * 24.0 + uTimeSec * 8.0);
                    float n = rand(vec2(band, floor(uTimeSec * 12.0)));
                    if (n > 0.78) {
                        uv.x += (n - 0.85) * 0.08 * uGlitch;
                    }
                }

                // VHS wobble
                if (uVhs > 0.01) {
                    uv.x += sin(uv.y * 40.0 + uTimeSec * 15.0) * 0.004 * uVhs;
                }

                vec4 base = texture2D(uTexSampler, clamp(uv, 0.001, 0.999));
                vec3 rgb = base.rgb;

                // Blur / Glow 5-tap kernel
                if (uBlur > 0.01 || uGlow > 0.01) {
                    float spread = (uBlur * 4.0 + uGlow * 3.0);
                    vec3 s1 = texture2D(uTexSampler, clamp(uv + vec2(uTexelSize.x * spread, 0.0), 0.001, 0.999)).rgb;
                    vec3 s2 = texture2D(uTexSampler, clamp(uv - vec2(uTexelSize.x * spread, 0.0), 0.001, 0.999)).rgb;
                    vec3 s3 = texture2D(uTexSampler, clamp(uv + vec2(0.0, uTexelSize.y * spread), 0.001, 0.999)).rgb;
                    vec3 s4 = texture2D(uTexSampler, clamp(uv - vec2(0.0, uTexelSize.y * spread), 0.001, 0.999)).rgb;
                    vec3 blurred = (rgb + s1 + s2 + s3 + s4) * 0.2;
                    if (uBlur > 0.01) rgb = mix(rgb, blurred, clamp(uBlur, 0.0, 1.0));
                    if (uGlow > 0.01) rgb = rgb + max(blurred - 0.5, 0.0) * uGlow * 0.85;
                }

                // Sharpen
                if (uSharpen > 0.01) {
                    vec3 n1 = texture2D(uTexSampler, clamp(uv + vec2(uTexelSize.x, 0.0), 0.001, 0.999)).rgb;
                    vec3 n2 = texture2D(uTexSampler, clamp(uv - vec2(uTexelSize.x, 0.0), 0.001, 0.999)).rgb;
                    vec3 n3 = texture2D(uTexSampler, clamp(uv + vec2(0.0, uTexelSize.y), 0.001, 0.999)).rgb;
                    vec3 n4 = texture2D(uTexSampler, clamp(uv - vec2(0.0, uTexelSize.y), 0.001, 0.999)).rgb;
                    vec3 lap = rgb * 5.0 - (n1 + n2 + n3 + n4);
                    rgb = mix(rgb, lap, uSharpen * 0.65);
                }

                // RGB Split / Chromatic Aberration
                if (uRgbSplit > 0.001) {
                    float shift = uRgbSplit * 0.018;
                    float r = texture2D(uTexSampler, clamp(uv + vec2(shift, 0.0), 0.001, 0.999)).r;
                    float b = texture2D(uTexSampler, clamp(uv - vec2(shift, 0.0), 0.001, 0.999)).b;
                    rgb = vec3(r, rgb.g, b);
                }

                // Brightness & Contrast
                rgb += uBrightness;
                rgb = (rgb - 0.5) * uContrast + 0.5;

                // Temperature & Tint
                rgb.r += uTemperature * 0.18;
                rgb.b -= uTemperature * 0.18;
                rgb.g += uTint * 0.15;

                // Highlights & Shadows
                float lum = dot(rgb, vec3(0.299, 0.587, 0.114));
                rgb += uShadows * (1.0 - smoothstep(0.0, 0.5, lum)) * 0.25;
                rgb += uHighlights * smoothstep(0.5, 1.0, lum) * 0.25;

                // Saturation
                float gray = dot(rgb, vec3(0.299, 0.587, 0.114));
                rgb = mix(vec3(gray), rgb, uSaturation);

                // LUT Presets
                if (uLutMode > 0.5 && uLutMode < 1.5) {
                    // Teal & Orange
                    rgb = mix(rgb, vec3(rgb.r * 1.12, rgb.g * 0.98, rgb.b * 0.85 + 0.08), 0.45);
                } else if (uLutMode >= 1.5 && uLutMode < 2.5) {
                    // Warm Gold
                    rgb = vec3(rgb.r * 1.12, rgb.g * 1.04, rgb.b * 0.86);
                } else if (uLutMode >= 2.5 && uLutMode < 3.5) {
                    // Noir B&W
                    float bw = dot(rgb, vec3(0.299, 0.587, 0.114));
                    bw = (bw - 0.5) * 1.28 + 0.5;
                    rgb = vec3(bw);
                } else if (uLutMode >= 3.5 && uLutMode < 4.5) {
                    // Vintage Film
                    rgb = vec3(rgb.r * 1.05 + 0.03, rgb.g * 0.97 + 0.02, rgb.b * 0.85 + 0.05);
                } else if (uLutMode >= 4.5) {
                    // Cyber Neon
                    rgb = vec3(rgb.r * 1.08, rgb.g * 0.95 + 0.05, rgb.b * 1.2 + 0.08);
                }

                // VHS Scanlines
                if (uVhs > 0.01) {
                    float scan = sin(uv.y * 280.0) * 0.06 * uVhs;
                    rgb -= scan;
                }

                // Film Grain
                if (uFilmGrain > 0.01) {
                    float g = (rand(uv + fract(uTimeSec)) - 0.5) * uFilmGrain * 0.28;
                    rgb += g;
                }

                // Vignette
                if (uVignette > 0.01) {
                    float dist = distance(uv, vec2(0.5, 0.5));
                    float vig = smoothstep(0.75, 0.25, dist * (0.8 + uVignette * 0.7));
                    rgb *= mix(1.0, vig, uVignette);
                }

                // Chroma Key (Green Screen)
                float outAlpha = base.a;
                if (uChromaEnabled > 0.5) {
                    float d = distance(rgb, uKeyColor);
                    float maskAlpha = smoothstep(uKeySimilarity, uKeySimilarity + max(0.01, uKeySmoothness), d);
                    outAlpha *= maskAlpha;
                    rgb = rgb * maskAlpha;
                }

                // Shape / Linear Masking
                if (uMaskType > 0.5) {
                    float m = 1.0;
                    if (uMaskType < 1.5) {
                        // Rectangle
                        vec2 d = abs(uv - uMaskCenter) / max(0.05, uMaskScale * 0.5);
                        float edge = max(d.x, d.y);
                        m = 1.0 - smoothstep(1.0 - uMaskFeather, 1.0 + uMaskFeather, edge);
                    } else if (uMaskType < 2.5) {
                        // Circle
                        float d = distance(uv, uMaskCenter) / max(0.05, uMaskScale * 0.5);
                        m = 1.0 - smoothstep(1.0 - uMaskFeather, 1.0 + uMaskFeather, d);
                    } else if (uMaskType < 3.5) {
                        // Linear
                        m = smoothstep(uMaskCenter.y - uMaskFeather, uMaskCenter.y + uMaskFeather, uv.y);
                    } else {
                        // Mirror strip
                        float d = abs(uv.y - uMaskCenter.y) / max(0.05, uMaskScale * 0.5);
                        m = 1.0 - smoothstep(1.0 - uMaskFeather, 1.0 + uMaskFeather, d);
                    }
                    if (uMaskInverted > 0.5) m = 1.0 - m;
                    rgb *= m;
                    outAlpha *= m;
                }

                gl_FragColor = vec4(clamp(rgb, 0.0, 1.0), outAlpha);
            }
        """.trimIndent()

        try {
            glProgram = GlProgram(vertexShader, fragmentShader)
            glProgram?.setBufferAttribute(
                "aFramePosition",
                GlUtil.getNormalizedCoordinateBounds(),
                GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
            )
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        width = max(1, inputWidth)
        height = max(1, inputHeight)
        return Size(width, height)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        val program = glProgram ?: return
        program.use()
        program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
        program.setFloatUniform("uTimeSec", presentationTimeUs / 1_000_000f)
        program.setFloatUniform("uBrightness", colorGrading.brightness / 100f * 0.4f)
        program.setFloatUniform("uContrast", 1f + colorGrading.contrast / 100f * 0.8f)
        program.setFloatUniform("uSaturation", (1f + colorGrading.saturation / 100f).coerceAtLeast(0f))
        program.setFloatUniform("uTemperature", colorGrading.temperature / 100f)
        program.setFloatUniform("uTint", colorGrading.tint / 100f)
        program.setFloatUniform("uHighlights", colorGrading.highlights / 100f)
        program.setFloatUniform("uShadows", colorGrading.shadows / 100f)
        program.setFloatUniform("uSharpen", colorGrading.sharpen / 100f)
        program.setFloatUniform("uBlur", colorGrading.blur / 100f)
        program.setFloatUniform("uVignette", colorGrading.vignette / 100f)
        val lutId = when (colorGrading.lutPreset) {
            LutPreset.NONE -> 0f
            LutPreset.CINEMA_TEAL -> 1f
            LutPreset.WARM_GOLD -> 2f
            LutPreset.NOIR -> 3f
            LutPreset.VINTAGE_70S -> 4f
            LutPreset.CYBER_NEON -> 5f
        }
        program.setFloatUniform("uLutMode", lutId)
        program.setFloatUniform("uGlow", clipEffects.glow / 100f)
        program.setFloatUniform("uRgbSplit", (clipEffects.rgbSplit + clipEffects.chromaticAberration) / 100f)
        program.setFloatUniform("uGlitch", clipEffects.glitch / 100f)
        program.setFloatUniform("uFilmGrain", clipEffects.filmGrain / 100f)
        program.setFloatUniform("uVhs", clipEffects.vhs / 100f)
        program.setFloatUniform("uChromaEnabled", if (chromaKey.enabled) 1f else 0f)
        val keyR = ((chromaKey.keyColorHex shr 16) and 0xFF) / 255f
        val keyG = ((chromaKey.keyColorHex shr 8) and 0xFF) / 255f
        val keyB = (chromaKey.keyColorHex and 0xFF) / 255f
        program.setFloatsUniform("uKeyColor", floatArrayOf(keyR, keyG, keyB))
        program.setFloatUniform("uKeySimilarity", chromaKey.similarity)
        program.setFloatUniform("uKeySmoothness", chromaKey.smoothness)
        val maskId = when (mask.type) {
            MaskType.NONE -> 0f
            MaskType.RECTANGLE -> 1f
            MaskType.CIRCLE -> 2f
            MaskType.LINEAR -> 3f
            MaskType.MIRROR -> 4f
        }
        program.setFloatUniform("uMaskType", maskId)
        program.setFloatsUniform("uMaskCenter", floatArrayOf(mask.centerX, mask.centerY))
        program.setFloatUniform("uMaskScale", mask.scale)
        program.setFloatUniform("uMaskFeather", mask.feather)
        program.setFloatUniform("uMaskInverted", if (mask.inverted) 1f else 0f)
        program.setFloatsUniform("uTexelSize", floatArrayOf(1f / width, 1f / height))
        program.bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
    }

    override fun release() {
        super.release()
        glProgram?.delete()
        glProgram = null
    }
}

@UnstableApi
object Media3EffectsBuilder {

    fun buildClipVideoEffects(clip: TimelineClip, canvasWidth: Int, canvasHeight: Int): List<Effect> {
        val list = mutableListOf<Effect>()

        // 1. Keyframe & Transform MatrixTransformation (Position, Scale, Rotation, Flip, Shake, Transitions)
        val matrixEffect = MatrixTransformation { presentationTimeUs ->
            val localMs = presentationTimeUs / 1000L
            val globalMs = clip.startTimeMs + localMs
            val eval = KeyframeEvaluator.evaluate(clip, globalMs)
            val matrix = Matrix()
            val sx = (eval.scaleX / 100f) * eval.transitionScaleMultiplier *
                (if (clip.transform.flipHorizontal) -1f else 1f)
            val sy = (eval.scaleY / 100f) * eval.transitionScaleMultiplier *
                (if (clip.transform.flipVertical) -1f else 1f)
            val shakeX = if (clip.effects.shake > 0f) {
                sin(presentationTimeUs / 45_000.0).toFloat() * (clip.effects.shake / 100f) * 0.05f
            } else 0f
            val shakeY = if (clip.effects.shake > 0f) {
                cos(presentationTimeUs / 38_000.0).toFloat() * (clip.effects.shake / 100f) * 0.05f
            } else 0f

            val normTx = (eval.positionX / (canvasWidth * 0.5f)) + eval.transitionOffsetXFraction * 2f + shakeX
            val normTy = -(eval.positionY / (canvasHeight * 0.5f)) + shakeY
            matrix.postScale(sx, sy)
            matrix.postRotate(eval.rotationZ + eval.transitionRotationOffset)
            matrix.postTranslate(normTx, normTy)
            matrix
        }
        list.add(matrixEffect)

        // 2. Custom GLSL Color Grading, Effects, Chroma Key & Masking
        val glEffect = AfterMotionGlEffect(
            colorGrading = clip.colorGrading,
            clipEffects = clip.effects,
            chromaKey = clip.chromaKey,
            mask = clip.mask
        )
        list.add(glEffect)

        return list
    }

    /**
     * Renders Text, Shape, and Subtitle layers into an animated BitmapOverlay
     * so exported MP4 videos contain all layered typography, shapes, and SRT subtitles!
     */
    fun buildProjectOverlayEffect(project: VideoProject, outW: Int, outH: Int): OverlayEffect? {
        val overlayTracks = project.tracks.filter {
            it.isVisible && it.clips.any { c -> c.textStyle != null || c.shapeStyle != null || c.srtCues.isNotEmpty() }
        }
        if (overlayTracks.isEmpty()) return null

        val dynamicOverlay = object : BitmapOverlay() {
            private var cachedBitmap: Bitmap? = null
            private var lastStepMs: Long = -1L

            override fun getBitmap(presentationTimeUs: Long): Bitmap {
                val timeMs = (presentationTimeUs / 1000L)
                // Quantize to ~33ms frame step for smooth keyframe & animation rendering
                val step = (timeMs / 33L) * 33L
                val existing = cachedBitmap
                if (existing != null && step == lastStepMs) return existing

                val bmp = existing ?: Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888).also {
                    cachedBitmap = it
                }
                bmp.eraseColor(android.graphics.Color.TRANSPARENT)
                val canvas = Canvas(bmp)

                project.tracks.filter { it.isVisible }.forEach { track ->
                    track.clips.filter { timeMs in it.startTimeMs..it.endTimeMs }.forEach { clip ->
                        val eval = KeyframeEvaluator.evaluate(clip, timeMs)
                        val alphaInt = ((eval.opacity / 100f) * eval.transitionAlpha * 255f).toInt().coerceIn(0, 255)
                        if (alphaInt <= 0) return@forEach

                        val cx = outW * 0.5f + eval.positionX * (outW / project.width.toFloat())
                        val cy = outH * 0.5f + eval.positionY * (outH / project.height.toFloat())

                        canvas.save()
                        canvas.translate(cx, cy)
                        canvas.rotate(eval.rotationZ + eval.transitionRotationOffset)
                        canvas.scale(
                            (eval.scaleX / 100f) * eval.transitionScaleMultiplier,
                            (eval.scaleY / 100f) * eval.transitionScaleMultiplier
                        )

                        clip.shapeStyle?.let { shape ->
                            drawShape(canvas, shape, outW, outH, alphaInt)
                        }

                        clip.textStyle?.let { ts ->
                            drawStyledText(canvas, ts.text, ts, outW, alphaInt)
                        }

                        clip.srtCues.firstOrNull { timeMs in it.startMs..it.endMs }?.let { cue ->
                            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = android.graphics.Color.WHITE
                                textSize = outW * 0.045f
                                textAlign = Paint.Align.CENTER
                                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                setShadowLayer(6f, 0f, 2f, android.graphics.Color.BLACK)
                            }
                            canvas.drawText(cue.text, 0f, outH * 0.34f, subPaint)
                        }
                        canvas.restore()
                    }
                }
                lastStepMs = step
                return bmp
            }
        }
        return OverlayEffect(listOf<TextureOverlay>(dynamicOverlay))
    }

    private fun drawShape(
        canvas: Canvas,
        shape: com.example.data.models.ShapeLayerStyle,
        outW: Int,
        outH: Int,
        alphaInt: Int
    ) {
        val half = min(outW, outH) * 0.22f
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = shape.fillColorHex.toInt()
            alpha = alphaInt
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = shape.strokeColorHex.toInt()
            strokeWidth = shape.strokeWidth
            alpha = alphaInt
        }

        when (shape.shapeType) {
            ShapeType.SOLID -> {
                canvas.drawRect(-half * 4f, -half * 4f, half * 4f, half * 4f, fillPaint)
            }
            ShapeType.RECTANGLE -> {
                val r = RectF(-half, -half * 0.7f, half, half * 0.7f)
                canvas.drawRoundRect(r, shape.cornerRadius, shape.cornerRadius, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawRoundRect(r, shape.cornerRadius, shape.cornerRadius, strokePaint)
            }
            ShapeType.CAPSULE -> {
                val r = RectF(-half, -half * 0.55f, half, half * 0.55f)
                val pillR = half * 0.55f
                canvas.drawRoundRect(r, pillR, pillR, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawRoundRect(r, pillR, pillR, strokePaint)
            }
            ShapeType.CIRCLE -> {
                canvas.drawCircle(0f, 0f, half, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawCircle(0f, 0f, half, strokePaint)
            }
            ShapeType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(0f, -half)
                    lineTo(half, half * 0.85f)
                    lineTo(-half, half * 0.85f)
                    close()
                }
                canvas.drawPath(path, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawPath(path, strokePaint)
            }
            ShapeType.POLYGON -> {
                val path = Path()
                for (i in 0 until 5) {
                    val ang = Math.toRadians((i * 72 - 90).toDouble())
                    val x = (cos(ang) * half).toFloat()
                    val y = (sin(ang) * half).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                canvas.drawPath(path, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawPath(path, strokePaint)
            }
            ShapeType.DIAMOND -> {
                val path = Path().apply {
                    moveTo(0f, -half)
                    lineTo(half, 0f)
                    lineTo(0f, half)
                    lineTo(-half, 0f)
                    close()
                }
                canvas.drawPath(path, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawPath(path, strokePaint)
            }
            ShapeType.STAR -> {
                val path = Path()
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) half else half * 0.45f
                    val ang = Math.toRadians((i * 36 - 90).toDouble())
                    val x = (cos(ang) * rad).toFloat()
                    val y = (sin(ang) * rad).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                canvas.drawPath(path, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawPath(path, strokePaint)
            }
            ShapeType.ARROW -> {
                val path = Path().apply {
                    moveTo(-half, -half * 0.25f)
                    lineTo(half * 0.25f, -half * 0.25f)
                    lineTo(half * 0.25f, -half * 0.65f)
                    lineTo(half, 0f)
                    lineTo(half * 0.25f, half * 0.65f)
                    lineTo(half * 0.25f, half * 0.25f)
                    lineTo(-half, half * 0.25f)
                    close()
                }
                canvas.drawPath(path, fillPaint)
                if (shape.strokeWidth > 0f) canvas.drawPath(path, strokePaint)
            }
        }
    }

    private fun drawStyledText(
        canvas: Canvas,
        text: String,
        style: com.example.data.models.TextLayerStyle,
        outW: Int,
        alphaInt: Int
    ) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = style.fontSizeSp * (outW / 360f)
            textAlign = when (style.alignment) {
                TextAlignmentMode.START -> Paint.Align.LEFT
                TextAlignmentMode.CENTER -> Paint.Align.CENTER
                TextAlignmentMode.END -> Paint.Align.RIGHT
            }
            typeface = Typeface.create(Typeface.DEFAULT, if (style.fontWeight >= 600) Typeface.BOLD else Typeface.NORMAL)
            letterSpacing = style.letterSpacing * 0.05f
            alpha = alphaInt
            if (style.gradientEnabled) {
                shader = LinearGradient(
                    -outW * 0.25f, 0f, outW * 0.25f, 0f,
                    style.colorHex.toInt(), style.gradientEndHex.toInt(),
                    Shader.TileMode.CLAMP
                )
            } else {
                color = style.colorHex.toInt()
            }
            if (style.shadowEnabled) {
                setShadowLayer(8f, 0f, 3f, style.shadowColorHex.toInt())
            }
        }
        if (style.backgroundEnabled) {
            val w = textPaint.measureText(text) + 48f
            val h = textPaint.textSize * 1.4f
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = style.backgroundColorHex.toInt()
                alpha = alphaInt
            }
            canvas.drawRoundRect(RectF(-w / 2f, -h / 2f, w / 2f, h / 2f), 16f, 16f, bgPaint)
        }
        if (style.strokeWidth > 0f) {
            val strokePaint = Paint(textPaint).apply {
                shader = null
                this.style = Paint.Style.STROKE
                strokeWidth = style.strokeWidth * 2f
                color = style.strokeColorHex.toInt()
            }
            canvas.drawText(text, 0f, textPaint.textSize * 0.35f, strokePaint)
        }
        canvas.drawText(text, 0f, textPaint.textSize * 0.35f, textPaint)
    }
}
