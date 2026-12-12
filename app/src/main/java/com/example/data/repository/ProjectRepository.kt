package com.example.data.repository

import com.example.data.database.ExportHistoryDao
import com.example.data.database.ExportHistoryEntity
import com.example.data.database.ProjectDao
import com.example.data.database.ProjectEntity
import com.example.data.models.ClipEffects
import com.example.data.models.ClipTransform
import com.example.data.models.ClipTransition
import com.example.data.models.ClipType
import com.example.data.models.ColorGrading
import com.example.data.models.ExportConfig
import com.example.data.models.InterpolationType
import com.example.data.models.KeyframeNode
import com.example.data.models.KeyframeProperty
import com.example.data.models.KeyframeTrack
import com.example.data.models.LutPreset
import com.example.data.models.ProjectCreationMode
import com.example.data.models.ProjectTemplate
import com.example.data.models.ShapeLayerStyle
import com.example.data.models.ShapeType
import com.example.data.models.TextAnimationType
import com.example.data.models.TextLayerStyle
import com.example.data.models.TimelineClip
import com.example.data.models.Track
import com.example.data.models.TrackType
import com.example.data.models.TransitionType
import com.example.data.models.VideoProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val exportHistoryDao: ExportHistoryDao
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val allProjects: Flow<List<VideoProject>> = projectDao.observeAllProjects().map { list ->
        list.mapNotNull { decodeProject(it) }
    }

    val exportHistory: Flow<List<ExportHistoryEntity>> = exportHistoryDao.observeAllExports()

    fun searchProjects(query: String): Flow<List<VideoProject>> =
        projectDao.searchProjects(query).map { list ->
            list.mapNotNull { decodeProject(it) }
        }

    suspend fun getProject(id: String): VideoProject? {
        val entity = projectDao.getProjectById(id) ?: return null
        return decodeProject(entity)
    }

    suspend fun createNewProject(
        name: String? = null,
        width: Int = 1080,
        height: Int = 1920,
        fps: Int = 30,
        projectMode: ProjectCreationMode = ProjectCreationMode.PROJECT,
        canvasBackgroundHex: Long? = null
    ): VideoProject {
        val count = projectDao.getProjectCount() + 1
        val projectName = name?.takeIf { it.isNotBlank() } ?: "Untitled Project $count"
        val project = VideoProject(
            id = UUID.randomUUID().toString(),
            name = projectName,
            width = width,
            height = height,
            fps = fps,
            durationMs = 10_000L,
            isDraft = true,
            projectMode = projectMode,
            canvasBackgroundHex = canvasBackgroundHex,
            tracks = listOf(
                Track(id = UUID.randomUUID().toString(), label = "T1", type = TrackType.VIDEO)
            ),
            markers = listOf(
                com.example.data.models.TimelineMarker(timeMs = 0L, label = "M1")
            ),
            exportConfig = ExportConfig(fps = fps)
        )
        saveProject(project)
        return project
    }

    suspend fun createProjectFromTemplate(template: ProjectTemplate): VideoProject {
        val l1Id = UUID.randomUUID().toString()
        val l2Id = UUID.randomUUID().toString()
        val t1Id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val project = when (template.id) {
            "tpl_kinetic_reel" -> VideoProject(
                name = template.title,
                width = template.width,
                height = template.height,
                durationMs = 8000L,
                tracks = listOf(
                    Track(
                        id = l1Id,
                        label = "L1",
                        type = TrackType.SHAPE,
                        clips = listOf(
                            TimelineClip(
                                trackId = l1Id,
                                type = ClipType.SHAPE,
                                title = "Electric Backdrop",
                                durationMs = 8000L,
                                shapeStyle = ShapeLayerStyle(ShapeType.RECTANGLE, 0xFF0B1F4E, 0xFF3B82F6, 0f, 0f),
                                colorGrading = ColorGrading(lutPreset = LutPreset.CINEMA_TEAL, vignette = 35f)
                            )
                        )
                    ),
                    Track(
                        id = t1Id,
                        label = "T1",
                        type = TrackType.TEXT,
                        clips = listOf(
                            TimelineClip(
                                trackId = t1Id,
                                type = ClipType.TEXT,
                                title = "Kinetic Title",
                                durationMs = 8000L,
                                textStyle = TextLayerStyle(
                                    text = "AFTER MOTION",
                                    fontId = "Space Grotesk",
                                    fontSizeSp = 40f,
                                    gradientEnabled = true,
                                    gradientEndHex = 0xFF22D3EE,
                                    animation = TextAnimationType.FADE_UP
                                ),
                                keyframes = listOf(
                                    KeyframeTrack(
                                        property = KeyframeProperty.SCALE_X,
                                        keyframes = listOf(
                                            KeyframeNode(timeMs = 0L, value = 65f, interpolation = InterpolationType.EASE_OUT),
                                            KeyframeNode(timeMs = 1500L, value = 105f, interpolation = InterpolationType.CUBIC_BEZIER),
                                            KeyframeNode(timeMs = 6000L, value = 100f, interpolation = InterpolationType.LINEAR)
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
            "tpl_cyber_glitch" -> VideoProject(
                name = template.title,
                width = template.width,
                height = template.height,
                durationMs = 10000L,
                tracks = listOf(
                    Track(
                        id = l1Id,
                        label = "L1",
                        type = TrackType.SHAPE,
                        clips = listOf(
                            TimelineClip(
                                trackId = l1Id,
                                type = ClipType.SHAPE,
                                title = "Neon Diamond",
                                durationMs = 10000L,
                                shapeStyle = ShapeLayerStyle(ShapeType.DIAMOND, 0xFF1E6BFF, 0xFF22D3EE, 8f, 16f),
                                effects = ClipEffects(rgbSplit = 35f, chromaticAberration = 40f, glow = 50f),
                                transitionIn = ClipTransition(TransitionType.SPIN, 700L),
                                keyframes = listOf(
                                    KeyframeTrack(
                                        property = KeyframeProperty.ROTATION_Z,
                                        keyframes = listOf(
                                            KeyframeNode(timeMs = 0L, value = -45f, interpolation = InterpolationType.EASE_IN_OUT),
                                            KeyframeNode(timeMs = 5000L, value = 45f, interpolation = InterpolationType.EASE_IN_OUT)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Track(
                        id = t1Id,
                        label = "T1",
                        type = TrackType.TEXT,
                        clips = listOf(
                            TimelineClip(
                                trackId = t1Id,
                                type = ClipType.TEXT,
                                title = "Cyber Caption",
                                durationMs = 10000L,
                                transform = ClipTransform(positionY = 240f),
                                textStyle = TextLayerStyle(
                                    text = "CYBER PULSE",
                                    fontId = "Oswald",
                                    fontSizeSp = 36f,
                                    colorHex = 0xFF22D3EE,
                                    animation = TextAnimationType.GLOW_PULSE
                                )
                            )
                        )
                    )
                )
            )
            else -> VideoProject(
                name = template.title,
                width = template.width,
                height = template.height,
                durationMs = 8000L,
                createdAt = now,
                updatedAt = now,
                tracks = listOf(
                    Track(
                        id = l1Id,
                        label = "L1",
                        type = TrackType.SHAPE,
                        clips = listOf(
                            TimelineClip(
                                trackId = l1Id,
                                type = ClipType.SHAPE,
                                title = "Warm Backdrop",
                                durationMs = 8000L,
                                shapeStyle = ShapeLayerStyle(ShapeType.CIRCLE, 0xFFF59E0B, 0xFFFFFFFF, 6f, 0f),
                                colorGrading = ColorGrading(temperature = 28f, vignette = 40f, lutPreset = LutPreset.WARM_GOLD),
                                effects = ClipEffects(filmGrain = 25f)
                            )
                        )
                    ),
                    Track(
                        id = l2Id,
                        label = "T1",
                        type = TrackType.TEXT,
                        clips = listOf(
                            TimelineClip(
                                trackId = l2Id,
                                type = ClipType.TEXT,
                                title = "Story Quote",
                                durationMs = 8000L,
                                textStyle = TextLayerStyle(
                                    text = template.title,
                                    fontId = "Playfair Display",
                                    fontSizeSp = 34f,
                                    animation = TextAnimationType.FADE_UP
                                )
                            )
                        )
                    )
                )
            )
        }
        saveProject(project)
        return project
    }

    suspend fun saveProject(project: VideoProject) {
        val computedDuration = recomputeDuration(project)
        val updated = project.copy(
            durationMs = computedDuration,
            updatedAt = System.currentTimeMillis()
        )
        val entity = ProjectEntity(
            id = updated.id,
            name = updated.name,
            width = updated.width,
            height = updated.height,
            fps = updated.fps,
            durationMs = updated.durationMs,
            thumbnailPath = updated.thumbnailPath,
            isDraft = updated.isDraft,
            createdAt = updated.createdAt,
            updatedAt = updated.updatedAt,
            projectJson = json.encodeToString(updated)
        )
        projectDao.upsertProject(entity)
    }

    suspend fun renameProject(projectId: String, newName: String) {
        val existing = getProject(projectId) ?: return
        saveProject(existing.copy(name = newName.trim().ifEmpty { existing.name }))
    }

    suspend fun duplicateProject(projectId: String): VideoProject? {
        val existing = getProject(projectId) ?: return null
        val copy = existing.copy(
            id = UUID.randomUUID().toString(),
            name = "${existing.name} Copy",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        saveProject(copy)
        return copy
    }

    suspend fun deleteProject(projectId: String) {
        projectDao.deleteProjectById(projectId)
    }

    suspend fun recordExport(entity: ExportHistoryEntity) {
        exportHistoryDao.insertExport(entity)
    }

    suspend fun deleteExportRecord(id: String) {
        exportHistoryDao.deleteExportById(id)
    }

    private fun recomputeDuration(project: VideoProject): Long {
        val maxEnd = project.tracks.flatMap { it.clips }.maxOfOrNull { it.endTimeMs } ?: 0L
        return maxOf(maxEnd, 5000L)
    }

    private fun decodeProject(entity: ProjectEntity): VideoProject? =
        runCatching { json.decodeFromString<VideoProject>(entity.projectJson) }.getOrNull()
}
