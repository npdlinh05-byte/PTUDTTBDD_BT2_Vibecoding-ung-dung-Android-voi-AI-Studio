package com.tnut.dangkygcn.model

import org.json.JSONObject

object GcnConstants {
    const val DEFAULT_WEBHOOK_URL = "https://example-n8n.domain/webhook/dang-ky-gcn"

    val CERTIFICATE_TYPES = listOf(
        "GCN Sinh viên",
        "GCN Bảng điểm",
        "GCN Hoàn thành CT",
        "GCN Tốt nghiệp tạm thời"
    )
}

object AuthorInfo {
    const val FULL_NAME = "Nguyễn Phạm Đan Linh"
    const val STUDENT_ID = "K235480106095"
    const val CLASS_NAME = "K59KTP.K01"
    const val COURSE_NAME = "Phát triển ứng dụng trên thiết bị di động (Android) - TEE0419"
    const val SCHOOL_NAME = "Trường Đại học Kỹ thuật Công nghiệp - ĐH Thái Nguyên (TNUT)"
}

data class GcnRequest(
    val mssv: String,
    val hoTen: String,
    val loaiGcn: String,
    val email: String
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("mssv", mssv.trim())
        put("ho_ten", hoTen.trim())
        put("loai_gcn", loaiGcn)
        put("email", email.trim())
    }
}

data class GcnResponse(
    val status: String,
    val maPhieu: String,
    val sinhVien: String,
    val loaiGcn: String,
    val email: String,
    val thoiGian: String,
    val isFallback: Boolean = false,
    val fallbackReason: String? = null
) {
    fun toStorageJson(): JSONObject = JSONObject().apply {
        put("status", status)
        put("ma_phieu", maPhieu)
        put("sinh_vien", sinhVien)
        put("loai_gcn", loaiGcn)
        put("email", email)
        put("thoi_gian", thoiGian)
        put("is_fallback", isFallback)
        if (!fallbackReason.isNullOrBlank()) {
            put("fallback_reason", fallbackReason)
        }
    }

    fun toDisplayJson(): String = JSONObject().apply {
        put("status", status)
        put("ma_phieu", maPhieu)
        put("sinh_vien", sinhVien)
        put("loai_gcn", loaiGcn)
        put("email", email)
        put("thoi_gian", thoiGian)
    }.toString(2)

    companion object {
        fun fromWebhookJson(json: JSONObject, fallbackRequest: GcnRequest, formattedNow: String): GcnResponse {
            return GcnResponse(
                status = json.optString("status").ifBlank { "Đăng ký thành công" },
                maPhieu = json.optString("ma_phieu").ifBlank { "GCN-TNUT-0000" },
                sinhVien = json.optString("sinh_vien").ifBlank { "${fallbackRequest.hoTen} (${fallbackRequest.mssv})" },
                loaiGcn = json.optString("loai_gcn").ifBlank { fallbackRequest.loaiGcn },
                email = json.optString("email").ifBlank { fallbackRequest.email },
                thoiGian = json.optString("thoi_gian").ifBlank { formattedNow },
                isFallback = false,
                fallbackReason = null
            )
        }

        fun fromStorageJson(json: JSONObject): GcnResponse {
            return GcnResponse(
                status = json.optString("status"),
                maPhieu = json.optString("ma_phieu"),
                sinhVien = json.optString("sinh_vien"),
                loaiGcn = json.optString("loai_gcn"),
                email = json.optString("email"),
                thoiGian = json.optString("thoi_gian"),
                isFallback = json.optBoolean("is_fallback", false),
                fallbackReason = json.optString("fallback_reason").takeIf { it.isNotBlank() }
            )
        }
    }
}

data class RegisterUiState(
    val mssv: String = "",
    val hoTen: String = "",
    val loaiGcn: String = GcnConstants.CERTIFICATE_TYPES.first(),
    val email: String = "",
    val webhookUrl: String = GcnConstants.DEFAULT_WEBHOOK_URL,
    val isSimulationMode: Boolean = false,
    val mssvError: String? = null,
    val hoTenError: String? = null,
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val latestResult: GcnResponse? = null,
    val history: List<GcnResponse> = emptyList()
)
