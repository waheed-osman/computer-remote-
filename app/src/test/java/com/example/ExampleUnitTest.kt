package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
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
