package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PC Remote & Screen Control", appName)
  }

  @Test
  fun `preferences manager persists and restores pc settings`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = PreferencesManager(context)
    val custom =
      PcSettings(
        macAddress = "112233445566",
        localIp = "192.168.1.50",
        port = 8080,
        broadcastIp = "192.168.1.255",
        shutdownUrl = "http://192.168.1.50:8080/shutdown",
        screenStreamUrl = "http://192.168.1.50:8080/screen",
        webPanelUrl = "http://192.168.1.50:8080",
        shutdownMethod = HttpRequestMethod.GET,
      )
    manager.saveSettings(custom)

    val reloaded = PreferencesManager(context).getCurrentSettings()
    assertEquals("11:22:33:44:55:66", reloaded.macAddress)
    assertEquals("192.168.1.50", reloaded.localIp)
    assertEquals(8080, reloaded.port)
    assertEquals(HttpRequestMethod.GET, reloaded.shutdownMethod)
  }

  @Test
  fun `wol helper formats mac and builds 102 byte magic packet`() {
    assertEquals("AA:BB:CC:DD:EE:FF", WolHelper.formatMacAddress("aabb-ccdd-eeff"))
    assertTrue(WolHelper.isValidMacAddress("AA:BB:CC:DD:EE:FF"))
    assertFalse(WolHelper.isValidMacAddress("AA:BB:CC"))
    assertTrue(WolHelper.isValidIpv4("192.168.1.255"))
    assertFalse(WolHelper.isValidIpv4("999.168.1.1"))

    val packet = WolHelper.buildMagicPacket("AA:BB:CC:DD:EE:FF")
    assertEquals(102, packet.size)
    for (i in 0 until 6) {
      assertEquals(0xFF.toByte(), packet[i])
    }
    assertEquals(0xAA.toByte(), packet[6])
    assertEquals(0xFF.toByte(), packet[11])
    assertEquals(0xAA.toByte(), packet[96])
    assertEquals(0xFF.toByte(), packet[101])
  }
}
