package com.tcm.clinical.ui.screen.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import com.tcm.clinical.data.api.RetrofitClient
import com.tcm.clinical.data.local.HerbStandardLibrary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.tcm.clinical.data.repository.TcmRepository
import com.tcm.clinical.data.model.Patient
import com.tcm.clinical.data.model.MedicalRecord
import com.tcm.clinical.data.model.Practitioner
import com.tcm.clinical.data.model.RecordPhoto
import com.tcm.clinical.ui.design.TcmSectionHeader
import com.tcm.clinical.ui.screen.prescription.PrescriptionImportData

@Stable
class Medicine(
    name: String = "",
    dosage: String = ""
) {
    var name by mutableStateOf(name)
    var dosage by mutableStateOf(dosage)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToPatients: () -> Unit = {},
    onNavigateToPrescriptionRecognition: () -> Unit = {},
    importedPrescriptionData: PrescriptionImportData? = null,
    onImportedPrescriptionConsumed: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val repository = remember { TcmRepository() }
    val context = LocalContext.current
    val herbLibrary = remember { HerbStandardLibrary.get(context) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var showPulseDrawer by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    var recordMode by remember { mutableStateOf("个人病案记录模式") }
    var showTeacherDialog by remember { mutableStateOf(false) }
    var selectedTeacher by remember { mutableStateOf("") }
    var inputMode by remember { mutableStateOf("手动录入") }
    var practitioners by remember { mutableStateOf<List<Practitioner>>(emptyList()) }
    var practitionersLoading by remember { mutableStateOf(false) }
    var practitionersError by remember { mutableStateOf<String?>(null) }
    var selectedPatientId by remember { mutableStateOf<Int?>(null) }
    var patientSuggestions by remember { mutableStateOf<List<Patient>>(emptyList()) }
    var patientSuggestionsLoading by remember { mutableStateOf(false) }
    var showPatientSuggestions by remember { mutableStateOf(false) }

    var patientName by remember { mutableStateOf("") }
    var patientAge by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("男") }
    var patientPhone by remember { mutableStateOf("") }
    var chiefComplaint by remember { mutableStateOf("") }
    var tongueCondition by remember { mutableStateOf("") }
    var medicalHistory by remember { mutableStateOf("") }
    var tcmDiagnosis by remember { mutableStateOf("") }
    val medicines = remember { mutableStateListOf<Medicine>().apply { add(Medicine()) } }
    var uploadedRecordPhotos by remember { mutableStateOf<List<RecordPhoto>>(emptyList()) }
    var isSavingRecord by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<RecordPhoto?>(null) }

    // 脉象数据
    val pulseGridData = remember { mutableStateMapOf<String, String>() }

    fun loadPractitioners() {
        scope.launch {
            practitionersLoading = true
            practitionersError = null
            repository.getPractitioners()
                .onSuccess { practitioners = it }
                .onFailure { practitionersError = it.message ?: "加载跟诊老师失败" }
            practitionersLoading = false
        }
    }

    LaunchedEffect(showTeacherDialog) {
        if (showTeacherDialog && practitioners.isEmpty() && !practitionersLoading) {
            loadPractitioners()
        }
    }

    LaunchedEffect(patientName, recordMode) {
        if (patientName.trim().length < 2) {
            patientSuggestions = emptyList()
            patientSuggestionsLoading = false
            return@LaunchedEffect
        }

        delay(350)
        patientSuggestionsLoading = true
        repository.getPatients(patientName.trim())
            .onSuccess { patientSuggestions = it }
            .onFailure { patientSuggestions = emptyList() }
        patientSuggestionsLoading = false
    }

    LaunchedEffect(importedPrescriptionData) {
        importedPrescriptionData?.let { imported ->
            patientName = imported.patientName
            if (imported.patientGender.isNotBlank()) selectedGender = imported.patientGender
            if (imported.patientAge.isNotBlank()) patientAge = imported.patientAge
            if (imported.patientPhone.isNotBlank()) patientPhone = imported.patientPhone
            if (imported.diagnosis.isNotBlank()) chiefComplaint = imported.diagnosis
            if (imported.experience.isNotBlank()) medicalHistory = imported.experience
            if (imported.medicines.isNotEmpty()) {
                medicines.clear()
                medicines.addAll(imported.medicines.map { Medicine(it.name, it.dosage) })
                medicines.add(Medicine())
            }
            if (recordMode == "个人病案记录模式" && imported.uploadedPhoto != null) {
                uploadedRecordPhotos = listOf(imported.uploadedPhoto)
            }
            inputMode = "手动录入"
            onImportedPrescriptionConsumed()
        }
    }

    fun resetForm() {
        selectedPatientId = null
        patientName = ""
        patientAge = ""
        selectedGender = "男"
        patientPhone = ""
        chiefComplaint = ""
        tongueCondition = ""
        medicalHistory = ""
        tcmDiagnosis = ""
        medicines.clear()
        medicines.add(Medicine())
        uploadedRecordPhotos = emptyList()
        pulseGridData.clear()
        showPatientSuggestions = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                DrawerContent(
                    onRecordSelected = { record: MedicalRecord ->
                        // 加载患者信息 - 优先从raw_input读取
                        val rawInput = record.data["raw_input"] as? Map<*, *>
                        val patientInfo = (rawInput?.get("patient_info") as? Map<*, *>)
                            ?: (record.data["patient_info"] as? Map<*, *>)

                        selectedPatientId = record.patientId
                        patientName = patientInfo?.get("name") as? String ?: ""
                        patientAge = patientInfo?.get("age")?.toString() ?: ""
                        selectedGender = patientInfo?.get("gender") as? String ?: "男"
                        patientPhone = patientInfo?.get("phone") as? String ?: ""
                        showPatientSuggestions = false

                        // 加载病历信息
                        chiefComplaint = record.complaint ?: ""
                        tcmDiagnosis = record.diagnosis ?: ""
                        uploadedRecordPhotos = emptyList()

                        record.data["medical_record"]?.let { medRecord: Any ->
                            val medMap = medRecord as? Map<*, *>
                            tongueCondition = medMap?.get("tongue") as? String ?: ""
                            medicalHistory = medMap?.get("history") as? String ?: ""

                            // 加载处方 - 处理herbs数组格式
                            val prescription = medMap?.get("prescription")
                            if (prescription is Map<*, *>) {
                                val herbs = prescription["herbs"] as? List<*>
                                if (herbs != null) {
                                    medicines.clear()
                                    medicines.addAll(herbs.mapNotNull { herb ->
                                        val herbMap = herb as? Map<*, *>
                                        val name = herbMap?.get("name") as? String
                                        val weight = herbMap?.get("weight")
                                        val unit = herbMap?.get("unit") as? String ?: "g"
                                        if (name != null && weight != null) {
                                            Medicine(name, "$weight$unit")
                                        } else null
                                    })
                                    if (medicines.isEmpty()) medicines.add(Medicine())
                                }
                            } else if (prescription is String && prescription.isNotEmpty()) {
                                medicines.clear()
                                medicines.addAll(prescription.split("\n").mapNotNull { line ->
                                    val parts = line.trim().split(" ", limit = 2)
                                    if (parts.size == 2) {
                                        Medicine(parts[0], parts[1])
                                    } else null
                                })
                                if (medicines.isEmpty()) medicines.add(Medicine())
                            }

                            val photos = medMap?.get("photos") as? List<*>
                            uploadedRecordPhotos = photos?.mapNotNull { photo ->
                                val photoMap = photo as? Map<*, *> ?: return@mapNotNull null
                                val id = (photoMap["id"] as? Number)?.toInt() ?: return@mapNotNull null
                                RecordPhoto(
                                    id = id,
                                    recordId = (photoMap["record_id"] as? Number)?.toInt(),
                                    patientId = (photoMap["patient_id"] as? Number)?.toInt(),
                                    source = photoMap["source"] as? String ?: "personal_photo",
                                    originalFilename = photoMap["original_filename"] as? String ?: "病案照片",
                                    storedFilename = photoMap["stored_filename"] as? String,
                                    fileUrl = photoMap["file_url"] as? String ?: "",
                                    mimeType = photoMap["mime_type"] as? String,
                                    sizeBytes = (photoMap["size_bytes"] as? Number)?.toInt(),
                                    createdAt = photoMap["created_at"] as? String
                                )
                            } ?: emptyList()
                        }

                        // 加载脉象数据 - 尝试多个来源并转换格式
                        pulseGridData.clear()

                        // 格式转换函数：将数据库格式转换为界面格式
                        fun convertPulseKey(dbKey: String): List<String> {
                            val keys = mutableListOf<String>()

                            // 解析数据库键名
                            val parts = dbKey.split("-")
                            if (parts.size < 2) return keys

                            // 确定左右手
                            val hands = when {
                                dbKey.startsWith("left-") -> listOf("左手")
                                dbKey.startsWith("right-") -> listOf("右手")
                                else -> listOf("左手", "右手") // 无前缀时，两只手都设置
                            }

                            // 确定位置（寸/关/尺）
                            val position = when {
                                dbKey.contains("cun") -> "寸"
                                dbKey.contains("guan") -> "关"
                                dbKey.contains("chi") -> "尺"
                                else -> null
                            }

                            // 确定深度（浮/中/里）
                            val depth = when {
                                dbKey.contains("fu") -> "浮"
                                dbKey.contains("zhong") -> "中"
                                dbKey.contains("chen") -> "里"
                                else -> null
                            }

                            if (position != null && depth != null) {
                                hands.forEach { hand ->
                                    keys.add("$hand-$depth-$position")
                                }
                            }

                            return keys
                        }

                        // 优先从raw_input.pulse_grid读取
                        var pulseLoaded = false
                        rawInput?.get("pulse_grid")?.let { pulseGrid: Any ->
                            val pulseMap = pulseGrid as? Map<*, *>
                            pulseMap?.forEach { (key, value) ->
                                val keyStr = key.toString()
                                val valueStr = value.toString()
                                if (valueStr.isNotEmpty() && valueStr != "不应" && keyStr != "overall_description") {
                                    // 转换键名格式
                                    val convertedKeys = convertPulseKey(keyStr)
                                    convertedKeys.forEach { convertedKey ->
                                        pulseGridData[convertedKey] = valueStr
                                        pulseLoaded = true
                                    }
                                }
                            }
                        }

                        // 如果raw_input没有，尝试从顶层pulse_grid读取
                        if (!pulseLoaded) {
                            record.data["pulse_grid"]?.let { pulseGrid: Any ->
                                val pulseMap = pulseGrid as? Map<*, *>
                                pulseMap?.forEach { (key, value) ->
                                    val keyStr = key.toString()
                                    val valueStr = value.toString()
                                    if (valueStr.isNotEmpty() && valueStr != "不应") {
                                        val convertedKeys = convertPulseKey(keyStr)
                                        convertedKeys.forEach { convertedKey ->
                                            pulseGridData[convertedKey] = valueStr
                                        }
                                    }
                                }
                            }
                        }

                        // 关闭抽屉
                        scope.launch {
                            drawerState.close()
                        }
                    }
                )
            },
            gesturesEnabled = true
        ) {
        Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF4F0E8), Color(0xFFE8F0E8), Color(0xFFFDF9F3))
                    )
                )
                .verticalScroll(rememberScrollState())
                .pointerInput(Unit) {
                    var totalHorizontalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            totalHorizontalDrag = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalHorizontalDrag += dragAmount
                        },
                        onDragCancel = {
                            totalHorizontalDrag = 0f
                        },
                        onDragEnd = {
                            when {
                                totalHorizontalDrag > 120f -> {
                                    scope.launch {
                                        drawerState.open()
                                    }
                                }
                                totalHorizontalDrag < -120f -> {
                                    showPulseDrawer = true
                                }
                            }
                            totalHorizontalDrag = 0f
                        }
                    )
                }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E4E3D)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF173F31), Color(0xFF245E48), Color(0xFF3C7057))
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "临床记录工作台",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFFF9F0)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "个人建档、跟诊录入、拍照识别和病案回看都在这里完成。",
                                color = Color(0xFFD5E8DA),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0x14FFFFFF),
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color(0x44FFFFFF))
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = "退出", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("退出")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color(0x14FFFFFF),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0x33FFFFFF))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (recordMode == "个人病案记录模式") {
                                            showTeacherDialog = true
                                        } else {
                                            recordMode = "个人病案记录模式"
                                            selectedTeacher = ""
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = Color(0xFFF1C88B), shape = CircleShape) {
                                    Icon(
                                        Icons.Default.Description,
                                        contentDescription = null,
                                        tint = Color(0xFF5A3A1E),
                                        modifier = Modifier.padding(8.dp).size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        recordMode,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        if (selectedTeacher.isNotEmpty()) "跟诊老师：$selectedTeacher" else "点击切换老师或建档模式",
                                        color = Color(0xFFD2E7DA),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        Surface(
                            color = Color(0xFFF5E6D6),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text("当前录入", color = Color(0xFF795433), fontSize = 12.sp)
                                Text(
                                    if (recordMode == "跟诊模式") "教学记录" else "正式病案",
                                    color = Color(0xFF4B321B),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x17FFFFFF), RoundedCornerShape(22.dp))
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TabButton(
                            text = "手动录入",
                            selected = inputMode == "手动录入",
                            modifier = Modifier.weight(1f),
                            onClick = { inputMode = "手动录入" }
                        )
                        TabButton(
                            text = "拍照识别",
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToPrescriptionRecognition() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 基本信息卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle("基本信息", Icons.Default.Person)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 姓名和年龄
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = patientName,
                                onValueChange = {
                                    patientName = it
                                    selectedPatientId = null
                                    showPatientSuggestions = true
                                },
                                label = { Text("患者姓名") },
                                modifier = Modifier.fillMaxWidth(),
                                supportingText = {
                                    if (recordMode == "跟诊模式" && selectedPatientId == null && patientName.isNotBlank()) {
                                        Text("跟诊模式下请从匹配结果中选择已有患者主档")
                                    }
                                }
                            )

                            if (patientSuggestionsLoading) {
                                Text(
                                    "正在匹配患者主档...",
                                    fontSize = 12.sp,
                                    color = Color(0xFF666666),
                                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                                )
                            }

                            if (showPatientSuggestions && patientSuggestions.isNotEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(4.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE0EAE1))
                                ) {
                                    Column {
                                        patientSuggestions.take(6).forEach { patient ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedPatientId = patient.id
                                                        patientName = patient.name
                                                        patientAge = patient.age?.toString() ?: ""
                                                        selectedGender = patient.gender ?: "男"
                                                        patientPhone = patient.phone ?: ""
                                                        showPatientSuggestions = false
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    patient.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    listOf(
                                                        patient.gender,
                                                        patient.age?.let { "${it}岁" },
                                                        patient.phone
                                                    ).filterNotNull().joinToString(" · "),
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF666666)
                                                )
                                            }
                                            Divider(color = Color(0xFFF1F1F1))
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = patientAge,
                            onValueChange = { patientAge = it },
                            label = { Text("年龄") },
                            modifier = Modifier.weight(1f),
                            readOnly = recordMode == "跟诊模式"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 性别选择
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("性别", fontSize = 16.sp, modifier = Modifier.width(60.dp))
                        GenderButton("男", selectedGender == "男", enabled = recordMode != "跟诊模式") { selectedGender = "男" }
                        Spacer(modifier = Modifier.width(12.dp))
                        GenderButton("女", selectedGender == "女", enabled = recordMode != "跟诊模式") { selectedGender = "女" }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 电话号码
                    OutlinedTextField(
                        value = patientPhone,
                        onValueChange = { patientPhone = it },
                        label = { Text("电话号码") },
                        trailingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = recordMode == "跟诊模式"
                    )

                    if (recordMode == "个人病案记录模式" && uploadedRecordPhotos.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF6FBF6)),
                            border = BorderStroke(1.dp, Color(0xFFDDECDD))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "病案照片已上传 ${uploadedRecordPhotos.size} 张",
                                    color = Color(0xFF1F3B24),
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    uploadedRecordPhotos.take(3).forEach { photo ->
                                        PhotoThumbnail(
                                            photo = photo,
                                            modifier = Modifier.weight(1f),
                                            onClick = { previewPhoto = photo }
                                        )
                                    }
                                    repeat(3 - uploadedRecordPhotos.take(3).size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                uploadedRecordPhotos.forEachIndexed { index, photo ->
                                    Text(
                                        "${index + 1}. ${photo.originalFilename}",
                                        fontSize = 13.sp,
                                        color = Color(0xFF5B6E5D),
                                        modifier = Modifier.clickable { previewPhoto = photo }
                                    )
                                }
                                Text(
                                    "点击缩略图或文件名可预览大图。保存病历后会自动把这些照片绑定到当前患者主档和病历记录。",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6D7C6F)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 主诉卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle("主诉", Icons.Default.Description)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = chiefComplaint,
                        onValueChange = { chiefComplaint = it },
                        label = { Text("患者主诉") },
                        placeholder = { Text("请输入患者主诉内容...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        maxLines = 5
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 舌象卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle("舌象", Icons.Default.Visibility)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = tongueCondition,
                        onValueChange = { tongueCondition = it },
                        label = { Text("舌象描述") },
                        placeholder = { Text("如：舌淡红，苔薄白") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 既往史卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle("既往史", Icons.Default.History)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = medicalHistory,
                        onValueChange = { medicalHistory = it },
                        label = { Text("既往病史") },
                        placeholder = { Text("请输入既往病史...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 中医诊断卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle("中医诊断", Icons.Default.LocalHospital)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = tcmDiagnosis,
                        onValueChange = { tcmDiagnosis = it },
                        label = { Text("诊断结果") },
                        placeholder = { Text("请输入中医诊断...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 中药录入卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle("中药处方", Icons.Default.Medication)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 药材网格布局 - 每行3个
                    for (rowStart in medicines.indices step 3) {
                        val rowEndExclusive = minOf(rowStart + 3, medicines.size)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (index in rowStart until rowEndExclusive) {
                                val medicine = medicines[index]
                                MedicineItem(
                                    medicine = medicine,
                                    herbLibrary = herbLibrary,
                                    onNameChange = { newName ->
                                        medicines[index].name = newName
                                        // 如果是最后一个且已填写，添加新的空白项
                                        if (index == medicines.lastIndex &&
                                            newName.isNotEmpty() &&
                                            medicine.dosage.isNotEmpty()) {
                                            medicines.add(Medicine())
                                        }
                                    },
                                    onDosageChange = { newDosage ->
                                        medicines[index].dosage = newDosage
                                        // 如果是最后一个且已填写，添加新的空白项
                                        if (index == medicines.lastIndex &&
                                            medicine.name.isNotEmpty() &&
                                            newDosage.isNotEmpty()) {
                                            medicines.add(Medicine())
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // 填充空白位置
                            repeat(3 - (rowEndExclusive - rowStart)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 保存按钮
            Button(
                onClick = {
                    val trimmedName = patientName.trim()
                    if (trimmedName.isEmpty()) {
                        Toast.makeText(context, "请输入患者姓名", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (recordMode == "跟诊模式" && selectedPatientId == null) {
                        Toast.makeText(context, "跟诊模式下请先选择已有患者主档", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (recordMode == "跟诊模式" && selectedTeacher.isBlank()) {
                        Toast.makeText(context, "请选择跟诊老师", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val normalizedMedicines = medicines
                        .filter { it.name.isNotBlank() || it.dosage.isNotBlank() }
                        .map { medicine ->
                            val normalizedWeight = medicine.dosage
                                .filter { ch -> ch.isDigit() || ch == '.' }
                                .ifBlank { medicine.dosage.trim() }
                            mapOf(
                                "name" to medicine.name.trim(),
                                "weight" to normalizedWeight,
                                "unit" to "g"
                            )
                        }

                    val photoPayload = uploadedRecordPhotos.map { photo ->
                        mapOf(
                            "id" to photo.id,
                            "record_id" to photo.recordId,
                            "patient_id" to photo.patientId,
                            "source" to photo.source,
                            "original_filename" to photo.originalFilename,
                            "stored_filename" to (photo.storedFilename ?: ""),
                            "file_url" to photo.fileUrl,
                            "mime_type" to (photo.mimeType ?: ""),
                            "size_bytes" to (photo.sizeBytes ?: 0),
                            "created_at" to (photo.createdAt ?: "")
                        )
                    }

                    val payload = buildMap<String, Any> {
                        put(
                            "patient_info",
                            mapOf(
                                "name" to trimmedName,
                                "age" to patientAge.trim(),
                                "gender" to selectedGender,
                                "phone" to patientPhone.trim()
                            )
                        )
                        selectedPatientId?.let { put("patient_id", it) }
                        put(
                            "medical_record",
                            mapOf(
                                "complaint" to chiefComplaint.trim(),
                                "diagnosis" to tcmDiagnosis.trim(),
                                "tongue" to tongueCondition.trim(),
                                "history" to medicalHistory.trim(),
                                "prescription" to mapOf("herbs" to normalizedMedicines),
                                "photos" to photoPayload
                            )
                        )
                        put("pulse_grid", pulseGridData.toMap())
                        put("mode", if (recordMode == "跟诊模式") "shadowing" else "personal")
                        put("teacher", selectedTeacher)
                        put("attachments", mapOf("photos" to photoPayload))
                    }

                    scope.launch {
                        isSavingRecord = true
                        repository.saveRecord(payload)
                            .onSuccess {
                                Toast.makeText(context, it.message ?: "病历保存成功", Toast.LENGTH_SHORT).show()
                                resetForm()
                            }
                            .onFailure {
                                Toast.makeText(context, it.message ?: "病历保存失败", Toast.LENGTH_LONG).show()
                            }
                        isSavingRecord = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                ),
                enabled = !isSavingRecord
            ) {
                if (isSavingRecord) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Save, contentDescription = null)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isSavingRecord) "保存中..." else "保存病历", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
        }

        // 右侧抽屉
        if (showPulseDrawer) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { showPulseDrawer = false }
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(320.dp)
                    .align(Alignment.CenterEnd)
            ) {
                PulseDrawerContent(
                    onClose = { showPulseDrawer = false },
                    pulseGridData = pulseGridData
                )
            }
        }

        // 选择跟诊老师对话框
        if (showTeacherDialog) {
            AlertDialog(
                onDismissRequest = { showTeacherDialog = false },
                title = { Text("选择跟诊老师") },
                text = {
                    Column {
                        when {
                            practitionersLoading -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                            practitionersError != null -> {
                                Text(
                                    text = practitionersError ?: "加载跟诊老师失败",
                                    color = Color.Red,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(onClick = { loadPractitioners() }) {
                                    Text("重新加载")
                                }
                            }
                            practitioners.isEmpty() -> {
                                Text(
                                    text = "数据库中暂无跟诊老师",
                                    color = Color(0xFF666666),
                                    fontSize = 14.sp
                                )
                            }
                            else -> {
                                practitioners.forEach { practitioner ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedTeacher = practitioner.name
                                                recordMode = "跟诊模式"
                                                showTeacherDialog = false
                                            }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(practitioner.name, fontSize = 16.sp)
                                            Text(
                                                text = if (practitioner.role == "teacher") "跟诊老师" else practitioner.role,
                                                fontSize = 12.sp,
                                                color = Color(0xFF777777)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showTeacherDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }

        previewPhoto?.let { photo ->
            Dialog(onDismissRequest = { previewPhoto = null }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            photo.originalFilename,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F3B24)
                        )
                        Image(
                            painter = rememberAsyncImagePainter(resolvePhotoUrl(photo)),
                            contentDescription = photo.originalFilename,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp)
                                .background(Color(0xFFF4F7F4), RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Fit
                        )
                        TextButton(
                            onClick = { previewPhoto = null },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("关闭")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFFFFFCF7) else Color.Transparent,
            contentColor = if (selected) Color(0xFF1F5A45) else Color(0xFFE1F0E4)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionTitle(title: String, icon: ImageVector) {
    TcmSectionHeader(title = title, icon = icon)
}

@Composable
fun GenderButton(text: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF1F5A45) else Color(0xFFF2ECE2),
            contentColor = if (selected) Color.White else Color(0xFF635D52)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = Modifier.width(88.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MedicineItem(
    medicine: Medicine,
    herbLibrary: HerbStandardLibrary,
    onNameChange: (String) -> Unit,
    onDosageChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nameFocused by remember { mutableStateOf(false) }
    var dismissSuggestions by remember { mutableStateOf(false) }
    var localName by remember(medicine) { mutableStateOf(medicine.name) }
    var suggestions by remember { mutableStateOf<List<com.tcm.clinical.data.local.HerbSearchEntry>>(emptyList()) }
    LaunchedEffect(medicine.name) {
        if (medicine.name != localName) {
            localName = medicine.name
        }
        dismissSuggestions = false
    }
    val trimmedName = localName.trim()
    val isAsciiQuery = trimmedName.all { it.code < 128 }
    val shouldSuggest = if (isAsciiQuery) trimmedName.length >= 2 else trimmedName.isNotEmpty()
    LaunchedEffect(trimmedName) {
        suggestions = if (!shouldSuggest) {
            emptyList()
        } else {
            delay(if (isAsciiQuery) 120 else 80)
            herbLibrary.search(trimmedName)
        }
    }
    val expanded = suggestions.isNotEmpty() && shouldSuggest && !dismissSuggestions && (nameFocused || trimmedName.length >= 2)

    Box(modifier = modifier) {
        Card(
            modifier = Modifier.height(50.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)),
            elevation = CardDefaults.cardElevation(0.dp),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDAD2C3))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = localName,
                    onValueChange = {
                        localName = it
                        dismissSuggestions = false
                        onNameChange(it)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { nameFocused = it.isFocused },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        color = if (localName.isEmpty()) Color(0xFF999999) else Color.Black
                    ),
                    decorationBox = { innerTextField ->
                        if (localName.isEmpty()) {
                            Text(
                                "药名/首字母",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 13.sp,
                                color = Color(0xFF999999)
                            )
                        }
                        innerTextField()
                    }
                )

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(20.dp)
                        .background(Color(0xFFE0D7CA))
                )

                Spacer(modifier = Modifier.width(4.dp))

                BasicTextField(
                    value = medicine.dosage,
                    onValueChange = onDosageChange,
                    modifier = Modifier.width(22.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        color = if (medicine.dosage.isEmpty()) Color(0xFF999999) else Color.Black
                    ),
                    decorationBox = { innerTextField ->
                        if (medicine.dosage.isEmpty()) {
                            Text(
                                "0",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 13.sp,
                                color = Color(0xFF999999)
                            )
                        }
                        innerTextField()
                    }
                )

                Spacer(modifier = Modifier.width(2.dp))

                Text(
                    "g",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 13.sp,
                    color = Color.Black
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { dismissSuggestions = true },
            modifier = Modifier
                .heightIn(max = 280.dp)
                .background(Color(0xFFFFFCF7), RoundedCornerShape(18.dp))
        ) {
            suggestions.forEach { entry ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(entry.displayName, fontSize = 14.sp, color = Color.Black)
                            val hint = if (entry.isAlias) {
                                "标准名：${entry.standardName}"
                            } else {
                                entry.initials
                            }
                            if (hint.isNotBlank()) {
                                Text(
                                    hint,
                                    fontSize = 11.sp,
                                    color = Color(0xFF6D7C6F)
                                )
                            }
                        }
                    },
                    onClick = {
                        localName = entry.displayName
                        onNameChange(entry.displayName)
                        dismissSuggestions = true
                    }
                )
            }
        }
    }
}

@Composable
fun PhotoThumbnail(
    photo: RecordPhoto,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(82.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDDECDD))
    ) {
        Image(
            painter = rememberAsyncImagePainter(resolvePhotoUrl(photo)),
            contentDescription = photo.originalFilename,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

fun resolvePhotoUrl(photo: RecordPhoto): String {
    return if (photo.fileUrl.startsWith("http://") || photo.fileUrl.startsWith("https://")) {
        photo.fileUrl
    } else {
        "${RetrofitClient.SERVER_BASE_URL}${photo.fileUrl}"
    }
}

@Composable
fun DrawerContent(onRecordSelected: (MedicalRecord) -> Unit = {}) {
    val repository = remember { TcmRepository() }
    var patients by remember { mutableStateOf<List<Patient>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    // 展开的患者ID
    var expandedPatientId by remember { mutableStateOf<Int?>(null) }
    // 患者的就诊记录
    val patientRecords = remember { mutableStateMapOf<Int, List<MedicalRecord>>() }
    val loadingRecords = remember { mutableStateMapOf<Int, Boolean>() }

    // 加载患者数据
    fun loadPatients() {
        scope.launch {
            isLoading = true
            errorMessage = null

            val result = if (startDate.isNotEmpty() || endDate.isNotEmpty()) {
                repository.getPatientsByDate(startDate.ifEmpty { null }, endDate.ifEmpty { null })
            } else if (searchQuery.isNotEmpty()) {
                repository.getPatients(searchQuery)
            } else {
                repository.getPatients()
            }

            result.onSuccess {
                patients = it
            }.onFailure {
                errorMessage = it.message ?: "加载失败"
            }
            isLoading = false
        }
    }

    // 加载患者的就诊记录
    fun loadPatientRecords(patientId: Int) {
        scope.launch {
            loadingRecords[patientId] = true
            val result = repository.getPatientRecords(patientId)
            result.onSuccess {
                patientRecords[patientId] = it
            }.onFailure {
                // 加载失败，显示空列表
                patientRecords[patientId] = emptyList()
            }
            loadingRecords[patientId] = false
        }
    }

    // 初始加载
    LaunchedEffect(Unit) {
        loadPatients()
    }

    // 搜索或日期变化时重新加载
    LaunchedEffect(searchQuery, startDate, endDate) {
        loadPatients()
    }

    if (showDatePicker) {
        DateRangePickerDialog(
            onDismiss = { showDatePicker = false },
            onConfirm = { start, end ->
                startDate = start
                endDate = end
                showDatePicker = false
            }
        )
    }

    ModalDrawerSheet(
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // 标题栏
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF4CAF50))
                    .padding(16.dp)
            ) {
                Text(
                    "患者列表",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // 时间范围选择
                Text(
                    "按时间搜索",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF666666)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 日期范围显示按钮
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF666666)
                    )
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (startDate.isEmpty() && endDate.isEmpty()) {
                            "选择日期范围"
                        } else {
                            "$startDate - $endDate"
                        },
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 搜索框
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜索姓名或手机号", fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Divider()

                Spacer(modifier = Modifier.height(16.dp))

                // 患者列表标题
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (startDate.isNotEmpty() || endDate.isNotEmpty()) {
                            "日期范围内患者"
                        } else if (searchQuery.isNotEmpty()) {
                            "搜索结果"
                        } else {
                            "所有患者"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 错误提示
                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // 患者列表
                if (patients.isEmpty() && !isLoading) {
                    Text(
                        "暂无患者数据",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    patients.forEach { patient ->
                        PatientListItemWithRecords(
                            patient = patient,
                            isExpanded = expandedPatientId == patient.id,
                            records = patientRecords[patient.id] ?: emptyList(),
                            isLoadingRecords = loadingRecords[patient.id] ?: false,
                            onToggleExpand = {
                                if (expandedPatientId == patient.id) {
                                    expandedPatientId = null
                                } else {
                                    expandedPatientId = patient.id
                                    if (!patientRecords.containsKey(patient.id)) {
                                        loadPatientRecords(patient.id)
                                    }
                                }
                            },
                            onRecordClick = { record ->
                                onRecordSelected(record)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PatientListItemWithRecords(
    patient: Patient,
    isExpanded: Boolean,
    records: List<MedicalRecord>,
    isLoadingRecords: Boolean,
    onToggleExpand: () -> Unit,
    onRecordClick: (MedicalRecord) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 患者基本信息
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        patient.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        if (patient.gender != null) {
                            Text(
                                patient.gender,
                                fontSize = 13.sp,
                                color = Color(0xFF666666)
                            )
                            if (patient.age != null) {
                                Text(
                                    " · ",
                                    fontSize = 13.sp,
                                    color = Color(0xFF666666)
                                )
                            }
                        }
                        if (patient.age != null) {
                            Text(
                                "${patient.age}岁",
                                fontSize = 13.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                    if (patient.phone != null && patient.phone.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            patient.phone,
                            fontSize = 12.sp,
                            color = Color(0xFF999999)
                        )
                    }
                }
                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "收起" else "展开",
                    tint = Color(0xFF4CAF50)
                )
            }

            // 就诊记录列表
            if (isExpanded) {
                Divider(color = Color(0xFFE0E0E0))

                if (isLoadingRecords) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                } else if (records.isEmpty()) {
                    Text(
                        "暂无就诊记录",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        records.forEach { record ->
                            RecordListItem(
                                record = record,
                                onClick = { onRecordClick(record) }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecordListItem(record: MedicalRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    record.visitDate,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4CAF50)
                )
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "查看",
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF999999)
                )
            }
            if (record.complaint != null && record.complaint.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    record.complaint,
                    fontSize = 12.sp,
                    color = Color(0xFF666666),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun PatientListItem(name: String, phone: String, age: String, gender: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    if (gender.isNotEmpty()) {
                        Text(
                            gender,
                            fontSize = 13.sp,
                            color = Color(0xFF666666)
                        )
                        if (age.isNotEmpty()) {
                            Text(
                                " · ",
                                fontSize = 13.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                    if (age.isNotEmpty()) {
                        Text(
                            "${age}岁",
                            fontSize = 13.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }
                if (phone.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        phone,
                        fontSize = 12.sp,
                        color = Color(0xFF999999)
                    )
                }
            }
        }
    }
}

@Composable
fun DateRangePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var selectedStartDate by remember { mutableStateOf("") }
    var selectedEndDate by remember { mutableStateOf("") }
    var currentMonth by remember { mutableStateOf(java.time.LocalDate.now()) }
    var selectingStart by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("选择日期范围", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 显示选中的日期范围
                if (selectedStartDate.isNotEmpty() || selectedEndDate.isNotEmpty()) {
                    Text(
                        "${selectedStartDate.ifEmpty { "____-__-__" }} 至 ${selectedEndDate.ifEmpty { "____-__-__" }}",
                        color = Color(0xFF4CAF50),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // 提示文字
                Text(
                    if (selectingStart) "请选择开始日期" else "请选择结束日期",
                    fontSize = 13.sp,
                    color = Color(0xFF666666)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 月份导航
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        currentMonth = currentMonth.minusMonths(1)
                    }) {
                        Icon(Icons.Default.KeyboardArrowLeft, "上个月")
                    }

                    Text(
                        "${currentMonth.year}年${currentMonth.monthValue}月",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    IconButton(onClick = {
                        currentMonth = currentMonth.plusMonths(1)
                    }) {
                        Icon(Icons.Default.KeyboardArrowRight, "下个月")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 星期标题
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("日", "一", "二", "三", "四", "五", "六").forEach { day ->
                        Text(
                            day,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 12.sp,
                            color = Color(0xFF999999)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 日历网格
                CalendarGrid(
                    currentMonth = currentMonth,
                    selectedStartDate = selectedStartDate,
                    selectedEndDate = selectedEndDate,
                    onDateSelected = { date ->
                        if (selectingStart) {
                            selectedStartDate = date
                            selectedEndDate = ""
                            selectingStart = false
                        } else {
                            selectedEndDate = date
                            selectingStart = true
                        }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (selectedStartDate.isNotEmpty() && selectedEndDate.isNotEmpty()) {
                        onConfirm(selectedStartDate, selectedEndDate)
                    }
                },
                enabled = selectedStartDate.isNotEmpty() && selectedEndDate.isNotEmpty()
            ) {
                Text("确定", color = Color(0xFF4CAF50))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color(0xFF666666))
            }
        }
    )
}

@Composable
fun CalendarGrid(
    currentMonth: java.time.LocalDate,
    selectedStartDate: String,
    selectedEndDate: String,
    onDateSelected: (String) -> Unit
) {
    val firstDayOfMonth = currentMonth.withDayOfMonth(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = currentMonth.lengthOfMonth()

    Column {
        var dayCounter = 1
        repeat(6) { week ->
            if (dayCounter <= daysInMonth) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(7) { dayOfWeek ->
                        val shouldShowDay = if (week == 0) {
                            dayOfWeek >= firstDayOfWeek && dayCounter <= daysInMonth
                        } else {
                            dayCounter <= daysInMonth
                        }

                        if (shouldShowDay) {
                            val dateStr = String.format(
                                "%04d-%02d-%02d",
                                currentMonth.year,
                                currentMonth.monthValue,
                                dayCounter
                            )
                            val isSelected = dateStr == selectedStartDate || dateStr == selectedEndDate
                            val isInRange = if (selectedStartDate.isNotEmpty() && selectedEndDate.isNotEmpty()) {
                                dateStr >= selectedStartDate && dateStr <= selectedEndDate
                            } else false

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(
                                        if (isInRange) Color(0xFFE8F5E9) else Color.Transparent
                                    )
                                    .clickable { onDateSelected(dateStr) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(
                                                Color(0xFF4CAF50),
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            dayCounter.toString(),
                                            color = Color.White,
                                            fontSize = 14.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        dayCounter.toString(),
                                        fontSize = 14.sp,
                                        color = if (isInRange) Color(0xFF4CAF50) else Color.Black
                                    )
                                }
                            }
                            dayCounter++
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PulseDrawerContent(onClose: () -> Unit, pulseGridData: SnapshotStateMap<String, String>) {
    var selectedHand by remember { mutableStateOf("左手") }
    var pulseDescription by remember { mutableStateOf("") }
    var showInputDialog by remember { mutableStateOf(false) }
    var selectedCell by remember { mutableStateOf("") }
    var cellInput by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF4CAF50))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "脉诊九宫格",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onClose,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text("完成", fontSize = 16.sp)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // 左右手切换
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TabButton(
                        text = "左手",
                        selected = selectedHand == "左手",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedHand = "左手" }
                    )
                    TabButton(
                        text = "右手",
                        selected = selectedHand == "右手",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedHand = "右手" }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 九宫格表格
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE0E0E0))
                ) {
                    // 表头
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFF5F5F5))
                                .border(0.5.dp, Color(0xFFE0E0E0))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("", fontSize = 14.sp)
                        }
                        listOf("寸", "关", "尺").forEach { position ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF5F5F5))
                                    .border(0.5.dp, Color(0xFFE0E0E0))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(position, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    // 表格行
                    listOf("浮", "中", "里").forEach { depth ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF5F5F5))
                                    .border(0.5.dp, Color(0xFFE0E0E0))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(depth, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            listOf("寸", "关", "尺").forEach { position ->
                                val key = "$selectedHand-$depth-$position"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .background(Color.White)
                                        .border(0.5.dp, Color(0xFFE0E0E0))
                                        .clickable {
                                            selectedCell = key
                                            cellInput = pulseGridData[key] ?: ""
                                            showInputDialog = true
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        pulseGridData[key] ?: "",
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 脉象描述
                Text(
                    "脉象描述",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF666666)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = pulseDescription,
                    onValueChange = { pulseDescription = it },
                    placeholder = { Text("请输入脉象描述...", fontSize = 14.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(16.dp))

                // AI 智能评价
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "AI 智能评价",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF666666)
                    )
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("生成评价", fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Text(
                        "AI 评价内容将显示在这里...",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp,
                        color = Color(0xFF999999)
                    )
                }
            }
        }

        // 输入对话框
        if (showInputDialog) {
            AlertDialog(
                onDismissRequest = { showInputDialog = false },
                title = { Text("输入脉象") },
                text = {
                    OutlinedTextField(
                        value = cellInput,
                        onValueChange = { cellInput = it },
                        placeholder = { Text("请输入脉象特征...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pulseGridData[selectedCell] = cellInput
                            showInputDialog = false
                        }
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showInputDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
    }
}
