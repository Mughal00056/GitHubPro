package com.example.data.models

data class MusicTrackAsset(
    val id: String,
    val title: String,
    val category: String,
    val durationMs: Long,
    val baseFreqHz: Float
)

data class ProjectTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val width: Int,
    val height: Int,
    val durationLabel: String,
    val accentHex: Long
)

data class TutorialGuide(
    val id: String,
    val title: String,
    val durationLabel: String,
    val difficulty: String,
    val summary: String,
    val steps: List<String>
)

object BuiltInCatalog {
    val templates = listOf(
        ProjectTemplate(
            id = "tpl_kinetic_reel",
            title = "Kinetic Typography Reel",
            subtitle = "Bold animated titles · 9:16 Vertical · Bezier scale",
            width = 1080,
            height = 1920,
            durationLabel = "00:08",
            accentHex = 0xFF3B82F6L
        ),
        ProjectTemplate(
            id = "tpl_cyber_glitch",
            title = "Cyber Pulse & Glow",
            subtitle = "RGB split + rotating 3D diamond · 1080×1920",
            width = 1080,
            height = 1920,
            durationLabel = "00:10",
            accentHex = 0xFF22D3EEL
        ),
        ProjectTemplate(
            id = "tpl_warm_cinema",
            title = "Warm Film Quote",
            subtitle = "Vintage grain & teal-gold grade · 16:9 Cinema",
            width = 1920,
            height = 1080,
            durationLabel = "00:08",
            accentHex = 0xFFF59E0BL
        )
    )

    val tutorials = listOf(
        TutorialGuide(
            id = "tut_keyframes",
            title = "Cubic Bézier Keyframes & Graph Editor",
            durationLabel = "3 min",
            difficulty = "Intermediate",
            summary = "Sculpt velocity curves with Anchor, Position, Scale, Rotation, and Opacity keyframes.",
            steps = listOf(
                "Tap any clip and open Transform or the Curve icon in the timeline footer.",
                "Place two keyframe diamonds along the timeline playhead.",
                "Drag spline handles or pick one of the 22 Easing Library presets."
            )
        ),
        TutorialGuide(
            id = "tut_chroma_mask",
            title = "Chroma Key & Shape Mask Compositing",
            durationLabel = "4 min",
            difficulty = "Beginner",
            summary = "Key out green screens in real-time GLSL shaders and feather geometric masks.",
            steps = listOf(
                "Select your overlay video clip and choose Chroma or Effects.",
                "Enable Chroma Key and tune Similarity, Smoothness, and Spill Suppression.",
                "Combine with Circle or Rectangle masks and animate Scale keyframes."
            )
        ),
        TutorialGuide(
            id = "tut_speed_ramp",
            title = "Hero Time & Optical Flow Speed Ramps",
            durationLabel = "2 min",
            difficulty = "Pro",
            summary = "Create smooth velocity ramps with custom Shutter Angle motion blur.",
            steps = listOf(
                "Select a clip and open Speed -> Curve from the contextual toolbar.",
                "Pick Hero Time or Bullet Time, then tap Bake Time Remap.",
                "Enable Motion Blur to blend fast velocity transitions naturally."
            )
        )
    )

    val musicAndSfx = listOf(
        MusicTrackAsset("bgm_neon", "Neon Pulse Beat", "Synthwave", 12000L, 110f),
        MusicTrackAsset("bgm_cinema", "Ambient Cinema Swell", "Cinematic", 10000L, 146.8f),
        MusicTrackAsset("sfx_whoosh", "Crisp Whoosh Transition", "SFX", 2000L, 320f),
        MusicTrackAsset("bgm_lofi", "Midnight Lo-Fi Chord", "Lo-Fi", 14000L, 196f),
        MusicTrackAsset("sfx_drop", "Sub Bass Impact", "SFX", 2500L, 65f)
    )
}
