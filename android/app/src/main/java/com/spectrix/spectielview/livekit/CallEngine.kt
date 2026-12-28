package com.spectrix.spectielview.livekit

import android.content.Context
import io.livekit.android.LiveKit
import io.livekit.android.events.RoomEvent
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Connection phases the call screen renders. */
enum class CallPhase { Idle, Connecting, Connected, Failed }

/**
 * One real LiveKit call session (LiveKit Android SDK 2.10.0, Apache-2.0).
 *
 * Owns a Room and a coroutine scope. [start] connects to the saved server
 * with the saved token and publishes the microphone; the outcome is exposed
 * as [phase] (+ a plain-words [failureReason] when it fails). Nothing here
 * throws to the UI: every failure lands in CallPhase.Failed with words a
 * person can act on. The URL/token come from data/SettingsStore via the
 * caller — this class never reads or stores them itself.
 */
class CallSession(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var room: Room? = null
    private var eventsJob: Job? = null
    @Volatile private var closing = false

    private val _phase = MutableStateFlow(CallPhase.Idle)
    val phase: StateFlow<CallPhase> = _phase.asStateFlow()

    private val _failureReason = MutableStateFlow<String?>(null)
    val failureReason: StateFlow<String?> = _failureReason.asStateFlow()

    private val _micEnabled = MutableStateFlow(true)
    val micEnabled: StateFlow<Boolean> = _micEnabled.asStateFlow()

    /** elapsedRealtime() at the moment the call first connected (timer base). */
    @Volatile var connectedAtMillis: Long = 0L
        private set

    fun start(url: String, token: String) {
        if (_phase.value == CallPhase.Connecting || _phase.value == CallPhase.Connected) return
        closing = false
        _failureReason.value = null
        _phase.value = CallPhase.Connecting
        scope.launch {
            try {
                val r = room ?: LiveKit.create(appContext).also { room = it }
                watchEvents(r)
                r.connect(url, token)
                r.localParticipant.setMicrophoneEnabled(true)
                _micEnabled.value = true
                if (connectedAtMillis == 0L) {
                    connectedAtMillis = android.os.SystemClock.elapsedRealtime()
                }
                _phase.value = CallPhase.Connected
            } catch (t: Throwable) {
                if (!closing) fail(plainReason(t))
            }
        }
    }

    /** Toggle the local microphone for real. No-op unless connected. */
    fun setMic(enabled: Boolean) {
        val r = room ?: return
        if (_phase.value != CallPhase.Connected) return
        scope.launch {
            try {
                r.localParticipant.setMicrophoneEnabled(enabled)
                _micEnabled.value = enabled
            } catch (t: Throwable) {
                // Keep the shown state as-is; a failed toggle must not crash the call.
            }
        }
    }

    /** Disconnect and release. Safe to call from any state, more than once. */
    fun end() {
        closing = true
        eventsJob?.cancel()
        eventsJob = null
        try {
            room?.disconnect()
        } catch (t: Throwable) {
            // Best-effort: leaving the call screen must always succeed.
        }
        room = null
        connectedAtMillis = 0L
        _phase.value = CallPhase.Idle
    }

    private fun watchEvents(r: Room) {
        eventsJob?.cancel()
        eventsJob = scope.launch {
            try {
                r.events.events.collect { event ->
                    if (closing) return@collect
                    when (event) {
                        is RoomEvent.FailedToConnect -> fail(plainReason(event.error))
                        is RoomEvent.Reconnecting -> {
                            if (_phase.value == CallPhase.Connected) {
                                _phase.value = CallPhase.Connecting
                            }
                        }
                        is RoomEvent.Reconnected, is RoomEvent.Connected -> {
                            if (connectedAtMillis == 0L) {
                                connectedAtMillis = android.os.SystemClock.elapsedRealtime()
                            }
                            _phase.value = CallPhase.Connected
                        }
                        is RoomEvent.Disconnected -> {
                            // Our own end() also lands here; `closing` filters it.
                            if (_phase.value == CallPhase.Connected ||
                                _phase.value == CallPhase.Connecting
                            ) {
                                fail("The call ended unexpectedly. You can go back and try again.")
                            }
                        }
                        else -> Unit
                    }
                }
            } catch (t: Throwable) {
                // Event collection is best-effort; connect() errors are the primary signal.
            }
        }
    }

    private fun fail(reason: String) {
        _failureReason.value = reason
        _phase.value = CallPhase.Failed
        try {
            room?.disconnect()
        } catch (t: Throwable) {
            // Already failing; nothing more to do.
        }
        room = null
    }

    private fun plainReason(t: Throwable): String {
        val msg = (t.message ?: "").lowercase()
        return when {
            "401" in msg || "unauthorized" in msg || "invalid token" in msg || "expired" in msg ->
                "The server didn't accept the access token. Paste a fresh token in Settings and try again."
            "unable to resolve host" in msg || "unknownhost" in msg || "no address associated" in msg ->
                "Couldn't reach the call server. Check the server address in Settings and your internet connection."
            "failed to connect" in msg || "websocket" in msg || "connectexception" in msg || "timeout" in msg ->
                "Couldn't connect to the call server. Check your internet connection and the server address in Settings."
            else ->
                "Couldn't connect to the call server. Check the server address and token in Settings, and your internet connection."
        }
    }
}
