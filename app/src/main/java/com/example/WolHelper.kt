package com.example

import android.content.Context
import android.net.wifi.WifiManager
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Result of sending a Wake-on-LAN Magic Packet over UDP.
 */
data class WolResult(
  val success: Boolean,
  val message: String,
  val portsSent: List<Int> = emptyList(),
)

/**
 * Helper object responsible for validating, formatting, building, and dispatching
 * Wake-on-LAN (WOL) Magic Packets over UDP ports 9 and 7 on a background IO dispatcher.
 */
object WolHelper {

  private const val WOL_PORT_PRIMARY = 9
  private const val WOL_PORT_SECONDARY = 7
  private const val MAGIC_PACKET_SIZE = 102
  private const val MAC_HEX_LENGTH = 12

  private val macRegex = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")
  private val ipv4Regex =
    Regex("^((25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)$")

  /**
   * Formats raw user input into uppercase colon-separated MAC notation (AA:BB:CC:DD:EE:FF).
   */
  fun formatMacAddress(rawInput: String): String {
    val hexOnly = rawInput.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(MAC_HEX_LENGTH)
    return buildString {
      hexOnly.forEachIndexed { index, ch ->
        if (index > 0 && index % 2 == 0) append(':')
        append(ch)
      }
    }
  }

  fun isValidMacAddress(macAddress: String): Boolean = macRegex.matches(macAddress.trim())

  fun isValidIpv4(ipAddress: String): Boolean = ipv4Regex.matches(ipAddress.trim())

  /**
   * Builds the standard 102-byte Magic Packet:
   * 6 bytes of 0xFF followed by 16 repetitions of the 6-byte target MAC address.
   */
  fun buildMagicPacket(macAddress: String): ByteArray {
    val cleanMac = macAddress.trim().uppercase()
    require(isValidMacAddress(cleanMac)) {
      "صيغة عنوان MAC غير صالحة. يجب أن تكون مثل AA:BB:CC:DD:EE:FF"
    }

    val macBytes =
      cleanMac.split(':').map { part -> part.toInt(16).toByte() }.toByteArray()

    val packet = ByteArray(MAGIC_PACKET_SIZE)
    for (i in 0 until 6) {
      packet[i] = 0xFF.toByte()
    }
    for (i in 6 until MAGIC_PACKET_SIZE step 6) {
      System.arraycopy(macBytes, 0, packet, i, 6)
    }
    return packet
  }

  /**
   * Sends the Magic Packet to the specified Broadcast IP across UDP ports 9 and 7.
   * Acquires a temporary WifiManager.MulticastLock when available to ensure broadcast delivery.
   */
  suspend fun sendWakeOnLan(
    context: Context,
    macAddress: String,
    broadcastIp: String,
    localIp: String = "",
  ): WolResult =
    withContext(Dispatchers.IO) {
      val trimmedMac = macAddress.trim().uppercase()
      val trimmedBroadcast = broadcastIp.trim().ifEmpty { "192.168.1.255" }
      val trimmedLocalIp = localIp.trim()

      if (!isValidMacAddress(trimmedMac)) {
        return@withContext WolResult(
          success = false,
          message = "عنوان MAC غير مكتمل أو غير صالح. يرجى ضبطه في الإعدادات (مثل AA:BB:CC:DD:EE:FF).",
        )
      }

      if (!isValidIpv4(trimmedBroadcast)) {
        return@withContext WolResult(
          success = false,
          message = "عنوان البث الشبكي (Broadcast IP) غير صالح.",
        )
      }

      val payload =
        try {
          buildMagicPacket(trimmedMac)
        } catch (e: IllegalArgumentException) {
          return@withContext WolResult(
            success = false,
            message = e.message ?: "تعذر إنشاء حزمة Wake-on-LAN.",
          )
        }

      val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
      val multicastLock =
        wifiManager?.createMulticastLock("PcRemoteWolLock")?.apply {
          setReferenceCounted(false)
        }

      var socket: DatagramSocket? = null
      val sentPorts = mutableSetOf<Int>()
      val errors = mutableListOf<String>()

      val targetIps =
        buildList {
          add(trimmedBroadcast)
          add("255.255.255.255")
          if (isValidIpv4(trimmedLocalIp)) add(trimmedLocalIp)
        }.distinct()

      try {
        try {
          multicastLock?.acquire()
        } catch (_: SecurityException) {
          // Proceed without lock if OS denies multicast lock on non-Wi-Fi interfaces
        }

        socket = DatagramSocket().apply {
          broadcast = true
          soTimeout = 3000
        }

        for (ip in targetIps) {
          val targetAddress =
            try {
              InetAddress.getByName(ip)
            } catch (_: Exception) {
              continue
            }
          for (port in listOf(WOL_PORT_PRIMARY, WOL_PORT_SECONDARY)) {
            repeat(2) {
              try {
                val datagramPacket = DatagramPacket(payload, payload.size, targetAddress, port)
                socket.send(datagramPacket)
                sentPorts.add(port)
              } catch (e: Exception) {
                errors.add("$ip:$port: ${e.localizedMessage ?: "فشل الإرسال"}")
              }
            }
          }
        }

        if (sentPorts.isNotEmpty()) {
          val sortedPorts = sentPorts.sortedDescending()
          WolResult(
            success = true,
            message =
              "تم إرسال حزمة التشغيل إلى $trimmedMac عبر ${targetIps.joinToString(" و ")} (منفذ ${sortedPorts.joinToString(" و ")})",
            portsSent = sortedPorts,
          )
        } else {
          WolResult(
            success = false,
            message = "فشل إرسال حزمة التشغيل: ${errors.firstOrNull() ?: "تعذر الإرسال"}",
          )
        }
      } catch (e: Exception) {
        WolResult(
          success = false,
          message = "تعذر الاتصال بالشبكة المحلية لإرسال WOL: ${e.localizedMessage ?: "خطأ غير معروف"}",
        )
      } finally {
        try {
          socket?.close()
        } catch (_: Exception) {}
        try {
          if (multicastLock?.isHeld == true) {
            multicastLock.release()
          }
        } catch (_: Exception) {}
      }
    }
}
