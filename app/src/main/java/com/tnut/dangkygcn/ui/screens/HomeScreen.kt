package com.tnut.dangkygcn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tnut.dangkygcn.model.GcnConstants
import com.tnut.dangkygcn.ui.theme.StatusSuccessBg
import com.tnut.dangkygcn.ui.theme.StatusSuccessText
import com.tnut.dangkygcn.ui.theme.StatusWarningBg
import com.tnut.dangkygcn.ui.theme.StatusWarningText
import com.tnut.dangkygcn.ui.theme.TnutOutlineVariant
import com.tnut.dangkygcn.ui.theme.TnutPrimary
import com.tnut.dangkygcn.ui.theme.TnutPrimaryContainer
import com.tnut.dangkygcn.ui.theme.TnutSurface

@Composable
fun HomeScreen(
    isSimulationMode: Boolean,
    webhookUrl: String,
    recentCount: Int,
    onOpenRegister: () -> Unit,
    onOpenAuthor: () -> Unit
) {
    val isPlaceholderUrl = webhookUrl.isBlank() || webhookUrl.trim() == GcnConstants.DEFAULT_WEBHOOK_URL
    val modeTitle = if (isSimulationMode) "Mô phỏng Offline" else "Webhook n8n"
    val modeDescription = when {
        isSimulationMode -> "Đang bật mô phỏng nội bộ. Yêu cầu sẽ sinh mã GCN-TNUT-XXXX trực tiếp trên thiết bị."
        isPlaceholderUrl -> "Đang dùng URL mẫu. Nếu chưa thay đổi server n8n, ứng dụng sẽ tự động chuyển sang Fallback."
        else -> "Sẵn sàng gửi HTTP POST JSON tới $webhookUrl (tự động fallback khi mất mạng)."
    }

    val statusBg = if (isSimulationMode || isPlaceholderUrl) StatusWarningBg else StatusSuccessBg
    val statusText = if (isSimulationMode || isPlaceholderUrl) StatusWarningText else StatusSuccessText
    val statusIcon = if (isSimulationMode) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Biểu trưng & tiêu đề chính
        Surface(
            color = TnutPrimaryContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.size(56.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = "Biểu tượng TNUT",
                    tint = TnutPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "HỆ THỐNG ĐĂNG KÝ GCN - TNUT",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Ứng dụng hỗ trợ sinh viên gửi yêu cầu đăng ký Giấy chứng nhận tại portal.tnut qua n8n Webhook.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Thẻ trạng thái chế độ hiện tại
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TnutSurface),
            border = BorderStroke(1.dp, TnutOutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = statusBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = modeTitle,
                                tint = statusText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chế độ hoạt động hiện tại",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = modeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = modeDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Đã lưu $recentCount phiếu trong lịch sử thiết bị · Nâng cấp từ Bài 1 (MIT App Inventor)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Hai nút điều hướng chính
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onOpenRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TnutPrimary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Assignment,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Vào đăng ký GCN",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onOpenAuthor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TnutPrimary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = TnutPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Thông tin tác giả",
                    style = MaterialTheme.typography.labelLarge,
                    color = TnutPrimary
                )
            }
        }
    }
}
