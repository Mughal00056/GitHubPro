package com.example

import com.example.data.models.ClipTransform
import com.example.data.models.ClipTransition
import com.example.data.models.ClipType
import com.example.data.models.InterpolationType
import com.example.data.models.KeyframeNode
import com.example.data.models.KeyframeProperty
import com.example.data.models.KeyframeTrack
import com.example.data.models.TimelineClip
import com.example.data.models.Track
import com.example.data.models.TrackType
import com.example.data.models.TransitionType
import com.example.data.models.VideoProject
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.media.decoder.SrtParser
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorCoreUnitTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `keyframe evaluator interpolates linear and bezier curves accurately`() {
        val clip = TimelineClip(
            id = "clip1",
            trackId = "track_l1",
            type = ClipType.VIDEO,
            title = "Clip 1",
            startTimeMs = 1000L,
            durationMs = 2000L,
            transform = ClipTransform(scaleLocked = false),
            keyframes = listOf(
                KeyframeTrack(
                    property = KeyframeProperty.POSITION_X,
                    keyframes = listOf(
                        KeyframeNode(timeMs = 0L, value = 0f, interpolation = InterpolationType.LINEAR),
                        KeyframeNode(timeMs = 1000L, value = 200f, interpolation = InterpolationType.CUBIC_BEZIER, cp1X = 0.2f, cp1Y = 0.8f, cp2X = 0.8f, cp2Y = 0.95f),
                        KeyframeNode(timeMs = 2000L, value = 400f, interpolation = InterpolationType.LINEAR)
                    )
                ),
                KeyframeTrack(
                    property = KeyframeProperty.OPACITY,
                    keyframes = listOf(
                        KeyframeNode(timeMs = 0L, value = 0f, interpolation = InterpolationType.EASE_IN),
                        KeyframeNode(timeMs = 1000L, value = 100f, interpolation = InterpolationType.EASE_OUT)
                    )
                )
            )
        )

        val midLinear = KeyframeEvaluator.evaluate(clip, 1500L)
        assertEquals(100f, midLinear.positionX, 0.5f)
        // Ease In at t=0.5 gives 0.125 -> 12.5% opacity
        assertEquals(12.5f, midLinear.opacity, 0.5f)

        val midBezier = KeyframeEvaluator.evaluate(clip, 2500L)
        // Aggressive ease-out Bezier (cp1Y=0.8) should be well above 300 at midpoint
        assertTrue("Expected Bezier positionX > 300, was ${midBezier.positionX}", midBezier.positionX > 300f)

        val clampedEnd = KeyframeEvaluator.evaluate(clip, 3500L)
        assertEquals(400f, clampedEnd.positionX, 0.1f)
    }

    @Test
    fun `keyframe evaluator applies fade and zoom transitions`() {
        val clip = TimelineClip(
            id = "clip2",
            trackId = "track_l1",
            type = ClipType.IMAGE,
            title = "Photo",
            startTimeMs = 0L,
            durationMs = 3000L,
            transitionIn = ClipTransition(TransitionType.ZOOM_IN, durationMs = 1000L)
        )
        val atStart = KeyframeEvaluator.evaluate(clip, 0L)
        assertEquals(0f, atStart.transitionAlpha, 0.01f)
        assertEquals(0.4f, atStart.transitionScaleMultiplier, 0.01f)

        val afterIntro = KeyframeEvaluator.evaluate(clip, 1200L)
        assertEquals(1f, afterIntro.transitionAlpha, 0.01f)
        assertEquals(1f, afterIntro.transitionScaleMultiplier, 0.01f)
    }

    @Test
    fun `srt parser round trip preserves cues and timestamps`() {
        val rawSrt = """
            1
            00:00:01,250 --> 00:00:03,500
            Welcome to After Motion

            2
            00:00:04,000 --> 00:00:06,750
            Multitrack Editing
        """.trimIndent()

        val cues = SrtParser.parse(rawSrt)
        assertEquals(2, cues.size)
        assertEquals(1250L, cues[0].startMs)
        assertEquals(3500L, cues[0].endMs)
        assertEquals("Welcome to After Motion", cues[0].text)

        val serialized = SrtParser.serialize(cues)
        val reparsed = SrtParser.parse(serialized)
        assertEquals(cues.size, reparsed.size)
        assertEquals(cues[1].startMs, reparsed[1].startMs)
        assertEquals(cues[1].text, reparsed[1].text)
    }

    @Test
    fun `video project json serialization round trip succeeds`() {
        val project = VideoProject(
            id = "proj_test",
            name = "Cinema Edit",
            width = 1920,
            height = 1080,
            fps = 60,
            durationMs = 15000L,
            tracks = listOf(
                Track(
                    id = "t1",
                    label = "L1",
                    type = TrackType.VIDEO,
                    clips = listOf(
                        TimelineClip(
                            id = "c1",
                            trackId = "t1",
                            type = ClipType.VIDEO,
                            title = "Shot_01.mp4",
                            durationMs = 4500L,
                            trimEndMs = 4500L,
                            sourceDurationMs = 4500L
                        )
                    )
                )
            )
        )

        val encoded = json.encodeToString(project)
        val decoded = json.decodeFromString<VideoProject>(encoded)
        assertEquals(project.name, decoded.name)
        assertEquals(60, decoded.fps)
        assertEquals(1, decoded.tracks.size)
        assertEquals("Shot_01.mp4", decoded.tracks.first().clips.first().title)
    }

    @Test
    fun `easing catalog and speed ramp presets are complete and valid`() {
        assertEquals(22, com.example.data.models.EasingPresetCatalog.presets.size)
        com.example.data.models.EasingPresetCatalog.presets.forEach { preset ->
            val mid = KeyframeEvaluator.solveCubicBezier(0.5f, preset.cp1X, preset.cp1Y, preset.cp2X, preset.cp2Y)
            assertTrue("Expected finite easing value for ${preset.id}", mid.isFinite())
        }
        assertEquals(8, com.example.data.models.SpeedRampPreset.entries.size)
        com.example.data.models.SpeedRampPreset.entries.forEach { ramp ->
            assertTrue("Expected speed ramp points for ${ramp.name}", ramp.points.size >= 2)
        }
        assertTrue(com.example.data.models.ShapeType.entries.containsAll(
            listOf(
                com.example.data.models.ShapeType.SOLID,
                com.example.data.models.ShapeType.RECTANGLE,
                com.example.data.models.ShapeType.CIRCLE,
                com.example.data.models.ShapeType.TRIANGLE,
                com.example.data.models.ShapeType.STAR,
                com.example.data.models.ShapeType.POLYGON,
                com.example.data.models.ShapeType.CAPSULE
            )
        ))
    }
}

