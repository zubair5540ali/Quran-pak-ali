package com.example.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Reciter
import com.example.data.model.Surah
import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class QuranAudioPlayer(
    private val onListeningMinuteTick: () -> Unit,
    private val onTrackCompleted: (Surah, Reciter) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var isInErrorState = false
    private var lastHighQuality = false
    private var progressJob: Job? = null
    private var secondsAccumulated = 0

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun seedLastTrack(surah: Surah, reciter: Reciter) {
        if (_state.value.currentSurah == null) {
            _state.update {
                it.copy(
                    currentSurah = surah,
                    currentReciter = reciter,
                    isMiniPlayerVisible = true
                )
            }
        }
    }

    fun playSurah(surah: Surah, reciter: Reciter, highQuality: Boolean = lastHighQuality) {
        val current = _state.value
        if (current.currentSurah?.number == surah.number &&
            current.currentReciter?.id == reciter.id &&
            highQuality == lastHighQuality &&
            mediaPlayer != null &&
            !isInErrorState
        ) {
            // If still preparing/buffering, ignore repeat tap instead of calling start() in state 4
            if (isPrepared) {
                togglePlayPause()
            }
            return
        }

        lastHighQuality = highQuality
        releasePlayer()
        if (!AppSecurityGuard.isValidSurahNumber(surah.number)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
            return
        }
        val padded = String.format(Locale.US, "%03d", surah.number)
        val primaryUrl = if (reciter.audioBaseUrl.contains("cdn.islamic.network")) {
            val bitrate = if (highQuality) "128" else "64"
            "https://cdn.islamic.network/quran/audio-surah/$bitrate/${reciter.editionId}/${surah.number}.mp3"
        } else {
            "${reciter.audioBaseUrl}$padded.mp3"
        }
        if (!AppSecurityGuard.isTrustedHttpsUrl(primaryUrl, AppSecurityGuard.TRUSTED_AUDIO_HOSTS)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.UNTRUSTED_URL_BLOCKED)
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "Audio source blocked by security policy."
                )
            }
            return
        }

        _state.update {
            it.copy(
                currentSurah = surah,
                currentReciter = reciter,
                isPlaying = false,
                isBuffering = true,
                isMiniPlayerVisible = true,
                currentPositionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }

        try {
            val mp = MediaPlayer()
            mediaPlayer = mp
            isPrepared = false
            isInErrorState = false

            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setDataSource(primaryUrl)
            mp.setOnPreparedListener { player ->
                if (player !== mediaPlayer) return@setOnPreparedListener
                isPrepared = true
                try {
                    player.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = player.duration.toLong().coerceAtLeast(0L),
                            errorMessage = null
                        )
                    }
                    startProgressTracker()
                } catch (_: IllegalStateException) {
                    isInErrorState = true
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "Unable to start playback."
                        )
                    }
                }
            }
            mp.setOnCompletionListener { player ->
                if (player !== mediaPlayer || !isPrepared) return@setOnCompletionListener
                val repeat = _state.value.repeatEnabled
                if (repeat) {
                    seekTo(0L)
                    try {
                        player.start()
                    } catch (_: IllegalStateException) {
                    }
                } else {
                    _state.update { s ->
                        s.copy(isPlaying = false, currentPositionMs = s.durationMs)
                    }
                    stopProgressTracker()
                    val s = _state.value.currentSurah
                    val r = _state.value.currentReciter
                    if (s != null && r != null) onTrackCompleted(s, r)
                }
            }
            mp.setOnErrorListener { player, _, _ ->
                if (player !== mediaPlayer) return@setOnErrorListener true
                isPrepared = false
                isInErrorState = true
                stopProgressTracker()
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Unable to stream right now. Check connection and try again."
                    )
                }
                true
            }
            mp.prepareAsync()
        } catch (_: Exception) {
            releasePlayer()
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "Stream unavailable offline."
                )
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        val current = _state.value
        if (player == null || isInErrorState) {
            val surah = current.currentSurah
            val reciter = current.currentReciter
            if (surah != null && reciter != null) {
                playSurah(surah, reciter, lastHighQuality)
            }
            return
        }
        if (!isPrepared) {
            // Still buffering via prepareAsync(); avoid invalid native calls
            return
        }
        try {
            if (player.isPlaying) {
                player.pause()
                stopProgressTracker()
                _state.update { it.copy(isPlaying = false) }
            } else {
                player.start()
                startProgressTracker()
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
            }
        } catch (_: IllegalStateException) {
            val surah = current.currentSurah
            val reciter = current.currentReciter
            if (surah != null && reciter != null) {
                releasePlayer()
                playSurah(surah, reciter, lastHighQuality)
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        if (!isPrepared || isInErrorState) return
        try {
            player.seekTo(positionMs.toInt().coerceAtLeast(0))
            _state.update { it.copy(currentPositionMs = positionMs.coerceAtLeast(0L)) }
        } catch (_: IllegalStateException) {
        }
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatEnabled = !it.repeatEnabled) }
    }

    fun dismissMiniPlayer() {
        releasePlayer()
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                isMiniPlayerVisible = false,
                currentPositionMs = 0L,
                errorMessage = null
            )
        }
    }

    fun releasePlayer() {
        stopProgressTracker()
        val player = mediaPlayer
        val wasPrepared = isPrepared && !isInErrorState
        mediaPlayer = null
        isPrepared = false
        isInErrorState = false

        if (player == null) return

        // Detach listeners first so async callbacks cannot fire against a torn-down instance
        try {
            player.setOnPreparedListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
        } catch (_: Exception) {
        }

        // Only call stop() when prepared; calling stop() in PREPARING (state 4) logs error (-38, 0)
        if (wasPrepared) {
            try {
                player.stop()
            } catch (_: Exception) {
            }
        }
        try {
            player.reset()
        } catch (_: Exception) {
        }
        try {
            player.release()
        } catch (_: Exception) {
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                delay(1000L)
                val player = mediaPlayer ?: break
                if (!isPrepared || isInErrorState) break
                try {
                    if (player.isPlaying) {
                        _state.update {
                            it.copy(
                                currentPositionMs = player.currentPosition.toLong(),
                                durationMs = player.duration.toLong().coerceAtLeast(it.durationMs)
                            )
                        }
                        secondsAccumulated += 1
                        if (secondsAccumulated >= 60) {
                            secondsAccumulated = 0
                            onListeningMinuteTick()
                        }
                    }
                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
