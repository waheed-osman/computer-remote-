package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

enum class PcShortcut(
  val commandKey: String,
  val endpointPath: String,
  val arabicLabel: String,
) {
  REFRESH_SCREEN("refresh", "/refresh", "تحديث الشاشة"),
  ENTER("enter", "/key", "ضغط Enter"),
  ALT_TAB("alt_tab", "/key", "تبديل النوافذ Alt+Tab"),
  START_LOCAL_SERVER("start_server", "/start-server", "تشغيل السيرفر المحلي"),
  CLOSE_WINDOW("alt_f4", "/key", "إغلاق النافذة"),
  WIN_KEY("win", "/key", "قائمة ابدأ"),
  ESC("esc", "/key", "Esc"),
  BACKSPACE("backspace", "/key", "حذف"),
  SPACE("space", "/key", "مسافة"),
  ARROW_UP("up", "/key", "سهم أعلى"),
  ARROW_DOWN("down", "/key", "سهم أسفل"),
  ARROW_LEFT("left", "/key", "سهم يسار"),
  ARROW_RIGHT("right", "/key", "سهم يمين"),
  VOLUME_UP("volume_up", "/media", "رفع الصوت"),
  VOLUME_DOWN("volume_down", "/media", "خفض الصوت"),
  VOLUME_MUTE("mute", "/media", "كتم الصوت"),
  LOCK_PC("lock", "/system", "قفل الشاشة"),
  SLEEP_PC("sleep", "/system", "وضع السكون"),
  RESTART_PC("restart", "/system", "إعادة التشغيل"),
}

data class NetworkEnvironmentInfo(
  val isLanConnected: Boolean,
  val transportLabel: String,
  val localWifiIp: String?,
)

data class ServerHealthResult(
  val isOnline: Boolean,
  val message: String,
  val latencyMs: Long? = null,
  val httpStatusCode: Int? = null,
)

data class CommandResult(
  val success: Boolean,
  val message: String,
  val httpStatusCode: Int? = null,
)

sealed class ScreenStreamFrame {
  data class Frame(
    val bitmap: Bitmap,
    val timestampMs: Long,
    val isMjpeg: Boolean,
  ) : ScreenStreamFrame()

  data class Error(val message: String) : ScreenStreamFrame()
}

/**
 * HTTP & TCP client for communicating with the Windows 11 companion server over Wi-Fi / LAN:
 * - Server health check (HTTP + TCP fallback)
 * - Shutdown command (HTTP GET / POST)
 * - Mouse click coordinate dispatch (X, Y + normalized ratios)
 * - Keyboard & Windows action shortcuts
 * - Live screen stream (MJPEG multipart stream + single-frame HTTP polling fallback)
 */
object PcApiClient {

  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

  private val commandClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(3500, TimeUnit.MILLISECONDS)
      .readTimeout(4500, TimeUnit.MILLISECONDS)
      .writeTimeout(3500, TimeUnit.MILLISECONDS)
      .retryOnConnectionFailure(false)
      .build()

  private val streamClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(4000, TimeUnit.MILLISECONDS)
      .readTimeout(10000, TimeUnit.MILLISECONDS)
      .retryOnConnectionFailure(true)
      .build()

  @Suppress("DEPRECATION")
  fun inspectNetworkEnvironment(context: Context): NetworkEnvironmentInfo {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val activeNetwork = cm?.activeNetwork
    val capabilities = cm?.getNetworkCapabilities(activeNetwork)

    val isWifi = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val isEthernet = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
    val isConnected = isWifi || isEthernet || capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

    val wifiIp =
      if (isWifi) {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val ipInt = wm?.connectionInfo?.ipAddress ?: 0
        if (ipInt != 0) {
          "${ipInt and 0xFF}.${ipInt shr 8 and 0xFF}.${ipInt shr 16 and 0xFF}.${ipInt shr 24 and 0xFF}"
        } else {
          null
        }
      } else {
        null
      }

    val label =
      when {
        isWifi -> "متصل بشبكة Wi-Fi"
        isEthernet -> "متصل عبر كابل شبكة (Ethernet)"
        isConnected -> "متصل بالشبكة"
        else -> "لا يوجد اتصال بالشبكة المحلية"
      }

    return NetworkEnvironmentInfo(
      isLanConnected = isConnected,
      transportLabel = label,
      localWifiIp = wifiIp,
    )
  }

  /**
   * Performs an HTTP health check against /health (falling back to root /) and TCP port probe.
   */
  suspend fun checkServerHealth(settings: PcSettings): ServerHealthResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val candidateUrls = listOf("$base/health", "$base/status", "$base/")
      val startNs = System.nanoTime()

      for (url in candidateUrls) {
        try {
          val request = Request.Builder().url(url).get().build()
          commandClient.newCall(request).execute().use { response ->
            val latency = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
            if (response.isSuccessful || response.code in 200..399) {
              return@withContext ServerHealthResult(
                isOnline = true,
                message = "السيرفر متصل ويستجيب (${latency} مللي ثانية)",
                latencyMs = latency,
                httpStatusCode = response.code,
              )
            }
          }
        } catch (_: Exception) {
          // Try next endpoint or TCP fallback
        }
      }

      // TCP socket reachability check on configured IP & Port
      return@withContext try {
        val tcpStart = System.nanoTime()
        Socket().use { socket ->
          socket.connect(InetSocketAddress(settings.localIp.trim(), settings.port), 2200)
        }
        val latency = ((System.nanoTime() - tcpStart) / 1_000_000L).coerceAtLeast(1L)
        ServerHealthResult(
          isOnline = true,
          message = "الجهاز متاح على المنفذ ${settings.port} (${latency} مللي ثانية)",
          latencyMs = latency,
        )
      } catch (e: Exception) {
        ServerHealthResult(
          isOnline = false,
          message = "السيرفر غير متصل أو متوقف (${settings.localIp}:${settings.port})",
        )
      }
    }

  /**
   * Sends the PC shutdown command to the configured Shutdown URL via POST or GET.
   */
  suspend fun sendShutdownCommand(settings: PcSettings): CommandResult =
    withContext(Dispatchers.IO) {
      val url = normalizeHttpUrl(settings.shutdownUrl, "${settings.baseUrl}/shutdown")
      try {
        val request =
          when (settings.shutdownMethod) {
            HttpRequestMethod.POST ->
              Request.Builder()
                .url(url)
                .post("{\"action\":\"shutdown\"}".toRequestBody(jsonMediaType))
                .build()
            HttpRequestMethod.GET -> Request.Builder().url(url).get().build()
          }

        commandClient.newCall(request).execute().use { response ->
          if (response.isSuccessful) {
            CommandResult(
              success = true,
              message = "تم إرسال أمر إغلاق الكمبيوتر بنجاح (HTTP ${response.code})",
              httpStatusCode = response.code,
            )
          } else if (response.code == 405 && settings.shutdownMethod == HttpRequestMethod.POST) {
            // Auto-retry with GET if Windows server only accepts GET on /shutdown
            val getReq = Request.Builder().url(url).get().build()
            commandClient.newCall(getReq).execute().use { retryResponse ->
              if (retryResponse.isSuccessful) {
                CommandResult(
                  success = true,
                  message = "تم إرسال أمر إغلاق الكمبيوتر بنجاح (HTTP ${retryResponse.code})",
                  httpStatusCode = retryResponse.code,
                )
              } else {
                CommandResult(
                  success = false,
                  message = "رفض السيرفر أمر الإغلاق (رمز HTTP ${retryResponse.code})",
                  httpStatusCode = retryResponse.code,
                )
              }
            }
          } else {
            CommandResult(
              success = false,
              message = "فشل أمر الإغلاق (رمز HTTP ${response.code})",
              httpStatusCode = response.code,
            )
          }
        }
      } catch (e: Exception) {
        CommandResult(
          success = false,
          message = "تعذر الوصول إلى رابط الإغلاق: ${e.localizedMessage ?: "انتهت مهلة الاتصال"}",
        )
      }
    }

  /**
   * Dispatches mouse click coordinates (both pixel X/Y and normalized 0..1 ratios) to the Windows server.
   */
  suspend fun sendMouseClick(
    settings: PcSettings,
    xPixel: Int,
    yPixel: Int,
    normalizedX: Float,
    normalizedY: Float,
    button: String = "left",
  ): CommandResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val nxStr = String.format(java.util.Locale.US, "%.4f", normalizedX.coerceIn(0f, 1f))
      val nyStr = String.format(java.util.Locale.US, "%.4f", normalizedY.coerceIn(0f, 1f))
      val url = "$base/click?x=$xPixel&y=$yPixel&nx=$nxStr&ny=$nyStr&button=$button"
      val jsonBody =
        """{"x":$xPixel,"y":$yPixel,"nx":$nxStr,"ny":$nyStr,"button":"$button"}"""
          .toRequestBody(jsonMediaType)

      try {
        val request = Request.Builder().url(url).post(jsonBody).build()
        commandClient.newCall(request).execute().use { response ->
          if (response.isSuccessful) {
            CommandResult(
              success = true,
              message = "تم إرسال نقرة الماوس ($xPixel, $yPixel)",
              httpStatusCode = response.code,
            )
          } else if (response.code == 405) {
            val getReq = Request.Builder().url(url).get().build()
            commandClient.newCall(getReq).execute().use { retry ->
              if (retry.isSuccessful) {
                CommandResult(
                  success = true,
                  message = "تم إرسال نقرة الماوس ($xPixel, $yPixel)",
                  httpStatusCode = retry.code,
                )
              } else {
                CommandResult(
                  success = false,
                  message = "فشل تنفيذ النقرة (HTTP ${retry.code})",
                  httpStatusCode = retry.code,
                )
              }
            }
          } else {
            CommandResult(
              success = false,
              message = "لم يستجب السيرفر للنقرة (HTTP ${response.code})",
              httpStatusCode = response.code,
            )
          }
        }
      } catch (e: Exception) {
        CommandResult(
          success = false,
          message = "تعذر إرسال النقرة: ${e.localizedMessage ?: "خطأ في الاتصال"}",
        )
      }
    }

  /**
   * Moves the remote mouse cursor relatively by (dx, dy) pixels from the touchpad.
   */
  suspend fun sendMouseMove(
    settings: PcSettings,
    dx: Int,
    dy: Int,
  ): CommandResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val url = "$base/mouse/move?dx=$dx&dy=$dy"
      val jsonBody = """{"dx":$dx,"dy":$dy}"""
      executePostWithGetFallback(
        url = url,
        jsonPayload = jsonBody,
        successMessage = "تم تحريك الماوس ($dx, $dy)",
        failurePrefix = "تعذر تحريك الماوس",
      )
    }

  /**
   * Sends a vertical mouse wheel scroll delta (positive = up, negative = down) to the Windows server.
   */
  suspend fun sendMouseScroll(
    settings: PcSettings,
    deltaY: Int,
  ): CommandResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val url = "$base/mouse/scroll?dy=$deltaY"
      val jsonBody = """{"dy":$deltaY}"""
      executePostWithGetFallback(
        url = url,
        jsonPayload = jsonBody,
        successMessage = "تم التمرير",
        failurePrefix = "تعذر التمرير",
      )
    }

  /**
   * Sends a mouse button click (left, right, or double-click) at the visible cursor position.
   */
  suspend fun sendMouseButtonClick(
    settings: PcSettings,
    button: String = "left",
    doubleClick: Boolean = false,
    xPixel: Int? = null,
    yPixel: Int? = null,
    normalizedX: Float? = null,
    normalizedY: Float? = null,
  ): CommandResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val url =
        if (xPixel != null && yPixel != null && normalizedX != null && normalizedY != null) {
          val nxStr = String.format(java.util.Locale.US, "%.4f", normalizedX.coerceIn(0f, 1f))
          val nyStr = String.format(java.util.Locale.US, "%.4f", normalizedY.coerceIn(0f, 1f))
          "$base/click?x=$xPixel&y=$yPixel&nx=$nxStr&ny=$nyStr&button=$button&double=$doubleClick"
        } else {
          "$base/click?button=$button&double=$doubleClick"
        }
      val jsonBody =
        if (xPixel != null && yPixel != null && normalizedX != null && normalizedY != null) {
          val nxStr = String.format(java.util.Locale.US, "%.4f", normalizedX.coerceIn(0f, 1f))
          val nyStr = String.format(java.util.Locale.US, "%.4f", normalizedY.coerceIn(0f, 1f))
          """{"x":$xPixel,"y":$yPixel,"nx":$nxStr,"ny":$nyStr,"button":"$button","double":$doubleClick}"""
        } else {
          """{"button":"$button","double":$doubleClick}"""
        }
      val label =
        when {
          doubleClick -> "نقر مزدوج"
          button == "right" -> "نقرة زر أيمن"
          else -> "نقرة زر أيسر"
        }
      executePostWithGetFallback(
        url = url,
        jsonPayload = jsonBody,
        successMessage = "تم تنفيذ: $label",
        failurePrefix = "فشل تنفيذ $label",
      )
    }

  /**
   * Sends typed text from the phone keyboard to the Windows PC.
   */
  suspend fun sendTypedText(
    settings: PcSettings,
    text: String,
  ): CommandResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val encoded = java.net.URLEncoder.encode(text, "UTF-8")
      val escapedJson =
        text
          .replace("\\", "\\\\")
          .replace("\"", "\\\"")
          .replace("\n", "\\n")
          .replace("\r", "")
      val url = "$base/type?text=$encoded"
      val jsonBody = """{"text":"$escapedJson"}"""
      executePostWithGetFallback(
        url = url,
        jsonPayload = jsonBody,
        successMessage = "تم إرسال النص إلى الكمبيوتر",
        failurePrefix = "تعذر إرسال النص",
      )
    }

  /**
   * Sends keyboard, media, or Windows system shortcuts.
   */
  suspend fun sendShortcut(settings: PcSettings, shortcut: PcShortcut): CommandResult =
    withContext(Dispatchers.IO) {
      val base = settings.baseUrl.trimEnd('/')
      val url =
        when (shortcut) {
          PcShortcut.REFRESH_SCREEN,
          PcShortcut.START_LOCAL_SERVER,
          PcShortcut.VOLUME_UP,
          PcShortcut.VOLUME_DOWN,
          PcShortcut.VOLUME_MUTE,
          PcShortcut.LOCK_PC,
          PcShortcut.SLEEP_PC,
          PcShortcut.RESTART_PC -> "$base${shortcut.endpointPath}?action=${shortcut.commandKey}"
          else -> "$base${shortcut.endpointPath}?key=${shortcut.commandKey}"
        }

      val jsonBody = """{"key":"${shortcut.commandKey}","action":"${shortcut.commandKey}"}"""
      executePostWithGetFallback(
        url = url,
        jsonPayload = jsonBody,
        successMessage = "تم تنفيذ: ${shortcut.arabicLabel}",
        failurePrefix = "فشل تنفيذ ${shortcut.arabicLabel}",
      )
    }

  private fun executePostWithGetFallback(
    url: String,
    jsonPayload: String,
    successMessage: String,
    failurePrefix: String,
  ): CommandResult {
    return try {
      val request =
        Request.Builder()
          .url(url)
          .post(jsonPayload.toRequestBody(jsonMediaType))
          .build()
      commandClient.newCall(request).execute().use { response ->
        if (response.isSuccessful) {
          CommandResult(
            success = true,
            message = successMessage,
            httpStatusCode = response.code,
          )
        } else if (response.code == 405) {
          val getReq = Request.Builder().url(url).get().build()
          commandClient.newCall(getReq).execute().use { retry ->
            if (retry.isSuccessful) {
              CommandResult(
                success = true,
                message = successMessage,
                httpStatusCode = retry.code,
              )
            } else {
              CommandResult(
                success = false,
                message = "$failurePrefix (HTTP ${retry.code})",
                httpStatusCode = retry.code,
              )
            }
          }
        } else {
          CommandResult(
            success = false,
            message = "$failurePrefix (HTTP ${response.code})",
            httpStatusCode = response.code,
          )
        }
      }
    } catch (e: Exception) {
      CommandResult(
        success = false,
        message = "$failurePrefix: ${e.localizedMessage ?: "خطأ في الاتصال"}",
      )
    }
  }

  /**
   * Fetches a single snapshot frame from the screen URL (useful for manual refresh).
   */
  suspend fun fetchSingleFrame(screenUrl: String): Result<Bitmap> =
    withContext(Dispatchers.IO) {
      val url = normalizeHttpUrl(screenUrl, screenUrl)
      val cacheBustUrl =
        if (url.contains('?')) "$url&t=${System.currentTimeMillis()}" else "$url?t=${System.currentTimeMillis()}"
      try {
        val request = Request.Builder().url(cacheBustUrl).get().build()
        commandClient.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            return@withContext Result.failure(
              IllegalStateException("فشل تحميل صورة الشاشة (HTTP ${response.code})")
            )
          }
          val bytes = response.body?.bytes()
          if (bytes == null || bytes.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("استجابة فارغة من السيرفر"))
          }
          val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: return@withContext Result.failure(
              IllegalStateException("تعذر فك تشفير صورة الشاشة (تأكد أن الرابط يعرض صورة أو بث MJPEG)")
            )
          Result.success(bitmap)
        }
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  /**
   * Continuously streams desktop frames from the Windows server.
   * Automatically handles both MJPEG multipart streams and periodic JPEG/PNG snapshot polling.
   */
  fun observeScreenStream(screenUrl: String, pollIntervalMs: Long = 500L): Flow<ScreenStreamFrame> =
    flow {
      val normalizedUrl = normalizeHttpUrl(screenUrl, screenUrl)
      while (currentCoroutineContext().isActive) {
        try {
          val request = Request.Builder().url(normalizedUrl).get().build()
          streamClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
              emit(ScreenStreamFrame.Error("تعذر الاتصال ببث الشاشة (HTTP ${response.code})"))
              delay(1800L)
              return@use
            }

            val contentType = response.header("Content-Type").orEmpty().lowercase()
            val bodyStream = response.body?.byteStream()
            if (bodyStream == null) {
              emit(ScreenStreamFrame.Error("لم يتم استلام بيانات من بث الشاشة"))
              delay(1500L)
              return@use
            }

            if (contentType.contains("multipart/x-mixed-replace")) {
              // Continuous MJPEG stream parser looking for JPEG SOI (FF D8) .. EOI (FF D9)
              val buffered = BufferedInputStream(bodyStream, 65536)
              val frameBuffer = ByteArrayOutputStream(131072)
              var inFrame = false
              var prevByte = -1

              while (currentCoroutineContext().isActive) {
                val curr = buffered.read()
                if (curr == -1) break

                if (!inFrame) {
                  if (prevByte == 0xFF && curr == 0xD8) {
                    frameBuffer.reset()
                    frameBuffer.write(0xFF)
                    frameBuffer.write(0xD8)
                    inFrame = true
                  }
                } else {
                  frameBuffer.write(curr)
                  if (prevByte == 0xFF && curr == 0xD9) {
                    val jpegBytes = frameBuffer.toByteArray()
                    val bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
                    if (bitmap != null) {
                      emit(
                        ScreenStreamFrame.Frame(
                          bitmap = bitmap,
                          timestampMs = System.currentTimeMillis(),
                          isMjpeg = true,
                        )
                      )
                    }
                    inFrame = false
                  }
                }
                prevByte = curr
              }
            } else {
              // Single image snapshot mode -> decode and poll smoothly
              val bytes = bodyStream.readBytes()
              val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
              if (bitmap != null) {
                emit(
                  ScreenStreamFrame.Frame(
                    bitmap = bitmap,
                    timestampMs = System.currentTimeMillis(),
                    isMjpeg = false,
                  )
                )
              } else {
                emit(
                  ScreenStreamFrame.Error(
                    "الرابط لا يرسل صورة مباشرة؛ يمكنك التبديل إلى وضع لوحة التحكم WebView."
                  )
                )
              }
              delay(pollIntervalMs)
            }
          }
        } catch (e: Exception) {
          if (!currentCoroutineContext().isActive) break
          emit(
            ScreenStreamFrame.Error(
              "بث الشاشة متوقف أو غير متاح: ${e.localizedMessage ?: "تعذر الاتصال"}"
            )
          )
          delay(2000L)
        }
      }
    }.flowOn(Dispatchers.IO)

  fun normalizeHttpUrl(rawUrl: String, fallback: String): String {
    val trimmed = rawUrl.trim().ifEmpty { fallback }
    return if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)
    ) {
      trimmed
    } else {
      "http://$trimmed"
    }
  }
}
