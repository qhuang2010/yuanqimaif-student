package com.tcm.clinical.ui.screen.patients

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.clinical.data.model.Patient
import com.tcm.clinical.data.repository.TcmRepository
import com.tcm.clinical.ui.design.TcmBannerTone
import com.tcm.clinical.ui.design.TcmStatusBanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientListScreen(onBack: () -> Unit = {}) {
    val repository = remember { TcmRepository() }
    var patients by remember { mutableStateOf<List<Patient>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadPatients() {
        scope.launch {
            isLoading = true
            errorMessage = null
            repository.getPatients()
                .onSuccess { patients = it }
                .onFailure { errorMessage = it.message ?: "加载失败" }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadPatients()
    }

    Scaffold(
        containerColor = Color(0xFFF4F0E8),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("患者列表", style = MaterialTheme.typography.titleLarge)
                        Text("统一查看已有患者主档", fontSize = 11.sp, color = Color(0xFFE3EEE8))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { loadPatients() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1F5A45),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF4F0E8), Color(0xFFE4EEE4), Color(0xFFFDF9F3))
                    )
                )
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                errorMessage != null -> {
                    TcmStatusBanner(
                        message = errorMessage ?: "",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        tone = TcmBannerTone.Error,
                        title = "加载失败"
                    )
                }

                patients.isEmpty() -> {
                    Text(
                        text = "暂无患者数据",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF697168),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(28.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFCF7EE))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("共 ${patients.size} 位患者", style = MaterialTheme.typography.titleMedium)
                                        Text("点击卡片后可继续扩展详情页", color = Color(0xFF73796F), fontSize = 12.sp)
                                    }
                                    SurfaceCountChip(label = "主档库")
                                }
                            }
                        }
                        items(patients) { patient ->
                            PatientCard(patient)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurfaceCountChip(label: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFE5F0E8), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, color = Color(0xFF1F5A45), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

@Composable
fun PatientCard(patient: Patient) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color(0xFFE6F0EA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFF1F5A45),
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = patient.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1E2521)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    listOf(
                        patient.gender,
                        patient.age?.let { "${it}岁" },
                        patient.phone
                    ).filterNotNull().joinToString(" · ").ifBlank { "暂无基础信息" },
                    fontSize = 13.sp,
                    color = Color(0xFF73796F)
                )
            }
        }
    }
}
