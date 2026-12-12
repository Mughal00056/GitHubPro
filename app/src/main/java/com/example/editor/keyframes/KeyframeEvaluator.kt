package com.example.editor.keyframes

import com.example.data.models.ClipTransform
import com.example.data.models.InterpolationType
import com.example.data.models.KeyframeNode
import com.example.data.models.KeyframeProperty
import com.example.data.models.TimelineClip
import com.example.data.models.TransitionType
import kotlin.math.pow

data class EvaluatedTransform(
    val anchorX: Float = 0f,
    val anchorY: Float = 0f,
    val anchorZ: Float = 0f,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val positionZ: Float = 0f,
    val scaleX: Float = 100f,
    val scaleY: Float = 100f,
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
    val rotationZ: Float = 0f,
    val opacity: Float = 100f,
    val temperature: Float = 0f,
    val volume: Float = 100f,
    val transitionAlpha: Float = 1f,
    val transitionScaleMultiplier: Float = 1f,
    val transitionRotationOffset: Float = 0f,
    val transitionOffsetXFraction: Float = 0f
)

object KeyframeEvaluator {

    fun evaluate(clip: TimelineClip, globalTimeMs: Long): EvaluatedTransform {
        val localMs = (globalTimeMs - clip.startTimeMs).coerceIn(0L, clip.durationMs)
        val base = clip.transform

        fun evalTrack(prop: KeyframeProperty, fallback: Float): Float {
            val nodes = clip.keyframes.firstOrNull { it.property == prop }?.keyframes
            if (nodes.isNullOrEmpty()) return fallback
            return evaluateNodes(nodes.sortedBy { it.timeMs }, localMs)
        }

        val scaleX = evalTrack(KeyframeProperty.SCALE_X, base.scaleX)
        val scaleY = if (base.scaleLocked && clip.keyframes.none { it.property == KeyframeProperty.SCALE_Y && it.keyframes.isNotEmpty() }) {
            scaleX
        } else {
            evalTrack(KeyframeProperty.SCALE_Y, base.scaleY)
        }

        var transitionAlpha = 1f
        var transitionScale = 1f
        var transitionRot = 0f
        var transitionOffsetX = 0f

        clip.transitionIn?.let { tr ->
            if (tr.type != TransitionType.NONE && tr.durationMs > 0L && localMs < tr.durationMs) {
                val p = (localMs.toFloat() / tr.durationMs.toFloat()).coerceIn(0f, 1f)
                when (tr.type) {
                    TransitionType.FADE -> transitionAlpha *= p
                    TransitionType.ZOOM_IN -> {
                        transitionAlpha *= p
                        transitionScale *= (0.4f + 0.6f * p)
                    }
                    TransitionType.ZOOM_OUT -> {
                        transitionAlpha *= p
                        transitionScale *= (1.6f - 0.6f * p)
                    }
                    TransitionType.SPIN -> {
                        transitionAlpha *= p
                        transitionRot += -180f * (1f - p)
                    }
                    TransitionType.SLIDE_LEFT -> {
                        transitionOffsetX += (1f - p)
                    }
                    TransitionType.SLIDE_RIGHT -> {
                        transitionOffsetX -= (1f - p)
                    }
                    TransitionType.WIPE_LEFT, TransitionType.WIPE_UP, TransitionType.MASK_CIRCLE -> {
                        transitionAlpha *= p
                    }
                    TransitionType.NONE -> Unit
                }
            }
        }

        clip.transitionOut?.let { tr ->
            val outStart = (clip.durationMs - tr.durationMs).coerceAtLeast(0L)
            if (tr.type != TransitionType.NONE && tr.durationMs > 0L && localMs > outStart) {
                val p = ((clip.durationMs - localMs).toFloat() / tr.durationMs.toFloat()).coerceIn(0f, 1f)
                when (tr.type) {
                    TransitionType.FADE -> transitionAlpha *= p
                    TransitionType.ZOOM_IN -> {
                        transitionAlpha *= p
                        transitionScale *= (0.4f + 0.6f * p)
                    }
                    TransitionType.ZOOM_OUT -> {
                        transitionAlpha *= p
                        transitionScale *= (1.6f - 0.6f * p)
                    }
                    TransitionType.SPIN -> {
                        transitionAlpha *= p
                        transitionRot += 180f * (1f - p)
                    }
                    TransitionType.SLIDE_LEFT -> transitionOffsetX -= (1f - p)
                    TransitionType.SLIDE_RIGHT -> transitionOffsetX += (1f - p)
                    TransitionType.WIPE_LEFT, TransitionType.WIPE_UP, TransitionType.MASK_CIRCLE -> transitionAlpha *= p
                    TransitionType.NONE -> Unit
                }
            }
        }

        return EvaluatedTransform(
            anchorX = evalTrack(KeyframeProperty.ANCHOR_X, base.anchorX),
            anchorY = evalTrack(KeyframeProperty.ANCHOR_Y, base.anchorY),
            anchorZ = evalTrack(KeyframeProperty.ANCHOR_Z, base.anchorZ),
            positionX = evalTrack(KeyframeProperty.POSITION_X, base.positionX),
            positionY = evalTrack(KeyframeProperty.POSITION_Y, base.positionY),
            positionZ = evalTrack(KeyframeProperty.POSITION_Z, base.positionZ),
            scaleX = scaleX,
            scaleY = scaleY,
            rotationX = evalTrack(KeyframeProperty.ROTATION_X, base.rotationX),
            rotationY = evalTrack(KeyframeProperty.ROTATION_Y, base.rotationY),
            rotationZ = evalTrack(KeyframeProperty.ROTATION_Z, base.rotationZ),
            opacity = evalTrack(KeyframeProperty.OPACITY, base.opacity).coerceIn(0f, 100f),
            temperature = evalTrack(KeyframeProperty.TEMPERATURE, clip.colorGrading.temperature),
            volume = evalTrack(KeyframeProperty.VOLUME, clip.audioConfig.volume * 100f),
            transitionAlpha = transitionAlpha.coerceIn(0f, 1f),
            transitionScaleMultiplier = transitionScale,
            transitionRotationOffset = transitionRot,
            transitionOffsetXFraction = transitionOffsetX
        )
    }

    fun getCurrentPropertyValue(clip: TimelineClip, prop: KeyframeProperty, localMs: Long): Float {
        val eval = evaluate(clip, clip.startTimeMs + localMs)
        return when (prop) {
            KeyframeProperty.ANCHOR_X -> eval.anchorX
            KeyframeProperty.ANCHOR_Y -> eval.anchorY
            KeyframeProperty.ANCHOR_Z -> eval.anchorZ
            KeyframeProperty.POSITION_X -> eval.positionX
            KeyframeProperty.POSITION_Y -> eval.positionY
            KeyframeProperty.POSITION_Z -> eval.positionZ
            KeyframeProperty.SCALE_X -> eval.scaleX
            KeyframeProperty.SCALE_Y -> eval.scaleY
            KeyframeProperty.ROTATION_X -> eval.rotationX
            KeyframeProperty.ROTATION_Y -> eval.rotationY
            KeyframeProperty.ROTATION_Z -> eval.rotationZ
            KeyframeProperty.OPACITY -> eval.opacity
            KeyframeProperty.TEMPERATURE -> eval.temperature
            KeyframeProperty.VOLUME -> eval.volume
        }
    }

    fun withPropertyEdited(base: ClipTransform, prop: KeyframeProperty, value: Float): ClipTransform {
        return when (prop) {
            KeyframeProperty.ANCHOR_X -> base.copy(anchorX = value)
            KeyframeProperty.ANCHOR_Y -> base.copy(anchorY = value)
            KeyframeProperty.ANCHOR_Z -> base.copy(anchorZ = value)
            KeyframeProperty.POSITION_X -> base.copy(positionX = value)
            KeyframeProperty.POSITION_Y -> base.copy(positionY = value)
            KeyframeProperty.POSITION_Z -> base.copy(positionZ = value)
            KeyframeProperty.SCALE_X -> if (base.scaleLocked) base.copy(scaleX = value, scaleY = value) else base.copy(scaleX = value)
            KeyframeProperty.SCALE_Y -> if (base.scaleLocked) base.copy(scaleX = value, scaleY = value) else base.copy(scaleY = value)
            KeyframeProperty.ROTATION_X -> base.copy(rotationX = value)
            KeyframeProperty.ROTATION_Y -> base.copy(rotationY = value)
            KeyframeProperty.ROTATION_Z -> base.copy(rotationZ = value)
            KeyframeProperty.OPACITY -> base.copy(opacity = value.coerceIn(0f, 100f))
            KeyframeProperty.TEMPERATURE, KeyframeProperty.VOLUME -> base
        }
    }

    fun solveCubicBezier(xTarget: Float, cp1X: Float, cp1Y: Float, cp2X: Float, cp2Y: Float): Float {
        val x = xTarget.coerceIn(0f, 1f)
        if (x <= 0f) return 0f
        if (x >= 1f) return 1f
        var lo = 0f
        var hi = 1f
        var t = x
        repeat(16) {
            t = (lo + hi) * 0.5f
            val bx = cubicSample(t, cp1X, cp2X)
            if (bx < x) lo = t else hi = t
        }
        return cubicSample(t, cp1Y, cp2Y)
    }

    private fun cubicSample(t: Float, p1: Float, p2: Float): Float {
        val u = 1f - t
        return 3f * u * u * t * p1 + 3f * u * t * t * p2 + t * t * t
    }

    private fun evaluateNodes(sorted: List<KeyframeNode>, localMs: Long): Float {
        if (localMs <= sorted.first().timeMs) return sorted.first().value
        if (localMs >= sorted.last().timeMs) return sorted.last().value
        for (i in 0 until sorted.size - 1) {
            val a = sorted[i]
            val b = sorted[i + 1]
            if (localMs in a.timeMs..b.timeMs) {
                val span = (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
                val t = ((localMs - a.timeMs) / span).coerceIn(0f, 1f)
                val eased = when (a.interpolation) {
                    InterpolationType.LINEAR -> t
                    InterpolationType.EASE_IN -> t * t * t
                    InterpolationType.EASE_OUT -> 1f - (1f - t).pow(3)
                    InterpolationType.EASE_IN_OUT ->
                        if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
                    InterpolationType.CUBIC_BEZIER -> solveCubicBezier(t, a.cp1X, a.cp1Y, a.cp2X, a.cp2Y)
                }
                return a.value + (b.value - a.value) * eased
            }
        }
        return sorted.last().value
    }
}
