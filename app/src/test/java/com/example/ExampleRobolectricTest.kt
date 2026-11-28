package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.DefaultStations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Pure Desi Radio", appName)
  }

  @Test
  fun `default stations are populated`() {
    assertTrue("Should have 40+ curated Indian radio stations", DefaultStations.STATIONS.size >= 40)
    val airVividh = DefaultStations.STATIONS.find { it.id == "air_vividh_bharati" }
    assertEquals("AIR Vividh Bharati", airVividh?.name)
    assertTrue("Should contain multiple regional languages", DefaultStations.LANGUAGES.contains("Punjabi"))
  }

  @Test
  fun `equalizer tone controls adjust frequency bands`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.audio.EqualizerManager.init(context)
    
    // Set bass level
    com.example.audio.EqualizerManager.setBassLevel(450)
    val stateAfterBass = com.example.audio.EqualizerManager.equalizerState.value
    assertEquals(450.toShort(), stateAfterBass.bandLevels[0])
    assertEquals(com.example.audio.EqualizerPreset.CUSTOM, stateAfterBass.currentPreset)

    // Set mid level
    com.example.audio.EqualizerManager.setMidLevel(200)
    val stateAfterMid = com.example.audio.EqualizerManager.equalizerState.value
    assertEquals(200.toShort(), stateAfterMid.bandLevels[2])

    // Set treble level
    com.example.audio.EqualizerManager.setTrebleLevel(-300)
    val stateAfterTreble = com.example.audio.EqualizerManager.equalizerState.value
    assertEquals((-300).toShort(), stateAfterTreble.bandLevels[4])

    // Preset selection
    com.example.audio.EqualizerManager.setPreset(com.example.audio.EqualizerPreset.FLAT)
    val stateFlat = com.example.audio.EqualizerManager.equalizerState.value
    assertEquals(com.example.audio.EqualizerPreset.FLAT, stateFlat.currentPreset)
    assertTrue("All bands flat", stateFlat.bandLevels.all { it == 0.toShort() })
  }
}
