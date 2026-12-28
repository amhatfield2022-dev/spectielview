package com.spectrix.spectielview.livekit

import android.content.Context
import io.livekit.android.LiveKit
import io.livekit.android.room.Room

/**
 * Thin holder for the LiveKit Android SDK (Apache-2.0).
 *
 * M1 skeleton state: the SDK is linked and a Room can be created, but no
 * connection is attempted anywhere in the skeleton — every screen works with
 * no server configured. The real join/publish flow lands in the next step.
 */
object CallEngine {

    /** Creates (but does not connect) a LiveKit Room. Never throws. */
    fun prepareRoom(context: Context): Room? = try {
        LiveKit.create(context.applicationContext)
    } catch (t: Throwable) {
        null
    }

    fun release(room: Room?) {
        try {
            room?.disconnect()
        } catch (t: Throwable) {
            // Skeleton: releasing is best-effort only.
        }
    }
}
