package com.littlebridge.turn.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import com.littlebridge.turn.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Plays short UI/game sounds via SoundPool. All samples are CC0
 * (Kenney "Interface Sounds", kenney.nl) and live in res/raw.
 * Respects the user's sound preference from SettingsRepository.
 */
class SoundManager(
    context: Context,
    soundEnabled: Flow<Boolean>,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var enabled: Boolean = true

    /** True while the OS has taken audio focus or the app is backgrounded. */
    @Volatile
    private var paused: Boolean = false

    private val loaded = mutableSetOf<Int>()

    private val applicationContext = context.applicationContext

    private val soundPool: SoundPool =
        SoundPool
            .Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            ).build()

    // Transient game focus (task 1.10): our effects duck anything the user
    // is already hearing instead of playing over it, and we go silent when
    // the OS takes the focus away (phone call, voice assistant).
    private var pendingFocusRequest: AudioFocusRequest? = null

    private var tapId: Int = 0
    private var backId: Int = 0
    private var rotateId: Int = 0
    private var undoId: Int = 0
    private var winId: Int = 0
    private var failId: Int = 0
    private var toggleId: Int = 0

    // Expanded vocabulary (task 2.7): coin, door, switch, ice, bounce,
    // star, perfect — 7 new samples for richer gameplay feedback.
    private var coinId: Int = 0
    private var doorId: Int = 0
    private var switchId: Int = 0
    private var iceId: Int = 0
    private var bounceId: Int = 0
    private var starId: Int = 0
    private var perfectId: Int = 0

    private val audioManager: AudioManager =
        applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val audioFocusListener =
        AudioManager.OnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK,
                -> {
                    paused = true
                    soundPool.autoPause()
                }

                AudioManager.AUDIOFOCUS_GAIN -> {
                    paused = false
                    soundPool.autoResume()
                }

                else -> {
                    Unit
                }
            }
        }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) synchronized(loaded) { loaded += sampleId }
        }
        tapId = soundPool.load(context, R.raw.snd_tap, 1)
        backId = soundPool.load(context, R.raw.snd_back, 1)
        rotateId = soundPool.load(context, R.raw.snd_rotate, 1)
        undoId = soundPool.load(context, R.raw.snd_undo, 1)
        winId = soundPool.load(context, R.raw.snd_win, 1)
        failId = soundPool.load(context, R.raw.snd_fail, 1)
        toggleId = soundPool.load(context, R.raw.snd_toggle, 1)
        // Task 2.7 — expanded SFX vocabulary.
        coinId = soundPool.load(context, R.raw.snd_coin, 1)
        doorId = soundPool.load(context, R.raw.snd_door, 1)
        switchId = soundPool.load(context, R.raw.snd_switch, 1)
        iceId = soundPool.load(context, R.raw.snd_ice, 1)
        bounceId = soundPool.load(context, R.raw.snd_bounce, 1)
        starId = soundPool.load(context, R.raw.snd_star, 1)
        perfectId = soundPool.load(context, R.raw.snd_perfect, 1)

        soundEnabled
            .onEach { enabled = it }
            .launchIn(scope)

        requestFocus()
    }

    private fun requestFocus() {
        val request =
            AudioFocusRequest
                .Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(
                    AudioAttributes
                        .Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                ).setOnAudioFocusChangeListener(audioFocusListener)
                .build()
        pendingFocusRequest = request
        runCatching { audioManager.requestAudioFocus(request) }
    }

    /**
     * App went to the background/foreground (task 1.10): short effects are
     * auto-paused so nothing bleeds into a call, podcast, or screen-off.
     */
    fun setBackgrounded(backgrounded: Boolean) {
        if (backgrounded) {
            paused = true
            soundPool.autoPause()
        } else {
            paused = false
            soundPool.autoResume()
        }
    }

    /** Generic button press. */
    fun tap() = play(tapId, volume = 0.6f)

    /** Back navigation. */
    fun back() = play(backId, volume = 0.7f)

    /** Board rotation; counter-clockwise is pitched down. */
    fun rotate(clockwise: Boolean) = play(rotateId, volume = 0.8f, rate = if (clockwise) 1f else 0.85f)

    /**
     * Ball impact against a wall or stack (doc: "Different surfaces should
     * sound different" — stone TOK here). [panX] -1..1 positions the hit in
     * stereo space so the player can hear where it landed; [strength]
     * 0..1 scales loudness and depth with the fall distance.
     */
    fun collision(
        panX: Float = 0f,
        strength: Float = 0.4f,
    ) {
        val v = (0.35f + 0.45f * strength.coerceIn(0f, 1f))
        play(tapId, volume = v, rate = 0.62f - 0.10f * strength.coerceIn(0f, 1f), panX = panX)
    }

    /**
     * Tiny tick as a ball crosses a cell while falling (doc: "Dynamic
     * Soundscape": "The player should almost be able to hear the physics").
     */
    fun rollTick(panX: Float = 0f) = play(tapId, volume = 0.16f, rate = 1.5f, panX = panX)

    /** Ball absorbed by its target: pleasant chime at its location. */
    fun absorb(panX: Float = 0f) = play(toggleId, volume = 0.55f, rate = 1.25f, panX = panX)

    /** Undo last move. */
    fun undo() = play(undoId, volume = 0.7f)

    /** Level solved. */
    fun win() = play(winId, volume = 0.9f)

    /** Level failed. */
    fun fail() = play(failId, volume = 0.8f)

    /** Settings switch flipped on. */
    fun toggle() = play(toggleId, volume = 0.7f)

    // ── Task 2.7: expanded SFX vocabulary ──────────────────────────

    /** Coin collected (doc #6: collectibles). */
    fun coin(panX: Float = 0f) = play(coinId, volume = 0.6f, panX = panX)

    /** Door opened by a switch (doc: "Switches & Doors"). */
    fun door(panX: Float = 0f) = play(doorId, volume = 0.7f, panX = panX)

    /** Switch tile activated/deactivated. */
    fun switchActivate(panX: Float = 0f) = play(switchId, volume = 0.6f, panX = panX)

    /** Ball sliding on ice (doc: "Ice"). */
    fun iceSlide(panX: Float = 0f) = play(iceId, volume = 0.4f, panX = panX)

    /** Ball bouncing off a wall (doc #2: bounce). */
    fun bounce(
        panX: Float = 0f,
        strength: Float = 0.5f,
    ) {
        val v = (0.3f + 0.4f * strength.coerceIn(0f, 1f))
        play(bounceId, volume = v, rate = 0.9f + 0.2f * strength, panX = panX)
    }

    /** Star earned on level complete (1-3 stars). */
    fun star() = play(starId, volume = 0.7f)

    /** Perfect run — all stars + all coins + no undo. */
    fun perfect() = play(perfectId, volume = 0.85f)

    private fun play(
        soundId: Int,
        volume: Float,
        rate: Float = 1f,
        panX: Float = 0f,
    ) {
        if (!enabled || paused) return
        val isLoaded = synchronized(loaded) { soundId in loaded }
        if (soundId == 0 || !isLoaded) return
        val pan = panX.coerceIn(-1f, 1f)
        val left = volume * (0.5f - 0.5f * pan).coerceAtLeast(0.15f)
        val right = volume * (0.5f + 0.5f * pan).coerceAtLeast(0.15f)
        soundPool.play(soundId, left, right, 1, 0, rate)
    }

    /**
     * Abandon audio focus and free the pool. Called once at app teardown
     * (MainActivity.onDestroy) — task 1.10.
     */
    fun release() {
        pendingFocusRequest?.let { request ->
            runCatching { audioManager.abandonAudioFocusRequest(request) }
        }
        pendingFocusRequest = null
        soundPool.release()
    }
}
