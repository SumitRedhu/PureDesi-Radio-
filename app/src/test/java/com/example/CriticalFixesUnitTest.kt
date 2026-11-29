package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AlarmManagerHelper
import com.example.audio.StreamRecorder
import com.example.data.model.Station
import com.example.data.remote.RadioBrowserApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CriticalFixesUnitTest {

    @Test
    fun streamRecorder_detectsHlsPlaylistsAndAllowsDirectStreams() {
        assertTrue(StreamRecorder.isHlsStream("https://air.pc.cdn.bitgravity.com/air/live/pbaudio001/playlist.m3u8"))
        assertTrue(StreamRecorder.isHlsStream("https://example.com/live/stream.M3U8?token=abc"))
        assertTrue(StreamRecorder.isHlsStream("http://example.com/radio/listen.m3u"))
        assertFalse(StreamRecorder.isHlsStream("https://stream.zeno.fm/8ty8szwpwfeuv"))
        assertFalse(StreamRecorder.isHlsStream("https://azuracast.vibesounds.in:8010/radio.mp3"))
    }

    @Test
    fun streamRecorder_rejectsHlsStreamWithExpectedErrorMessage() {
        val hlsStation = Station(
            id = "test_hls",
            name = "AIR Test HLS",
            streamUrl = "https://air.pc.cdn.bitgravity.com/air/live/pbaudio001/playlist.m3u8",
            language = "Hindi",
            category = "All India Radio",
            frequency = "Live",
            description = "HLS test"
        )
        var capturedError: String? = null
        var started = false

        StreamRecorder.startRecording(
            station = hlsStation,
            onSuccess = { started = true },
            onError = { capturedError = it }
        )

        assertFalse("HLS recording must not start", started)
        assertEquals("Recording is not supported for HLS streams", capturedError)
    }

    @Test
    fun alarmManagerHelper_persistsFullStationAndReschedulesAfterReboot() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val station = Station(
            id = "sunrise_radio_uk",
            name = "Sunrise Radio London",
            streamUrl = "https://direct.sharp-stream.com/sunriseradio.mp3",
            language = "Hindi",
            category = "Regional",
            frequency = "96.6 FM",
            description = "London diaspora station"
        )

        AlarmManagerHelper.setAlarm(context, 7, 15, station)
        val afterSet = AlarmManagerHelper.alarmState.value
        assertTrue(afterSet.isEnabled)
        assertEquals(7, afterSet.hour)
        assertEquals(15, afterSet.minute)
        assertEquals(station.id, afterSet.stationId)
        assertEquals(station.streamUrl, afterSet.streamUrl)

        val restored = AlarmManagerHelper.rescheduleAfterReboot(context)
        assertTrue("Saved enabled alarm should reschedule after reboot", restored)

        AlarmManagerHelper.cancelAlarm(context)
        assertFalse(AlarmManagerHelper.alarmState.value.isEnabled)
        assertFalse("Cancelled alarm should not reschedule after reboot", AlarmManagerHelper.rescheduleAfterReboot(context))
    }

    @Test
    fun radioBrowserApi_usesUnknownAndGlobalFallbacksWhenMetadataBlank() {
        val sampleJson = """
            [
              {
                "stationuuid": "abc-123",
                "name": "Community Stream",
                "url_resolved": "http://community.example.org:8000/stream.mp3",
                "bitrate": 128,
                "codec": "MP3",
                "state": "",
                "country": "",
                "language": "",
                "tags": ""
              }
            ]
        """.trimIndent()

        val stations = RadioBrowserApi.parseStationsJson(sampleJson)
        assertEquals(1, stations.size)
        val parsed = stations.first()
        assertEquals("Unknown", parsed.language)
        assertEquals("Global", parsed.country)
        assertEquals("Global", parsed.stateOrRegion)
    }

    @Test
    fun radioPlaybackService_callsStartForegroundAndRegistersMediaSessionOnPlayIntent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val playIntent = android.content.Intent(context, com.example.service.RadioPlaybackService::class.java).apply {
            action = com.example.service.RadioPlaybackService.ACTION_PLAY_STATION
            putExtra(com.example.service.RadioPlaybackService.EXTRA_STATION_ID, "hits_of_bollywood")
            putExtra(com.example.service.RadioPlaybackService.EXTRA_STATION_NAME, "Hits of Bollywood")
            putExtra(com.example.service.RadioPlaybackService.EXTRA_STREAM_URL, "https://stream.zeno.fm/8ty8szwpwfeuv")
            putExtra(com.example.service.RadioPlaybackService.EXTRA_LANGUAGE, "Hindi")
            putExtra(com.example.service.RadioPlaybackService.EXTRA_CATEGORY, "Bollywood")
            putExtra(com.example.service.RadioPlaybackService.EXTRA_FREQUENCY, "128k")
            putExtra(com.example.service.RadioPlaybackService.EXTRA_DESCRIPTION, "Test stream")
        }

        val controller = org.robolectric.Robolectric.buildService(
            com.example.service.RadioPlaybackService::class.java,
            playIntent
        )
        val service = controller.create().startCommand(0, 0).get()
        val shadowService = org.robolectric.Shadows.shadowOf(service)

        assertTrue(
            "RadioPlaybackService must call startForeground synchronously on ACTION_PLAY_STATION",
            shadowService.lastForegroundNotification != null
        )
        assertEquals(
            com.example.service.RadioPlaybackService.NOTIFICATION_ID,
            shadowService.lastForegroundNotificationId
        )
        assertTrue(
            "MediaSessionService must register its MediaSession via addSession()",
            service.sessions.isNotEmpty()
        )

        controller.destroy()
    }
}
