package com.tnut.dangkygcn.data

import com.tnut.dangkygcn.model.GcnConstants
import com.tnut.dangkygcn.model.GcnRequest
import com.tnut.dangkygcn.model.GcnResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class GcnRepository {

    companion object {
        private const val CONNECT_TIMEOUT_MS = 7000
        private const val READ_TIMEOUT_MS = 7000
    }

    suspend fun submitRegistration(
        request: GcnRequest,
        webhookUrl: String,
        simulationMode: Boolean
    ): GcnResponse = withContext(Dispatchers.IO) {
        val trimmedUrl = webhookUrl.trim()

        if (simulationMode) {
            delay(600)
            return@withContext createFallbackResponse(
                request = request,
                reason = "Người dùng đang bật Chế độ mô phỏng (Offline)"
            )
        }

        if (trimmedUrl.isBlank() || trimmedUrl == GcnConstants.DEFAULT_WEBHOOK_URL) {
            delay(500)
            return@withContext createFallbackResponse(
                request = request,
                reason = "Chưa cấu hình URL Webhook n8n thực tế (đang dùng URL mẫu)"
            )
        }

        if (!trimmedUrl.startsWith("https://") && !trimmedUrl.startsWith("http://")) {
            delay(400)
            return@withContext createFallbackResponse(
                request = request,
                reason = "URL Webhook không hợp lệ (cần bắt đầu bằng http:// hoặc https://)"
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL(trimmedUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val payload = request.toJson().toString()
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload)
                writer.flush()
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseBody = inputStream?.let { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            }.orEmpty()

            if (responseCode !in 200..299) {
                return@withContext createFallbackResponse(
                    request = request,
                    reason = "Máy chủ n8n trả về mã HTTP $responseCode"
                )
            }

            if (responseBody.isBlank()) {
                return@withContext createFallbackResponse(
                    request = request,
                    reason = "Máy chủ n8n phản hồi rỗng"
                )
            }

            val json = JSONObject(responseBody)
            return@withContext GcnResponse.fromWebhookJson(
                json = json,
                fallbackRequest = request,
                formattedNow = currentTimeFormatted()
            )
        } catch (_: SocketTimeoutException) {
            return@withContext createFallbackResponse(
                request = request,
                reason = "Hết thời gian chờ kết nối tới n8n Webhook (timeout)"
            )
        } catch (_: UnknownHostException) {
            return@withContext createFallbackResponse(
                request = request,
                reason = "Không thể phân giải tên miền hoặc thiết bị đang ngoại tuyến"
            )
        } catch (ex: Exception) {
            return@withContext createFallbackResponse(
                request = request,
                reason = "Lỗi kết nối/phản hồi: ${ex.localizedMessage ?: "không xác định"}"
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun createFallbackResponse(request: GcnRequest, reason: String): GcnResponse {
        val randomCode = Random.nextInt(1000, 10000)
        return GcnResponse(
            status = "Đăng ký thành công (Mô phỏng fallback)",
            maPhieu = "GCN-TNUT-$randomCode",
            sinhVien = "${request.hoTen.trim()} (${request.mssv.trim()})",
            loaiGcn = request.loaiGcn,
            email = request.email.trim(),
            thoiGian = currentTimeFormatted(),
            isFallback = true,
            fallbackReason = reason
        )
    }

    private fun currentTimeFormatted(): String {
        val formatter = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale("vi", "VN"))
        return formatter.format(Date())
    }
}
