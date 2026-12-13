package com.iplayer.tv.player

import androidx.media3.common.C
import org.junit.Assert.*
import org.junit.Test

class DecoderFallbackTest {
    private val item = NowPlaying("test", "Film", false, "1")

    @Test fun `only the failed playback uses compatible audio and it can only switch once`() {
        val retry = item.withDecoderFallback(C.TRACK_TYPE_AUDIO, manualAudio = false, uhdOrHdr = true)!!
        assertTrue(retry.audioFallback)
        assertFalse(item.audioFallback)
        assertFalse(NowPlaying("other", "TV", true, "1").audioFallback)
        assertNull(retry.withDecoderFallback(C.TRACK_TYPE_AUDIO, manualAudio = false, uhdOrHdr = false))
    }

    @Test fun `manual compatibility cannot fall back to itself`() {
        assertNull(item.withDecoderFallback(C.TRACK_TYPE_AUDIO, manualAudio = true, uhdOrHdr = false))
    }

    @Test fun `video errors never enable compatible audio or lose a previous audio fallback`() {
        val video = item.withDecoderFallback(C.TRACK_TYPE_VIDEO, false, false)!!
        assertTrue(video.softwareVideo)
        assertFalse(video.audioFallback)
        assertNull(item.withDecoderFallback(C.TRACK_TYPE_VIDEO, false, true))
        val audio = item.withDecoderFallback(C.TRACK_TYPE_AUDIO, false, false)!!
        assertTrue(audio.withDecoderFallback(C.TRACK_TYPE_VIDEO, false, false)!!.audioFallback)
    }
}
