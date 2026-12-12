package com.example.data.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class TrackType {
    VIDEO, OVERLAY, IMAGE, TEXT, SHAPE, AUDIO
}

@Serializable
enum class ClipType {
    VIDEO, IMAGE, TEXT, SHAPE, AUDIO, FREEZE_FRAME,
    ADJUSTMENT, CAMERA, NULL_OBJECT, THREE_D_MESH, LIGHT, SIMULATION
}

@Serializable
enum class BlendMode(val label: String) {
    NORMAL("Normal"),
    MULTIPLY("Multiply"),
    SCREEN("Screen"),
    OVERLAY("Overlay"),
    ADD("Add"),
    DARKEN("Darken"),
    LIGHTEN("Lighten")
}

@Serializable
enum class SlowMoMode(val label: String) {
    OFF("Off"),
    FRAME_BLEND("Frame Blend"),
    OPTICAL_FLOW("Optical Flow")
}

@Serializable
enum class SpeedRampPreset(val label: String, val points: List<Pair<Float, Float>>) {
    NONE("None", listOf(0f to 1f, 1f to 1f)),
    CUSTOM("Custom", listOf(0f to 0.5f, 0.5f to 1.4f, 1f to 2.2f)),
    HERO_TIME("Hero Time", listOf(0f to 2.2f, 0.5f to 0.35f, 1f to 2.2f)),
    BULLET_TIME("Bullet Time", listOf(0f to 1.5f, 0.25f to 1.5f, 0.5f to 0.3f, 0.75f to 1.5f, 1f to 1.5f)),
    MONTAGE("Montage", listOf(0f to 0.8f, 0.35f to 1.2f, 0.55f to 2.4f, 0.8f to 0.9f, 1f to 1.0f)),
    FLASH_IN("Flash In", listOf(0f to 2.5f, 0.35f to 2.5f, 0.45f to 0.45f, 1f to 0.45f)),
    JUMP_CUT("Jump Cut", listOf(0f to 2.2f, 0.5f to 1.2f, 1f to 0.5f)),
    RAMP_UP("Ramp Up", listOf(0f to 0.4f, 0.55f to 1.1f, 1f to 2.5f))
}

data class EasingPreset(
    val id: String,
    val label: String,
    val cp1X: Float,
    val cp1Y: Float,
    val cp2X: Float,
    val cp2Y: Float
)

object EasingPresetCatalog {
    val presets = listOf(
        EasingPreset("ease", "ease", 0.25f, 0.10f, 0.25f, 1.00f),
        EasingPreset("ease-in", "ease-in", 0.42f, 0.00f, 1.00f, 1.00f),
        EasingPreset("ease-out", "ease-out", 0.00f, 0.00f, 0.58f, 1.00f),
        EasingPreset("quad", "quad", 0.45f, 0.05f, 0.55f, 0.95f),
        EasingPreset("quad-in", "quad-in", 0.55f, 0.09f, 0.68f, 0.53f),
        EasingPreset("quad-out", "quad-out", 0.25f, 0.46f, 0.45f, 0.94f),
        EasingPreset("cubic", "cubic", 0.65f, 0.05f, 0.36f, 1.00f),
        EasingPreset("cubic-in", "cubic-in", 0.55f, 0.06f, 0.68f, 0.19f),
        EasingPreset("cubic-out", "cubic-out", 0.22f, 0.61f, 0.36f, 1.00f),
        EasingPreset("quart", "quart", 0.77f, 0.00f, 0.18f, 1.00f),
        EasingPreset("quart-in", "quart-in", 0.90f, 0.03f, 0.69f, 0.22f),
        EasingPreset("quart-out", "quart-out", 0.17f, 0.84f, 0.44f, 1.00f),
        EasingPreset("quint", "quint", 0.86f, 0.00f, 0.07f, 1.00f),
        EasingPreset("quint-in", "quint-in", 0.76f, 0.05f, 0.86f, 0.06f),
        EasingPreset("quint-out", "quint-out", 0.23f, 1.00f, 0.32f, 1.00f),
        EasingPreset("expo", "expo", 0.95f, 0.05f, 0.05f, 0.95f),
        EasingPreset("expo-out", "expo-out", 0.19f, 1.00f, 0.22f, 1.00f),
        EasingPreset("circ", "circ", 0.79f, 0.14f, 0.15f, 0.86f),
        EasingPreset("circ-out", "circ-out", 0.08f, 0.82f, 0.17f, 1.00f),
        EasingPreset("back-in", "back-in", 0.60f, -0.28f, 0.74f, 0.05f),
        EasingPreset("back-out", "back-out", 0.18f, 0.89f, 0.32f, 1.28f),
        EasingPreset("linear", "linear", 0.33f, 0.33f, 0.66f, 0.66f)
    )
}

@Serializable
enum class TrackPropertyCategory {
    TRANSFORM, AUDIO, COLOR_GRADING, EFFECTS
}

@Serializable
enum class KeyframeProperty(val displayName: String, val axisGroup: String, val defaultMin: Float, val defaultMax: Float) {
    ANCHOR_X("Anchor X", "Anchor", -500f, 500f),
    ANCHOR_Y("Anchor Y", "Anchor", -500f, 500f),
    ANCHOR_Z("Anchor Z", "Anchor", -500f, 500f),
    POSITION_X("Position X", "Position", -1000f, 1000f),
    POSITION_Y("Position Y", "Position", -1000f, 1000f),
    POSITION_Z("Position Z", "Position", -1000f, 1000f),
    SCALE_X("Scale X", "Scale", 0f, 300f),
    SCALE_Y("Scale Y", "Scale", 0f, 300f),
    ROTATION_X("Rotation X", "Rotation X", -360f, 360f),
    ROTATION_Y("Rotation Y", "Rotation Y", -360f, 360f),
    ROTATION_Z("Rotation Z", "Rotation Z", -360f, 360f),
    OPACITY("Opacity", "Opacity", 0f, 100f),
    TEMPERATURE("Temperature", "Color Grading", -100f, 100f),
    VOLUME("Volume", "Audio", 0f, 200f)
}

@Serializable
enum class InterpolationType(val label: String) {
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In Out"),
    CUBIC_BEZIER("Bezier")
}

@Serializable
data class KeyframeNode(
    val id: String = UUID.randomUUID().toString(),
    val timeMs: Long,
    val value: Float,
    val interpolation: InterpolationType = InterpolationType.LINEAR,
    val cp1X: Float = 0.25f,
    val cp1Y: Float = 0.1f,
    val cp2X: Float = 0.75f,
    val cp2Y: Float = 0.9f
)

@Serializable
data class KeyframeTrack(
    val property: KeyframeProperty,
    val keyframes: List<KeyframeNode> = emptyList()
)

@Serializable
data class ClipTransform(
    val anchorX: Float = 0f,
    val anchorY: Float = 0f,
    val anchorZ: Float = 0f,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val positionZ: Float = 0f,
    val scaleX: Float = 100f,
    val scaleY: Float = 100f,
    val scaleLocked: Boolean = true,
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
    val rotationZ: Float = 0f,
    val opacity: Float = 100f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
)

@Serializable
enum class CropAspectPreset(val label: String, val ratio: Float?) {
    FREE("Free", null),
    RATIO_16_9("16:9", 16f / 9f),
    RATIO_9_16("9:16", 9f / 16f),
    RATIO_1_1("1:1", 1f),
    RATIO_4_5("4:5", 4f / 5f)
}

@Serializable
data class ClipCrop(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 1f,
    val bottom: Float = 1f,
    val aspectPreset: CropAspectPreset = CropAspectPreset.FREE
)

@Serializable
enum class LutPreset(val label: String) {
    NONE("None"),
    CINEMA_TEAL("Teal & Orange"),
    WARM_GOLD("Warm Gold"),
    NOIR("Noir B&W"),
    VINTAGE_70S("Vintage Film"),
    CYBER_NEON("Cyber Neon")
}

@Serializable
data class ColorGrading(
    val brightness: Float = 0f,      // -100..100
    val contrast: Float = 0f,        // -100..100
    val saturation: Float = 0f,      // -100..100
    val temperature: Float = 0f,     // -100..100
    val tint: Float = 0f,            // -100..100
    val highlights: Float = 0f,      // -100..100
    val shadows: Float = 0f,         // -100..100
    val sharpen: Float = 0f,         // 0..100
    val blur: Float = 0f,            // 0..100
    val vignette: Float = 0f,        // 0..100
    val lutPreset: LutPreset = LutPreset.NONE
)

@Serializable
data class ClipEffects(
    val glow: Float = 0f,
    val shadow: Float = 0f,
    val rgbSplit: Float = 0f,
    val glitch: Float = 0f,
    val shake: Float = 0f,
    val motionBlur: Float = 0f,
    val filmGrain: Float = 0f,
    val vhs: Float = 0f,
    val chromaticAberration: Float = 0f,
    val stabilization: Boolean = false
)

@Serializable
data class ChromaKeyConfig(
    val enabled: Boolean = false,
    val keyColorHex: Long = 0xFF00C853,
    val similarity: Float = 0.35f,
    val smoothness: Float = 0.15f,
    val spillSuppression: Float = 0.25f
)

@Serializable
enum class MaskType(val label: String) {
    NONE("None"),
    RECTANGLE("Rectangle"),
    CIRCLE("Circle"),
    LINEAR("Linear"),
    MIRROR("Mirror")
}

@Serializable
data class MaskConfig(
    val type: MaskType = MaskType.NONE,
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
    val scale: Float = 0.7f,
    val feather: Float = 0.12f,
    val inverted: Boolean = false
)

@Serializable
enum class TransitionType(val label: String) {
    NONE("None"),
    FADE("Fade"),
    ZOOM_IN("Zoom In"),
    ZOOM_OUT("Zoom Out"),
    SPIN("Spin"),
    SLIDE_LEFT("Slide Left"),
    SLIDE_RIGHT("Slide Right"),
    WIPE_LEFT("Wipe Left"),
    WIPE_UP("Wipe Up"),
    MASK_CIRCLE("Circle Mask")
}

@Serializable
data class ClipTransition(
    val type: TransitionType = TransitionType.NONE,
    val durationMs: Long = 500L
)

@Serializable
enum class TextAnimationType(val label: String) {
    NONE("None"),
    FADE_UP("Fade Up"),
    TYPEWRITER("Typewriter"),
    BOUNCE("Bounce"),
    GLOW_PULSE("Glow Pulse"),
    SLIDE_IN("Slide In")
}

@Serializable
enum class TextAlignmentMode(val label: String) {
    START("Left"), CENTER("Center"), END("Right")
}

@Serializable
data class TextLayerStyle(
    val text: String = "After Motion Text",
    val fontId: String = "Plus Jakarta Sans",
    val fontSizeSp: Float = 32f,
    val fontWeight: Int = 700,
    val colorHex: Long = 0xFFFFFFFF,
    val gradientEnabled: Boolean = false,
    val gradientEndHex: Long = 0xFF22D3EE,
    val strokeWidth: Float = 0f,
    val strokeColorHex: Long = 0xFF000000,
    val shadowEnabled: Boolean = true,
    val shadowColorHex: Long = 0x99000000,
    val backgroundEnabled: Boolean = false,
    val backgroundColorHex: Long = 0xAA0D1322,
    val letterSpacing: Float = 0f,
    val lineSpacing: Float = 1.2f,
    val alignment: TextAlignmentMode = TextAlignmentMode.CENTER,
    val animation: TextAnimationType = TextAnimationType.FADE_UP
)

@Serializable
enum class ShapeType(val label: String) {
    SOLID("Solid"),
    RECTANGLE("Square"),
    CIRCLE("Circle"),
    TRIANGLE("Triangle"),
    STAR("Star"),
    POLYGON("Polygon"),
    CAPSULE("Capsule"),
    DIAMOND("Diamond"),
    ARROW("Arrow")
}

@Serializable
data class ShapeLayerStyle(
    val shapeType: ShapeType = ShapeType.RECTANGLE,
    val fillColorHex: Long = 0xFF1E6BFF,
    val strokeColorHex: Long = 0xFFFFFFFF,
    val strokeWidth: Float = 4f,
    val cornerRadius: Float = 24f
)

@Serializable
data class AudioClipConfig(
    val volume: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val noiseReduction: Boolean = false,
    val isMuted: Boolean = false,
    val pan: Float = 0f
)

@Serializable
data class SubtitleCue(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

@Serializable
data class TimelineClip(
    val id: String = UUID.randomUUID().toString(),
    val trackId: String,
    val type: ClipType,
    val title: String,
    val sourceUri: String? = null,
    val proxyLabel: String = "PRX 720p",
    val startTimeMs: Long = 0L,
    val durationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val sourceDurationMs: Long = 5000L,
    val speed: Float = 1.0f,
    val isReversed: Boolean = false,
    val freezeAtMs: Long? = null,
    val transform: ClipTransform = ClipTransform(),
    val crop: ClipCrop = ClipCrop(),
    val colorGrading: ColorGrading = ColorGrading(),
    val effects: ClipEffects = ClipEffects(),
    val chromaKey: ChromaKeyConfig = ChromaKeyConfig(),
    val mask: MaskConfig = MaskConfig(),
    val transitionIn: ClipTransition? = null,
    val transitionOut: ClipTransition? = null,
    val textStyle: TextLayerStyle? = null,
    val shapeStyle: ShapeLayerStyle? = null,
    val audioConfig: AudioClipConfig = AudioClipConfig(),
    val keyframes: List<KeyframeTrack> = emptyList(),
    val waveformSamples: List<Float> = emptyList(),
    val srtCues: List<SubtitleCue> = emptyList(),
    val blendMode: BlendMode = BlendMode.NORMAL,
    val timeRemapOffset: Float = 0f,
    val slowMoMode: SlowMoMode = SlowMoMode.OFF,
    val speedRampPreset: SpeedRampPreset = SpeedRampPreset.NONE,
    val speedRampBaked: Boolean = false,
    val shutterAngleDeg: Float = 180f,
    val proxyEnabled: Boolean = true,
    val parentNullClipId: String? = null,
    val puppetPinOffsetX: Float = 0f,
    val puppetPinOffsetY: Float = 0f,
    val trackerEnabled: Boolean = false
) {
    val endTimeMs: Long get() = startTimeMs + durationMs
}

@Serializable
data class Track(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val type: TrackType,
    val isVisible: Boolean = true,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val isExpanded: Boolean = false,
    val expandedCategory: TrackPropertyCategory? = TrackPropertyCategory.COLOR_GRADING,
    val clips: List<TimelineClip> = emptyList()
)

@Serializable
data class TimelineMarker(
    val id: String = UUID.randomUUID().toString(),
    val timeMs: Long,
    val label: String = "Marker",
    val colorHex: Long = 0xFFFACC15
)

@Serializable
enum class ExportResolution(val label: String, val width: Int, val height: Int, val defaultBitrateMbps: Int) {
    RES_720P("720p HD", 720, 1280, 6),
    RES_1080P("1080p FHD", 1080, 1920, 12),
    RES_2K("2K QHD", 1440, 2560, 22),
    RES_4K("4K UHD", 2160, 3840, 35)
}

@Serializable
enum class ExportCodec(val label: String, val mimeType: String) {
    H264("H.264 (AVC)", "video/avc"),
    H265("H.265 (HEVC)", "video/hevc")
}

@Serializable
data class ExportConfig(
    val resolution: ExportResolution = ExportResolution.RES_1080P,
    val fps: Int = 30,
    val codec: ExportCodec = ExportCodec.H264,
    val bitrateMbps: Int = 12,
    val previewQuality: String = "540p"
)

@Serializable
enum class ProjectCreationMode(val label: String) {
    PROJECT("PROJECT"),
    ELEMENT("ELEMENT"),
    THREE_D("3D")
}

@Serializable
enum class ImportPlacementMode(val label: String) {
    SEQUENCE("Sequence"),
    MULTITRACK("Multitrack"),
    FLAT_STACK("Flat Stack")
}

@Serializable
data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Untitled Project 1",
    val width: Int = 1080,
    val height: Int = 1920,
    val fps: Int = 30,
    val durationMs: Long = 10000L,
    val thumbnailPath: String? = null,
    val isDraft: Boolean = true,
    val projectMode: ProjectCreationMode = ProjectCreationMode.PROJECT,
    val canvasBackgroundHex: Long? = null, // null = checkerboard transparent
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val tracks: List<Track> = listOf(
        Track(id = "track_t1", label = "T1", type = TrackType.VIDEO)
    ),
    val markers: List<TimelineMarker> = emptyList(),
    val exportConfig: ExportConfig = ExportConfig()
) {
    val aspectLabel: String
        get() {
            if (width <= 0 || height <= 0) return "16:9"
            val ratio = width.toFloat() / height.toFloat()
            return when {
                kotlin.math.abs(ratio - 16f / 9f) < 0.08f -> "16:9"
                kotlin.math.abs(ratio - 9f / 16f) < 0.08f -> "9:16"
                kotlin.math.abs(ratio - 4f / 5f) < 0.08f -> "4:5"
                kotlin.math.abs(ratio - 5f / 4f) < 0.08f -> "5:4"
                kotlin.math.abs(ratio - 1f) < 0.08f -> "1:1"
                else -> "${width}:${height}"
            }
        }
}
