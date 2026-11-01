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
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Tarang", appName)
  }

  @Test
  fun `default stations are populated`() {
    assertTrue("Should have curated Indian radio stations", DefaultStations.STATIONS.isNotEmpty())
    val airVividh = DefaultStations.STATIONS.find { it.id == "air_vividh_bharati" }
    assertEquals("AIR Vividh Bharati", airVividh?.name)
  }
}
