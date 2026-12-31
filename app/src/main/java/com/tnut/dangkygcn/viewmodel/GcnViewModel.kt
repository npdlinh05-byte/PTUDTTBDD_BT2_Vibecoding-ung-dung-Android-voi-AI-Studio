package com.tnut.dangkygcn.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tnut.dangkygcn.data.GcnRepository
import com.tnut.dangkygcn.data.HistoryStorage
import com.tnut.dangkygcn.model.AuthorInfo
import com.tnut.dangkygcn.model.GcnRequest
import com.tnut.dangkygcn.model.GcnResponse
import com.tnut.dangkygcn.model.RegisterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GcnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GcnRepository()
    private val storage = HistoryStorage(application.applicationContext)

    private val _uiState = MutableStateFlow(
        RegisterUiState(
            webhookUrl = storage.loadWebhookUrl(),
            isSimulationMode = storage.loadSimulationMode(),
            history = storage.loadHistory()
        )
    )
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onMssvChange(value: String) {
        _uiState.update { it.copy(mssv = value, mssvError = null) }
    }

    fun onHoTenChange(value: String) {
        _uiState.update { it.copy(hoTen = value, hoTenError = null) }
    }

    fun onLoaiGcnChange(value: String) {
        _uiState.update { it.copy(loaiGcn = value) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onWebhookUrlChange(value: String) {
        _uiState.update { it.copy(webhookUrl = value) }
        storage.saveWebhookUrl(value)
    }

    fun onSimulationModeChange(enabled: Boolean) {
        _uiState.update { it.copy(isSimulationMode = enabled) }
        storage.saveSimulationMode(enabled)
    }

    fun fillSampleStudent() {
        _uiState.update {
            it.copy(
                mssv = AuthorInfo.STUDENT_ID,
                hoTen = AuthorInfo.FULL_NAME,
                email = "k235480106095@tnut.edu.vn",
                mssvError = null,
                hoTenError = null,
                emailError = null
            )
        }
    }

    fun selectHistoryItem(item: GcnResponse) {
        _uiState.update { it.copy(latestResult = item) }
    }

    fun clearHistory() {
        storage.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun submitRegistration() {
        val current = _uiState.value
        val mssvTrimmed = current.mssv.trim()
        val hoTenTrimmed = current.hoTen.trim()
        val emailTrimmed = current.email.trim()

        val mssvError = if (mssvTrimmed.isEmpty()) "Vui lòng nhập Mã số sinh viên (MSSV)." else null
        val hoTenError = if (hoTenTrimmed.isEmpty()) "Vui lòng nhập Họ và tên sinh viên." else null
        val emailError = when {
            emailTrimmed.isEmpty() -> "Vui lòng nhập Email nhận thông báo."
            !Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches() ->
                "Địa chỉ Email không đúng định dạng (ví dụ: sinhvien@tnut.edu.vn)."
            else -> null
        }

        if (mssvError != null || hoTenError != null || emailError != null) {
            _uiState.update {
                it.copy(
                    mssvError = mssvError,
                    hoTenError = hoTenError,
                    emailError = emailError
                )
            }
            return
        }

        val request = GcnRequest(
            mssv = mssvTrimmed,
            hoTen = hoTenTrimmed,
            loaiGcn = current.loaiGcn,
            email = emailTrimmed
        )

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = repository.submitRegistration(
                request = request,
                webhookUrl = current.webhookUrl,
                simulationMode = current.isSimulationMode
            )

            val updatedHistory = listOf(result) + _uiState.value.history
            storage.saveHistory(updatedHistory)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    latestResult = result,
                    history = updatedHistory
                )
            }
        }
    }
}
