package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiEraserMode
import com.example.ai.AiEraserRepository
import com.example.ai.AiEraserResult
import com.example.ai.AiEraserUiState
import com.example.ai.AiWorkflowKind
import com.example.ai.AiWorkflowSampleResponse
import com.example.ai.PlaceholderAiEraserRepository
import com.example.catalog.CharacterPreset
import com.example.catalog.StudioFeature
import com.example.catalog.ToolActionType
import com.example.data.ExportRecordEntity
import com.example.data.ProjectEntity
import com.example.data.ProjectJsonSerializer
import com.example.data.StudioDatabase
import com.example.data.StudioPreferencesRepository
import com.example.data.StudioRepository
import com.example.data.StudioUserPreferences
import com.example.engine.BackgroundLibrary
import com.example.engine.GoogleMediaImporter
import com.example.engine.HardwareCodecReport
import com.example.engine.MediaBitmapLoader
import com.example.engine.VideoExportEngine
import com.example.engine.VoiceRecorderEngine
import com.example.model.ActorLayerConfig
import com.example.model.AspectRatioPreset
import com.example.model.AudioRole
import com.example.model.AudioTrackConfig
import com.example.model.ColorGradingState
import com.example.model.InterpolationCurve
import com.example.model.KeyframePoint
import com.example.model.KeyframeProperty
import com.example.model.MagicEffectInstance
import com.example.model.MagicEffectKind
import com.example.model.MaskShapeType
import com.example.model.StoryboardCard
import com.example.model.StudioProject
import com.example.model.TextAnimStyle
import com.example.model.TextStickerOverlay
import com.example.model.ThreeDSceneState
import com.example.model.TimelineClip
import com.example.model.TrackType
import com.example.model.WorkspaceTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GoogleImportTarget {
    TIMELINE_CLIP,
    ACTOR_MEDIA,
    ACTOR_FACE,
    BACKGROUND_PHOTO
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val db = StudioDatabase.getInstance(application)
    private val repository = StudioRepository(db.studioProjectDao(), db.exportRecordDao())
    private val prefsRepository = StudioPreferencesRepository(application)
    private val aiEraserRepository: AiEraserRepository = PlaceholderAiEraserRepository()
    val voiceRecorder = VoiceRecorderEngine(application)

    private val _project = MutableStateFlow(createInitialProject())
    val project: StateFlow<StudioProject> = _project.asStateFlow()

    private val _activeWorkspace = MutableStateFlow(WorkspaceTab.EDIT)
    val activeWorkspace: StateFlow<WorkspaceTab> = _activeWorkspace.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>("clip_hero_plate")
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _selectedActorId = MutableStateFlow<String?>("actor_hero_1")
    val selectedActorId: StateFlow<String?> = _selectedActorId.asStateFlow()

    private val _selectedEffectId = MutableStateFlow<String?>("fx_portal_1")
    val selectedEffectId: StateFlow<String?> = _selectedEffectId.asStateFlow()

    private val _selectedAnimProperty = MutableStateFlow(KeyframeProperty.POS_X)
    val selectedAnimProperty: StateFlow<KeyframeProperty> = _selectedAnimProperty.asStateFlow()

    private val _selectedAnimCurve = MutableStateFlow(InterpolationCurve.EASE_IN_OUT)
    val selectedAnimCurve: StateFlow<InterpolationCurve> = _selectedAnimCurve.asStateFlow()

    private val _recoveryDraft = MutableStateFlow<StudioProject?>(null)
    val recoveryDraft: StateFlow<StudioProject?> = _recoveryDraft.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0f)
    val exportProgress: StateFlow<Float> = _exportProgress.asStateFlow()

    private val _exportMessage = MutableStateFlow<String?>(null)
    val exportMessage: StateFlow<String?> = _exportMessage.asStateFlow()

    private val _selectImageTarget = MutableStateFlow<GoogleImportTarget?>(null)
    val selectImageTarget: StateFlow<GoogleImportTarget?> = _selectImageTarget.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<String?>(null)
    val selectedImageUri: StateFlow<String?> = _selectedImageUri.asStateFlow()

    private val _isProcessingImage = MutableStateFlow(false)
    val isProcessingImage: StateFlow<Boolean> = _isProcessingImage.asStateFlow()

    private val _imageSelectionError = MutableStateFlow<String?>(null)
    val imageSelectionError: StateFlow<String?> = _imageSelectionError.asStateFlow()

    private val _aiEraserState = MutableStateFlow<AiEraserUiState>(AiEraserUiState.Idle)
    val aiEraserState: StateFlow<AiEraserUiState> = _aiEraserState.asStateFlow()

    private val _aiWorkflowSample = MutableStateFlow<AiWorkflowSampleResponse?>(null)
    val aiWorkflowSample: StateFlow<AiWorkflowSampleResponse?> = _aiWorkflowSample.asStateFlow()

    val codecReport: HardwareCodecReport = VideoExportEngine.probeHardwareEncoder()

    val savedProjects: StateFlow<List<ProjectEntity>> = repository.allProjects.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val exportedAssets: StateFlow<List<ExportRecordEntity>> = repository.allExports.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val userPreferences: StateFlow<StudioUserPreferences> = prefsRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioUserPreferences()
    )

    private val undoStack = ArrayDeque<StudioProject>()
    private val redoStack = ArrayDeque<StudioProject>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var playbackJob: Job? = null
    private var autosaveJob: Job? = null

    init {
        viewModelScope.launch {
            val draft = repository.getLatestRecoveryDraft()
            if (draft != null) {
                _recoveryDraft.value = draft
            }
        }
    }

    fun selectWorkspace(tab: WorkspaceTab) {
        _activeWorkspace.value = tab
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setDarkTheme(enabled) }
    }

    fun saveCreatorProfileSettings(displayName: String, aspectName: String, fps: Int) {
        viewModelScope.launch {
            prefsRepository.setCreatorDisplayName(displayName)
            prefsRepository.setDefaultExportConfig(aspectName, fps)
            runCatching { AspectRatioPreset.valueOf(aspectName) }.getOrNull()?.let { ratio ->
                setAspectRatio(ratio)
            }
            commitChange { it.copy(fps = fps.coerceIn(24, 60)) }
            _statusBanner.value = "Profile & studio settings saved"
        }
    }

    fun toggleFavoriteTool(toolId: String) {
        viewModelScope.launch { prefsRepository.toggleFavoriteTool(toolId) }
    }

    fun setAspectRatio(preset: AspectRatioPreset) {
        commitChange {
            it.copy(
                aspectRatio = preset,
                width = preset.width,
                height = preset.height
            )
        }
        _statusBanner.value = "Aspect Ratio set to ${preset.label}"
    }

    fun createNewProject() {
        val ratioName = userPreferences.value.defaultAspectRatioName
        val ratio = runCatching { AspectRatioPreset.valueOf(ratioName) }.getOrDefault(AspectRatioPreset.RATIO_16_9)
        val fresh = createInitialProject().copy(
            id = "proj_${System.currentTimeMillis()}",
            name = "Film Cut ${(savedProjects.value.size + 1).coerceAtLeast(1)}",
            aspectRatio = ratio,
            width = ratio.width,
            height = ratio.height,
            fps = userPreferences.value.defaultFps
        )
        commitChange(recordUndo = true) { fresh }
        _selectedClipId.value = fresh.clips.firstOrNull()?.id
        _selectedActorId.value = fresh.actors.firstOrNull()?.id
        _selectedEffectId.value = fresh.magicEffects.firstOrNull()?.id
        _activeWorkspace.value = WorkspaceTab.EDIT
        _statusBanner.value = "Created ${fresh.name}"
    }

    fun applyProjectTemplate(templateId: String) {
        val base = createInitialProject().copy(id = "proj_${System.currentTimeMillis()}")
        val templated = when (templateId) {
            "shorts_9_16" -> base.copy(
                name = "YouTube Shorts 9:16",
                aspectRatio = AspectRatioPreset.RATIO_9_16,
                width = AspectRatioPreset.RATIO_9_16.width,
                height = AspectRatioPreset.RATIO_9_16.height,
                fps = 60,
                activeBackgroundId = "bg_cyber_city",
                textOverlays = listOf(
                    TextStickerOverlay("ov_1", "SHORTS VFX", posX = 0.5f, posY = 0.18f, animStyle = TextAnimStyle.POP_BOUNCE)
                )
            )
            "reels_vfx" -> base.copy(
                name = "Magic Reels Cut",
                aspectRatio = AspectRatioPreset.RATIO_9_16,
                width = AspectRatioPreset.RATIO_9_16.width,
                height = AspectRatioPreset.RATIO_9_16.height,
                fps = 30,
                activeBackgroundId = "bg_magic_forest"
            )
            "clone_battle" -> {
                val clonedActor = base.actors.first().copy(cloneCount = 6, cloneSpreadX = 0.12f, heightMultiplier = 1.25f)
                base.copy(
                    name = "Clone Squad Scene",
                    actors = listOf(clonedActor),
                    activeBackgroundId = "bg_ancient_temple"
                )
            }
            else -> base.copy(
                name = "Anamorphic 21:9 Epic",
                aspectRatio = AspectRatioPreset.RATIO_21_9,
                width = AspectRatioPreset.RATIO_21_9.width,
                height = AspectRatioPreset.RATIO_21_9.height
            )
        }
        commitChange(recordUndo = true) { templated }
        _selectedClipId.value = templated.clips.firstOrNull()?.id
        _selectedActorId.value = templated.actors.firstOrNull()?.id
        _selectedEffectId.value = templated.magicEffects.firstOrNull()?.id
        _activeWorkspace.value = WorkspaceTab.EDIT
        _statusBanner.value = "Loaded template: ${templated.name}"
    }

    fun dismissRecoveryDraft() {
        _recoveryDraft.value = null
    }

    fun restoreRecoveryDraft() {
        val draft = _recoveryDraft.value ?: return
        commitChange(recordUndo = true) { draft }
        _selectedClipId.value = draft.clips.firstOrNull()?.id
        _selectedActorId.value = draft.actors.firstOrNull()?.id
        _selectedEffectId.value = draft.magicEffects.firstOrNull()?.id
        _recoveryDraft.value = null
        _statusBanner.value = "Restored unsaved studio session"
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun togglePlayback() {
        if (_isPlaying.value) pausePlayback() else startPlayback()
    }

    private fun startPlayback() {
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            val frameStepMs = 33L
            while (_isPlaying.value) {
                delay(frameStepMs)
                val curr = _project.value
                val nextMs = curr.playheadMs + frameStepMs
                val wrapped = if (nextMs > curr.totalDurationMs) 0L else nextMs
                _project.value = curr.copy(playheadMs = wrapped)
            }
        }
    }

    private fun pausePlayback() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekToMs(ms: Long) {
        val maxMs = _project.value.totalDurationMs
        _project.value = _project.value.copy(playheadMs = ms.coerceIn(0L, maxMs))
    }

    fun stepFrames(deltaFrames: Int) {
        pausePlayback()
        val frameMs = (1000L / _project.value.fps.coerceAtLeast(1)).coerceAtLeast(16L)
        seekToMs(_project.value.playheadMs + deltaFrames * frameMs)
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_project.value)
        _project.value = prev
        syncUndoFlags()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_project.value)
        _project.value = next
        syncUndoFlags()
    }

    private fun syncUndoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    private fun commitChange(recordUndo: Boolean = true, transform: (StudioProject) -> StudioProject) {
        val current = _project.value
        val updated = transform(current).copy(lastModifiedMs = System.currentTimeMillis())
        if (recordUndo && updated != current) {
            if (undoStack.size >= 40) undoStack.removeFirst()
            undoStack.addLast(current)
            redoStack.clear()
            syncUndoFlags()
        }
        _project.value = updated
        scheduleAutosave(updated)
    }

    private fun scheduleAutosave(proj: StudioProject) {
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            delay(900L)
            repository.saveAutosaveDraft(proj)
        }
    }

    fun selectClip(id: String) {
        _selectedClipId.value = id
    }

    fun selectActor(id: String) {
        _selectedActorId.value = id
    }

    fun selectEffect(id: String) {
        _selectedEffectId.value = id
    }

    fun openSelectImageMenu(target: GoogleImportTarget = GoogleImportTarget.TIMELINE_CLIP) {
        _imageSelectionError.value = null
        _selectImageTarget.value = target
    }

    fun dismissSelectImageMenu() {
        _selectImageTarget.value = null
    }

    fun clearImageSelectionError() {
        _imageSelectionError.value = null
    }

    fun reportImageSelectionError(message: String) {
        _isProcessingImage.value = false
        _imageSelectionError.value = message
        _statusBanner.value = message
    }

    fun handleSelectedImageUri(
        uri: Uri,
        target: GoogleImportTarget = _selectImageTarget.value ?: GoogleImportTarget.TIMELINE_CLIP,
        sourceLabel: String = "Photo"
    ) {
        handleSelectedMediaBatch(listOf(uri), target, sourceLabel)
    }

    fun handleSelectedMediaBatch(
        uris: List<Uri>,
        target: GoogleImportTarget = _selectImageTarget.value ?: GoogleImportTarget.TIMELINE_CLIP,
        sourceLabel: String = "Gallery"
    ) {
        if (uris.isEmpty()) {
            dismissSelectImageMenu()
            return
        }
        _selectImageTarget.value = null
        _isProcessingImage.value = true
        _imageSelectionError.value = null
        viewModelScope.launch {
            val importedRes = GoogleMediaImporter.importMultipleMediaUris(getApplication(), uris, "media")
            _isProcessingImage.value = false
            importedRes.fold(
                onSuccess = { items ->
                    val firstPhoto = items.firstOrNull { !it.isVideo }
                    if (firstPhoto != null) {
                        _selectedImageUri.value = firstPhoto.localUri.toString()
                    }
                    if (items.size == 1) {
                        val single = items.first()
                        applyImportedUriForTarget(target, single.localUri, isVideo = single.isVideo)
                        _statusBanner.value = "$sourceLabel: loaded ${if (single.isVideo) "video" else "photo"} in original quality"
                    } else {
                        var cursorMs = _project.value.playheadMs
                        val addedClips = mutableListOf<TimelineClip>()
                        items.forEachIndexed { idx, item ->
                            val dur = MediaBitmapLoader.probeMediaDurationMs(
                                getApplication(),
                                item.localUri.toString(),
                                item.isVideo
                            ).coerceAtMost(12000L)
                            addedClips.add(
                                TimelineClip(
                                    id = "clip_${System.currentTimeMillis()}_$idx",
                                    trackType = TrackType.VIDEO,
                                    title = "$sourceLabel ${if (item.isVideo) "Video" else "Photo"} ${idx + 1}",
                                    mediaUri = item.localUri.toString(),
                                    isVideo = item.isVideo,
                                    startMs = cursorMs,
                                    durationMs = dur
                                )
                            )
                            cursorMs += dur
                        }
                        commitChange { p ->
                            p.copy(
                                clips = p.clips + addedClips,
                                totalDurationMs = maxOf(p.totalDurationMs, cursorMs)
                            )
                        }
                        _selectedClipId.value = addedClips.firstOrNull()?.id
                        _activeWorkspace.value = WorkspaceTab.EDIT
                        _statusBanner.value = "$sourceLabel: added ${addedClips.size} items to timeline"
                    }
                },
                onFailure = { err ->
                    val msg = err.message ?: "Failed to load selected media."
                    _imageSelectionError.value = msg
                    _statusBanner.value = msg
                }
            )
        }
    }

    fun removeSelectedImage() {
        val currentUri = _selectedImageUri.value
        _selectedImageUri.value = null
        _imageSelectionError.value = null
        if (currentUri != null) {
            commitChange { proj ->
                val cleanedBg = if (proj.customBackgroundUri == currentUri) null else proj.customBackgroundUri
                val cleanedClips = if (proj.clips.size > 1) {
                    proj.clips.filterNot { it.mediaUri == currentUri }
                } else {
                    proj.clips.map { if (it.mediaUri == currentUri) it.copy(mediaUri = null) else it }
                }
                proj.copy(customBackgroundUri = cleanedBg, clips = cleanedClips)
            }
        }
        _statusBanner.value = "Selected image removed"
    }

    fun applyImportedUriForTarget(target: GoogleImportTarget, uri: Uri, isVideo: Boolean = false) {
        if (!isVideo) {
            _selectedImageUri.value = uri.toString()
        }
        when (target) {
            GoogleImportTarget.TIMELINE_CLIP -> {
                importMediaClip(uri, isVideo = isVideo)
                _activeWorkspace.value = WorkspaceTab.EDIT
            }
            GoogleImportTarget.ACTOR_MEDIA -> {
                val actId = _selectedActorId.value ?: _project.value.actors.firstOrNull()?.id
                if (actId != null) {
                    attachActorMedia(actId, uri)
                    _activeWorkspace.value = WorkspaceTab.ACTORS
                }
            }
            GoogleImportTarget.ACTOR_FACE -> {
                val actId = _selectedActorId.value ?: _project.value.actors.firstOrNull()?.id
                if (actId != null) {
                    attachFacePhoto(actId, uri)
                    _activeWorkspace.value = WorkspaceTab.ACTORS
                }
            }
            GoogleImportTarget.BACKGROUND_PHOTO -> {
                setCustomBackgroundPhoto(uri)
                _activeWorkspace.value = WorkspaceTab.BACKGROUNDS
            }
        }
    }

    fun importMediaClip(uri: Uri, isVideo: Boolean) {
        viewModelScope.launch {
            val stableUri = if (isVideo) {
                GoogleMediaImporter.cacheVideoUriLocally(getApplication(), uri, "clip")
            } else {
                GoogleMediaImporter.cacheImageUriLocally(getApplication(), uri, "clip")
            }
            val dur = MediaBitmapLoader.probeMediaDurationMs(getApplication(), stableUri.toString(), isVideo)
            val id = "clip_${System.currentTimeMillis()}"
            val title = if (isVideo) "Imported Video" else "Imported Photo"
            val newClip = TimelineClip(
                id = id,
                trackType = TrackType.VIDEO,
                title = title,
                mediaUri = stableUri.toString(),
                isVideo = isVideo,
                startMs = _project.value.playheadMs.coerceAtMost((_project.value.totalDurationMs - 2000L).coerceAtLeast(0L)),
                durationMs = dur.coerceAtMost(15000L)
            )
            commitChange { p ->
                val newTotal = maxOf(p.totalDurationMs, newClip.startMs + newClip.durationMs)
                p.copy(clips = p.clips + newClip, totalDurationMs = newTotal)
            }
            _selectedClipId.value = id
            _statusBanner.value = "$title added to V1 timeline"
        }
    }

    fun updateClip(updated: TimelineClip) {
        commitChange { p ->
            p.copy(clips = p.clips.map { if (it.id == updated.id) updated else it })
        }
    }

    fun updateClipPosition(id: String, x: Float, y: Float) {
        val clip = _project.value.clips.firstOrNull { it.id == id } ?: return
        commitChange(recordUndo = false) { p ->
            p.copy(clips = p.clips.map { if (it.id == id) clip.copy(posX = x, posY = y) else it })
        }
    }

    fun mergeSelectedWithNextClip() {
        val clips = _project.value.clips
        if (clips.size < 2) {
            _statusBanner.value = "Need at least 2 clips on timeline to merge."
            return
        }
        val selIdx = clips.indexOfFirst { it.id == _selectedClipId.value }.let { if (it < 0) 0 else it }
        val nextIdx = if (selIdx + 1 < clips.size) selIdx + 1 else selIdx - 1
        val first = clips[minOf(selIdx, nextIdx)]
        val second = clips[maxOf(selIdx, nextIdx)]
        val merged = first.copy(
            title = "${first.title} + ${second.title}",
            durationMs = (first.durationMs + second.durationMs).coerceAtMost(30_000L)
        )
        val remaining = clips.filterNot { it.id == second.id }.map { if (it.id == first.id) merged else it }
        commitChange { p -> p.copy(clips = remaining, totalDurationMs = maxOf(p.totalDurationMs, merged.startMs + merged.durationMs)) }
        _selectedClipId.value = merged.id
        _statusBanner.value = "Merged clips cleanly on V1 track"
    }

    fun addTextOrStickerOverlay(
        text: String,
        isSticker: Boolean,
        emoji: String,
        colorHex: Long,
        animStyle: TextAnimStyle,
        scale: Float
    ) {
        val ov = TextStickerOverlay(
            id = "ov_${System.currentTimeMillis()}",
            text = text,
            isSticker = isSticker,
            stickerEmoji = emoji,
            posX = 0.5f,
            posY = if (isSticker) 0.35f else 0.22f,
            scale = scale,
            colorHex = colorHex,
            animStyle = animStyle,
            startMs = _project.value.playheadMs.coerceAtMost((_project.value.totalDurationMs - 2000L).coerceAtLeast(0L)),
            durationMs = 5000L
        )
        commitChange { it.copy(textOverlays = it.textOverlays + ov) }
        _statusBanner.value = if (isSticker) "Stamped $emoji sticker on timeline" else "Added animated title"
    }

    fun deleteTextOverlay(id: String) {
        commitChange { p -> p.copy(textOverlays = p.textOverlays.filterNot { it.id == id }) }
    }

    fun applyErasedBitmapUri(uri: Uri) {
        MediaBitmapLoader.invalidateUri(uri.toString())
        val selClip = _project.value.clips.firstOrNull { it.id == _selectedClipId.value }
        if (selClip != null) {
            updateClip(selClip.copy(mediaUri = uri.toString(), isVideo = false))
            _selectedImageUri.value = uri.toString()
            _statusBanner.value = "Applied offline brushed transparent layer to clip"
        } else {
            importMediaClip(uri, isVideo = false)
        }
    }

    fun splitSelectedClipAtPlayhead() {
        val selId = _selectedClipId.value ?: return
        val clip = _project.value.clips.firstOrNull { it.id == selId } ?: return
        val cutMs = _project.value.playheadMs
        if (cutMs <= clip.startMs + 250L || cutMs >= clip.startMs + clip.durationMs - 250L) {
            _statusBanner.value = "Move playhead inside the clip to split."
            return
        }
        val firstDur = cutMs - clip.startMs
        val secondDur = clip.durationMs - firstDur
        val firstPart = clip.copy(durationMs = firstDur)
        val secondId = "${clip.id}_cut_${System.currentTimeMillis() % 1000}"
        val secondPart = clip.copy(
            id = secondId,
            title = "${clip.title} B",
            startMs = cutMs,
            durationMs = secondDur,
            sourceTrimStartMs = clip.sourceTrimStartMs + (firstDur * clip.speed).toLong()
        )
        commitChange { p ->
            p.copy(clips = p.clips.flatMap { if (it.id == selId) listOf(firstPart, secondPart) else listOf(it) })
        }
        _selectedClipId.value = secondId
        _statusBanner.value = "Split clip at ${cutMs}ms"
    }

    fun duplicateSelected() {
        val clipId = _selectedClipId.value
        val clip = _project.value.clips.firstOrNull { it.id == clipId }
        if (clip != null) {
            val copyId = "clip_${System.currentTimeMillis()}"
            val copy = clip.copy(id = copyId, title = "${clip.title} Copy", startMs = (clip.startMs + 800L).coerceAtMost(_project.value.totalDurationMs - 1000L))
            commitChange { p -> p.copy(clips = p.clips + copy) }
            _selectedClipId.value = copyId
            _statusBanner.value = "Duplicated ${clip.title}"
        }
    }

    fun deleteSelected() {
        val fxId = _selectedEffectId.value
        if (_activeWorkspace.value == WorkspaceTab.MAGIC && fxId != null) {
            commitChange { p -> p.copy(magicEffects = p.magicEffects.filterNot { it.id == fxId }) }
            _selectedEffectId.value = _project.value.magicEffects.firstOrNull()?.id
            return
        }
        val clipId = _selectedClipId.value ?: return
        if (_project.value.clips.size <= 1) {
            _statusBanner.value = "Keep at least one master plate clip."
            return
        }
        commitChange { p -> p.copy(clips = p.clips.filterNot { it.id == clipId }) }
        _selectedClipId.value = _project.value.clips.firstOrNull()?.id
    }

    fun spawnMagicEffect(kind: MagicEffectKind) {
        val id = "fx_${System.currentTimeMillis()}"
        val fx = MagicEffectInstance(
            id = id,
            departmentId = 9,
            featureId = "CUSTOM_${kind.name}",
            name = kind.label,
            kind = kind,
            startMs = _project.value.playheadMs.coerceAtMost((_project.value.totalDurationMs - 3000L).coerceAtLeast(0L)),
            durationMs = 5000L,
            originX = 0.5f,
            originY = 0.48f,
            primaryColorHex = when (kind) {
                MagicEffectKind.FIREBALL -> 0xFFFF5722
                MagicEffectKind.ICE_SHARDS, MagicEffectKind.WATER_SURGE -> 0xFF00D4FF
                MagicEffectKind.MAGIC_PORTAL, MagicEffectKind.MAGIC_SHIELD -> 0xFFF5B82E
                MagicEffectKind.EARTH_BLAST, MagicEffectKind.GROUND_CRACK, MagicEffectKind.ROCK_BARRAGE -> 0xFFD97706
                else -> 0xFF9D4EDD
            }
        )
        commitChange { p -> p.copy(magicEffects = p.magicEffects + fx) }
        _selectedEffectId.value = id
        _statusBanner.value = "Spawned ${kind.label} — drag on screen to aim"
    }

    fun updateMagicEffect(updated: MagicEffectInstance) {
        commitChange { p ->
            p.copy(magicEffects = p.magicEffects.map { if (it.id == updated.id) updated else it })
        }
    }

    fun updateMagicOrigin(id: String, x: Float, y: Float) {
        val fx = _project.value.magicEffects.firstOrNull { it.id == id } ?: return
        commitChange(recordUndo = false) { p ->
            p.copy(magicEffects = p.magicEffects.map { if (it.id == id) fx.copy(originX = x, originY = y) else it })
        }
    }

    fun addActorLayer() {
        val idx = _project.value.actors.size + 1
        val id = "actor_${System.currentTimeMillis()}"
        val newActor = ActorLayerConfig(
            id = id,
            name = "Actor 0$idx",
            personSlotLabel = "Person $idx",
            posX = (0.25f + (idx * 0.18f)).coerceIn(0.18f, 0.82f),
            posY = 0.60f
        )
        commitChange { p -> p.copy(actors = p.actors + newActor) }
        _selectedActorId.value = id
    }

    fun spawnCharacterPreset(preset: CharacterPreset) {
        val idx = _project.value.actors.size + 1
        val id = "actor_${System.currentTimeMillis()}"
        val actor = ActorLayerConfig(
            id = id,
            name = preset.name,
            presetId = preset.id,
            personSlotLabel = "Person $idx",
            heightMultiplier = preset.heightMultiplier,
            widthMultiplier = preset.widthMultiplier,
            clothingColorHex = preset.clothingColorHex,
            clothingStyle = preset.clothingStyle,
            bodyType = preset.bodyType,
            rimLightHex = preset.rimLightHex,
            rimIntensity = 0.6f,
            chromaKeyEnabled = preset.greenScreenReady,
            posX = (0.24f + ((idx - 1) * 0.22f)).coerceIn(0.16f, 0.84f),
            posY = 0.60f
        )
        commitChange { p -> p.copy(actors = p.actors + actor) }
        _selectedActorId.value = id
        _statusBanner.value = "Added character ${preset.name} to scene"
    }

    fun applyCharacterPresetToSelected(preset: CharacterPreset) {
        val act = _project.value.actors.firstOrNull { it.id == _selectedActorId.value } ?: return
        updateActor(
            act.copy(
                name = preset.name,
                presetId = preset.id,
                heightMultiplier = preset.heightMultiplier,
                widthMultiplier = preset.widthMultiplier,
                clothingColorHex = preset.clothingColorHex,
                clothingStyle = preset.clothingStyle,
                bodyType = preset.bodyType,
                rimLightHex = preset.rimLightHex
            )
        )
        _statusBanner.value = "Applied ${preset.name} to ${act.personSlotLabel}"
    }

    fun setupThreePersonHeightScene() {
        val baseActors = listOf(
            ActorLayerConfig(
                id = "actor_p1_${System.currentTimeMillis()}",
                name = "Person 1 (Left)",
                personSlotLabel = "Person 1",
                posX = 0.26f,
                posY = 0.60f,
                heightMultiplier = 0.92f,
                clothingColorHex = 0xFF1D4ED8L,
                rimLightHex = 0xFF00D4FFL
            ),
            ActorLayerConfig(
                id = "actor_p2_${System.currentTimeMillis() + 1}",
                name = "Person 2 (Center)",
                personSlotLabel = "Person 2",
                posX = 0.50f,
                posY = 0.60f,
                heightMultiplier = 1.18f,
                clothingColorHex = 0xFF6D28D9L,
                rimLightHex = 0xFFF5B82EL
            ),
            ActorLayerConfig(
                id = "actor_p3_${System.currentTimeMillis() + 2}",
                name = "Person 3 (Right)",
                personSlotLabel = "Person 3",
                posX = 0.74f,
                posY = 0.60f,
                heightMultiplier = 1.00f,
                clothingColorHex = 0xFF0F766EL,
                rimLightHex = 0xFF22D39AL
            )
        )
        commitChange { it.copy(actors = baseActors) }
        _selectedActorId.value = baseActors[1].id
        _statusBanner.value = "3-Person scene ready — adjust any person's height independently"
    }

    fun runAiWorkflowSample(kind: AiWorkflowKind, promptInput: String) {
        viewModelScope.launch {
            val response = aiEraserRepository.runAiWorkflowSample(kind, promptInput)
            _aiWorkflowSample.value = response
            _statusBanner.value = response.firebaseNotice
        }
    }

    fun updateActor(updated: ActorLayerConfig) {
        commitChange { p ->
            p.copy(actors = p.actors.map { if (it.id == updated.id) updated else it })
        }
    }

    fun updateActorPosition(id: String, x: Float, y: Float) {
        val act = _project.value.actors.firstOrNull { it.id == id } ?: return
        commitChange(recordUndo = false) { p ->
            p.copy(actors = p.actors.map { if (it.id == id) act.copy(posX = x, posY = y) else it })
        }
    }

    fun attachActorMedia(actorId: String, uri: Uri) {
        viewModelScope.launch {
            val stableUri = GoogleMediaImporter.cacheImageUriLocally(getApplication(), uri, "actor")
            val act = _project.value.actors.firstOrNull { it.id == actorId } ?: return@launch
            updateActor(act.copy(mediaUri = stableUri.toString()))
            _statusBanner.value = "Actor photo/footage attached to ${act.name}"
        }
    }

    fun attachFacePhoto(actorId: String, uri: Uri) {
        viewModelScope.launch {
            val stableUri = GoogleMediaImporter.cacheImageUriLocally(getApplication(), uri, "face")
            val act = _project.value.actors.firstOrNull { it.id == actorId } ?: return@launch
            updateActor(act.copy(faceSourceUri = stableUri.toString(), faceSwapEnabled = true))
            _statusBanner.value = "Face source aligned on ${act.name}"
        }
    }

    fun selectBackground(bgId: String) {
        commitChange { p -> p.copy(activeBackgroundId = bgId, customBackgroundUri = null) }
    }

    fun setCustomBackgroundPhoto(uri: Uri) {
        viewModelScope.launch {
            val stableUri = GoogleMediaImporter.cacheImageUriLocally(getApplication(), uri, "bg")
            commitChange { p -> p.copy(customBackgroundUri = stableUri.toString()) }
            _statusBanner.value = "Background photo applied"
        }
    }

    fun updateThreeDScene(scene: ThreeDSceneState) {
        commitChange { p -> p.copy(threeDScene = scene) }
    }

    fun updateColorGrading(grade: ColorGradingState) {
        commitChange { p -> p.copy(colorGrading = grade) }
    }

    fun selectAnimProperty(prop: KeyframeProperty) {
        _selectedAnimProperty.value = prop
    }

    fun selectAnimCurve(curve: InterpolationCurve) {
        _selectedAnimCurve.value = curve
    }

    fun stampKeyframe(property: KeyframeProperty, value: Float, curve: InterpolationCurve) {
        val timeMs = _project.value.playheadMs
        val kf = KeyframePoint(
            id = "kf_${System.currentTimeMillis()}",
            property = property,
            timeMs = timeMs,
            value = value,
            curve = curve
        )
        val selActor = _project.value.actors.firstOrNull { it.id == _selectedActorId.value }
        val selClip = _project.value.clips.firstOrNull { it.id == _selectedClipId.value }

        if ((_activeWorkspace.value == WorkspaceTab.ACTORS || _activeWorkspace.value == WorkspaceTab.HEIGHT) && selActor != null) {
            val cleaned = selActor.keyframes.filterNot { it.property == property && kotlin.math.abs(it.timeMs - timeMs) < 60L }
            updateActor(selActor.copy(keyframes = cleaned + kf))
        } else if (selClip != null) {
            val cleaned = selClip.keyframes.filterNot { it.property == property && kotlin.math.abs(it.timeMs - timeMs) < 60L }
            updateClip(selClip.copy(keyframes = cleaned + kf))
        }
        _statusBanner.value = "Keyframe stamped: ${property.label} = %.2f".format(value)
    }

    fun clearKeyframesForProperty(property: KeyframeProperty) {
        val selClip = _project.value.clips.firstOrNull { it.id == _selectedClipId.value } ?: return
        updateClip(selClip.copy(keyframes = selClip.keyframes.filterNot { it.property == property }))
    }

    fun updateAudioTrack(updated: AudioTrackConfig) {
        commitChange { p ->
            p.copy(audioTracks = p.audioTracks.map { if (it.id == updated.id) updated else it })
        }
    }

    fun toggleVoiceRecording() {
        if (voiceRecorder.isRecording.value) {
            voiceRecorder.stopRecording()
        } else {
            voiceRecorder.startRecording(
                scope = viewModelScope,
                onCompleted = { path, waveform ->
                    val newTrack = AudioTrackConfig(
                        id = "vo_${System.currentTimeMillis()}",
                        name = "Voiceover Take ${_project.value.audioTracks.size + 1}",
                        role = AudioRole.VOICEOVER,
                        filePath = path,
                        waveformSamples = waveform
                    )
                    commitChange { p -> p.copy(audioTracks = p.audioTracks + newTrack) }
                    _statusBanner.value = "Voiceover saved to Audio Bus"
                },
                onError = { err -> _statusBanner.value = err }
            )
        }
    }

    fun importAudioFile(uri: Uri) {
        val newTrack = AudioTrackConfig(
            id = "aud_${System.currentTimeMillis()}",
            name = "Imported Score / SFX",
            role = AudioRole.MUSIC,
            filePath = uri.toString(),
            waveformSamples = listOf(0.3f, 0.7f, 0.9f, 0.5f, 0.8f, 0.6f, 0.85f, 0.4f, 0.75f, 0.6f, 0.5f, 0.8f)
        )
        commitChange { p -> p.copy(audioTracks = p.audioTracks + newTrack) }
        _statusBanner.value = "Audio file imported to mixer"
    }

    fun addStoryboardCard() {
        val nextNum = _project.value.storyboards.size + 1
        val card = StoryboardCard(
            id = "sb_${System.currentTimeMillis()}",
            sceneNumber = nextNum,
            title = "Hero Clash Beat $nextNum",
            shotType = "Medium Tracking",
            durationSec = 4,
            scriptNotes = "Hero raises arcane shield as shockwave clears the floor.",
            vfxNote = "D17 Magic Shield + D25 Shockwave",
            markerTimeMs = _project.value.playheadMs
        )
        commitChange { p -> p.copy(storyboards = p.storyboards + card) }
    }

    fun applyCatalogFeature(feature: StudioFeature, p1: Float, p2: Float) {
        viewModelScope.launch { prefsRepository.recordRecentTool(feature.id) }
        when (feature.actionType) {
            ToolActionType.MAGIC_PARTICLE -> {
                val kind = feature.targetMagicKind ?: MagicEffectKind.ENERGY_BEAM
                val id = "fx_${System.currentTimeMillis()}"
                val fx = MagicEffectInstance(
                    id = id,
                    departmentId = feature.departmentId,
                    featureId = feature.id,
                    name = feature.name.substringBefore(" —"),
                    kind = kind,
                    startMs = _project.value.playheadMs.coerceAtMost((_project.value.totalDurationMs - 3000L).coerceAtLeast(0L)),
                    durationMs = 5000L,
                    intensity = p1.coerceIn(0.2f, 1.4f),
                    radius = (p2 / 100f).coerceIn(0.15f, 0.55f),
                    primaryColorHex = feature.accentColorHex
                )
                commitChange { p ->
                    p.copy(
                        magicEffects = p.magicEffects + fx,
                        appliedToolHistory = (listOf("${feature.id}: ${feature.name}") + p.appliedToolHistory).take(20)
                    )
                }
                _selectedEffectId.value = id
                _activeWorkspace.value = WorkspaceTab.MAGIC
            }
            ToolActionType.ACTOR_COMP -> {
                val act = _project.value.actors.firstOrNull { it.id == _selectedActorId.value } ?: _project.value.actors.firstOrNull()
                if (act != null) {
                    val updated = when (feature.departmentId) {
                        33, 34 -> act.copy(cloneCount = p1.toInt().coerceIn(3, 12), cloneOcclusionMaskEnabled = true)
                        35, 36 -> act.copy(heightMultiplier = p1.coerceIn(0.6f, 1.75f), widthMultiplier = p2.coerceIn(0.7f, 1.4f))
                        28, 29 -> act.copy(likenessConsentConfirmed = true, faceSwapEnabled = true, faceScale = p1.coerceIn(0.18f, 0.55f))
                        else -> act.copy(scale = p1.coerceIn(0.5f, 1.8f), rimIntensity = p2.coerceIn(0.1f, 1f))
                    }
                    updateActor(updated)
                }
                _activeWorkspace.value = if (feature.departmentId in listOf(35, 36)) WorkspaceTab.HEIGHT else WorkspaceTab.ACTORS
            }
            ToolActionType.CHROMA_KEY -> {
                _project.value.clips.firstOrNull { it.id == _selectedClipId.value }?.let { clip ->
                    updateClip(clip.copy(chromaKeyEnabled = true, chromaTolerance = p1.coerceIn(0.1f, 0.85f)))
                }
                _activeWorkspace.value = WorkspaceTab.VFX
            }
            ToolActionType.MASK_ROTO -> {
                _project.value.clips.firstOrNull { it.id == _selectedClipId.value }?.let { clip ->
                    updateClip(clip.copy(maskType = MaskShapeType.OVAL, maskRadiusX = p1.coerceIn(0.15f, 0.7f), maskRadiusY = p2.coerceIn(0.15f, 0.7f)))
                }
                _activeWorkspace.value = WorkspaceTab.VFX
            }
            ToolActionType.BACKGROUND_SET -> {
                val presets = BackgroundLibrary.presets
                val chosen = presets[(feature.departmentId + feature.featureIndex) % presets.size]
                selectBackground(chosen.id)
                _activeWorkspace.value = WorkspaceTab.BACKGROUNDS
            }
            ToolActionType.THREE_D_RIG -> {
                val td = _project.value.threeDScene
                updateThreeDScene(
                    td.copy(
                        dollyZoom = p2.coerceIn(0.7f, 1.8f),
                        volumetricGodRays = p1.coerceIn(0.1f, 0.9f),
                        titleEnabled = feature.departmentId == 60 || td.titleEnabled
                    )
                )
                _activeWorkspace.value = WorkspaceTab.THREE_D
            }
            ToolActionType.COLOR_GRADE -> {
                val cg = _project.value.colorGrading
                updateColorGrading(
                    cg.copy(
                        lutName = feature.name.substringBefore(" —"),
                        contrast = p1.coerceIn(0.75f, 1.55f),
                        saturation = p1.coerceIn(0.2f, 1.6f)
                    )
                )
                _activeWorkspace.value = WorkspaceTab.COLOUR
            }
            ToolActionType.AUDIO_DSP -> {
                _project.value.audioTracks.firstOrNull()?.let { tr ->
                    updateAudioTrack(tr.copy(volume = p1.coerceIn(0.2f, 1.4f)))
                }
                _activeWorkspace.value = WorkspaceTab.AUDIO
            }
            ToolActionType.KEYFRAME_CURVE -> {
                stampKeyframe(_selectedAnimProperty.value, p1.coerceIn(0.1f, 1.5f), _selectedAnimCurve.value)
                _activeWorkspace.value = WorkspaceTab.ANIMATION
            }
            ToolActionType.TIMELINE_OP, ToolActionType.CLIP_TRANSFORM -> {
                _project.value.clips.firstOrNull { it.id == _selectedClipId.value }?.let { clip ->
                    if (feature.departmentId == 75 || feature.departmentId == 76) {
                        updateClip(clip.copy(speed = p1.coerceIn(0.15f, 3.5f)))
                    } else if (feature.departmentId == 77) {
                        updateClip(clip.copy(stabilized = true, stabilizationStrength = p1.coerceIn(0.2f, 1f)))
                    } else {
                        updateClip(clip.copy(activeFeatureTag = feature.id))
                    }
                }
                _activeWorkspace.value = WorkspaceTab.EDIT
            }
            ToolActionType.STORYBOARD_META -> {
                addStoryboardCard()
                _activeWorkspace.value = WorkspaceTab.EDIT
            }
            ToolActionType.EXPORT_PIPELINE -> {
                _activeWorkspace.value = WorkspaceTab.EXPORT
            }
        }
        _statusBanner.value = "Applied ${feature.id}: ${feature.name}"
    }

    fun startMp4Export(width: Int, height: Int, fps: Int, bitrateMbps: Int) {
        if (_isExporting.value) return
        pausePlayback()
        _isExporting.value = true
        _exportProgress.value = 0f
        _exportMessage.value = null
        viewModelScope.launch {
            val result = VideoExportEngine.exportMp4(
                context = getApplication(),
                project = _project.value,
                targetWidth = width,
                targetHeight = height,
                fps = fps,
                bitrateMbps = bitrateMbps,
                onProgress = { _exportProgress.value = it }
            )
            _isExporting.value = false
            _exportMessage.value = result.fold(
                onSuccess = { meta ->
                    repository.recordExport(
                        ExportRecordEntity(
                            id = "exp_${System.currentTimeMillis()}",
                            fileName = meta.fileName,
                            displayPath = meta.displayPath,
                            shareUriString = meta.shareUriString,
                            mimeType = meta.mimeType,
                            width = meta.width,
                            height = meta.height,
                            sizeBytes = meta.sizeBytes,
                            createdAtMs = System.currentTimeMillis()
                        )
                    )
                    "Rendered MP4 saved to: ${meta.displayPath}"
                },
                onFailure = { err -> "Export failed: ${err.message}" }
            )
        }
    }

    fun exportStillPng() {
        if (_isExporting.value) return
        viewModelScope.launch {
            val result = VideoExportEngine.exportStillPng(getApplication(), _project.value)
            _exportMessage.value = result.fold(
                onSuccess = { meta ->
                    repository.recordExport(
                        ExportRecordEntity(
                            id = "exp_${System.currentTimeMillis()}",
                            fileName = meta.fileName,
                            displayPath = meta.displayPath,
                            shareUriString = meta.shareUriString,
                            mimeType = meta.mimeType,
                            width = meta.width,
                            height = meta.height,
                            sizeBytes = meta.sizeBytes,
                            createdAtMs = System.currentTimeMillis()
                        )
                    )
                    "Saved PNG frame to: ${meta.displayPath}"
                },
                onFailure = { err -> "PNG export failed: ${err.message}" }
            )
        }
    }

    fun shareExportedAsset(record: ExportRecordEntity) {
        val ok = VideoExportEngine.launchShareOrOpenExport(
            getApplication(),
            record.shareUriString,
            record.mimeType
        )
        if (!ok) {
            _statusBanner.value = "Saved at ${record.displayPath}"
        }
    }

    fun deleteExportedAsset(id: String) {
        viewModelScope.launch { repository.deleteExport(id) }
    }

    fun saveProjectCheckpoint() {
        viewModelScope.launch {
            repository.saveProject(_project.value)
            _statusBanner.value = "Project saved to offline vault"
        }
    }

    fun loadProjectEntity(entity: ProjectEntity) {
        runCatching { ProjectJsonSerializer.fromJson(entity.jsonPayload) }.onSuccess { loaded ->
            commitChange { loaded }
            _selectedClipId.value = loaded.clips.firstOrNull()?.id
            _selectedActorId.value = loaded.actors.firstOrNull()?.id
            _selectedEffectId.value = loaded.magicEffects.firstOrNull()?.id
            _statusBanner.value = "Loaded ${loaded.name}"
        }
    }

    fun runAiEraser(mode: AiEraserMode, targetObject: String) {
        if (_aiEraserState.value is AiEraserUiState.Loading) return
        _aiEraserState.value = AiEraserUiState.Loading(mode)

        val proj = _project.value
        val activeClipUri = proj.clips.firstOrNull { it.id == _selectedClipId.value }?.mediaUri
            ?: proj.clips.firstOrNull { it.mediaUri != null }?.mediaUri
        val activeActorUri = proj.actors.firstOrNull { it.id == _selectedActorId.value }?.mediaUri
            ?: proj.actors.firstOrNull { it.mediaUri != null }?.mediaUri
        val sourceUri = activeClipUri ?: activeActorUri ?: proj.customBackgroundUri

        viewModelScope.launch {
            when (val res = aiEraserRepository.eraseWithAi(getApplication(), sourceUri, mode, targetObject)) {
                is AiEraserResult.PlaceholderSample -> {
                    _aiEraserState.value = AiEraserUiState.PlaceholderSample(
                        mode = mode,
                        targetDescription = res.targetDescription,
                        sampleSummary = res.sampleSummary,
                        firebaseNotice = res.firebaseNotice,
                        previewBitmap = res.previewBitmap
                    )
                    _statusBanner.value = res.firebaseNotice
                }
                is AiEraserResult.Success -> {
                    _aiEraserState.value = AiEraserUiState.Success(mode, res.outputUri, res.summary)
                    if (mode == AiEraserMode.ERASE_MAN_BACKGROUND) {
                        setCustomBackgroundPhoto(res.outputUri)
                    } else {
                        importMediaClip(res.outputUri, isVideo = false)
                    }
                }
                is AiEraserResult.Error -> {
                    _aiEraserState.value = AiEraserUiState.Error(res.message)
                }
            }
        }
    }

    fun deleteProjectEntity(id: String) {
        viewModelScope.launch { repository.deleteProject(id) }
    }

    private fun createInitialProject(): StudioProject {
        return StudioProject(
            clips = listOf(
                TimelineClip(
                    id = "clip_hero_plate",
                    trackType = TrackType.VIDEO,
                    title = "Master Scene Plate",
                    startMs = 0L,
                    durationMs = 12000L
                )
            ),
            actors = listOf(
                ActorLayerConfig(
                    id = "actor_hero_1",
                    name = "Lead Hero",
                    personSlotLabel = "Person 1",
                    startMs = 0L,
                    durationMs = 12000L,
                    posX = 0.42f,
                    posY = 0.62f,
                    heightMultiplier = 1.12f,
                    cloneCount = 1
                )
            ),
            magicEffects = listOf(
                MagicEffectInstance(
                    id = "fx_portal_1",
                    departmentId = 73,
                    featureId = "D73_F001",
                    name = "Sorcerer Spark Portal",
                    kind = MagicEffectKind.MAGIC_PORTAL,
                    startMs = 0L,
                    durationMs = 12000L,
                    originX = 0.70f,
                    originY = 0.45f,
                    radius = 0.28f,
                    primaryColorHex = 0xFFF5B82E,
                    secondaryColorHex = 0xFF9D4EDD
                )
            ),
            audioTracks = listOf(
                AudioTrackConfig(id = "au_dlg", name = "Dialogue Bus", role = AudioRole.DIALOGUE),
                AudioTrackConfig(id = "au_sfx", name = "Magic & Foley SFX", role = AudioRole.SFX),
                AudioTrackConfig(id = "au_bgm", name = "Epic Orchestral Score", role = AudioRole.MUSIC, duckingEnabled = true)
            ),
            storyboards = listOf(
                StoryboardCard(
                    id = "sb_1",
                    sceneNumber = 1,
                    title = "Throne Hall Portal Arrival",
                    shotType = "Wide Anamorphic",
                    durationSec = 6,
                    scriptNotes = "Arcane portal opens beside the marble pillars as hero steps forward.",
                    vfxNote = "D73 Spark Portal + D55 Golden God Rays",
                    markerTimeMs = 1200L
                )
            )
        )
    }
}
