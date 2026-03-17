package com.tcm.clinical.ui.screen.prescription

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.gson.Gson
import com.tcm.clinical.data.api.RetrofitClient
import com.tcm.clinical.data.local.HerbStandardLibrary
import com.tcm.clinical.ui.screen.home.Medicine
import com.tcm.clinical.ui.screen.home.MedicineItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import android.graphics.BitmapFactory
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import com.tcm.clinical.data.model.RecordPhoto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionRecognitionScreen(
    onBack: () -> Unit,
    onApplyToHome: (PrescriptionImportData) -> Unit
) {
    val context = LocalContext.current
    val herbLibrary = remember { HerbStandardLibrary.get(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var recognizedName by remember { mutableStateOf("") }
    var recognizedGender by remember { mutableStateOf("") }
    var recognizedAge by remember { mutableStateOf("") }
    var recognizedDate by remember { mutableStateOf("") }
    var recognizedDiagnosis by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    val medicines = remember { mutableStateListOf<Medicine>() }
    var boxes by remember { mutableStateOf<List<SelectionBox>>(emptyList()) }
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragCurrent by remember { mutableStateOf<Offset?>(null) }
    var isRecognizing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var recognizeMethod by remember { mutableStateOf("") }
    var recognizeProvider by remember { mutableStateOf("") }
    var recognizeModel by remember { mutableStateOf("") }
    var recognizeCropStrategy by remember { mutableStateOf("") }
    var selectedImageSize by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
        selectedImageSize = uri?.let { loadImageSize(context, it) }
        recognizedName = ""
        recognizedGender = ""
        recognizedAge = ""
        recognizedDate = ""
        recognizedDiagnosis = ""
        experience = ""
        medicines.clear()
        boxes = emptyList()
        dragStart = null
        dragCurrent = null
        recognizeMethod = ""
        recognizeProvider = ""
        recognizeModel = ""
        recognizeCropStrategy = ""
    }

    Scaffold(
        containerColor = Color(0xFFF4F0E8),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("处方拍照识别", style = MaterialTheme.typography.titleLarge)
                        Text("裁剪、识别、框药、回填主页", fontSize = 11.sp, color = Color(0xFFDCE9E0))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1F5A45),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF4F0E8), Color(0xFFE5EEE4), Color(0xFFFDF9F3))
                    )
                ),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1F5A45)),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "新页面与 Web 版同步：先上传处方图片，识别患者信息，再手动框选每味中药。每画一个框，下方会自动新增一个与主页一致的药物录入组件。",
                            color = Color(0xFFE0ECE5)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { galleryLauncher.launch("image/*") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFCF7), contentColor = Color(0xFF1F5A45)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("选择图片")
                            }
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x55FFFFFF))
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("拍照上传")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PrescriptionCanvas(
                            imageUri = selectedImageUri,
                            imageSize = selectedImageSize,
                            boxes = boxes,
                            draftStart = dragStart,
                            draftCurrent = dragCurrent,
                            onDraftStart = { dragStart = it; dragCurrent = it },
                            onDraftMove = { dragCurrent = it },
                            onDraftEnd = { start, end ->
                                val normalized = toFreeformSelectionBox(start, end)
                                if (normalized.width > 0.05f && normalized.height > 0.05f) {
                                    boxes = boxes + SelectionBox(
                                        id = System.currentTimeMillis(),
                                        x = normalized.x,
                                        y = normalized.y,
                                        width = normalized.width,
                                        height = normalized.height
                                    )
                                    medicines.add(Medicine())
                                }
                                dragStart = null
                                dragCurrent = null
                            },
                            onDeleteBox = { index ->
                                boxes = boxes.toMutableList().also { it.removeAt(index) }
                                if (index in medicines.indices) medicines.removeAt(index)
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "在图片上按住并拖动即可框选一味中药，删除框会同步删除对应药物录入项。",
                            fontSize = 12.sp,
                            color = Color(0xFF6D7C6F)
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val uri = selectedImageUri ?: return@Button
                            scope.launch {
                                isRecognizing = true
                                val result = recognizePrescription(context, uri)
                                isRecognizing = false
                                result.onSuccess { response ->
                                    recognizedName = response.patientInfo?.name.orEmpty()
                                    recognizedGender = response.patientInfo?.gender.orEmpty()
                                    recognizedAge = response.patientInfo?.age.orEmpty()
                                    recognizedDate = response.patientInfo?.date.orEmpty()
                                    recognizedDiagnosis = response.patientInfo?.diagnosis.orEmpty()
                                    recognizeMethod = response.method.orEmpty()
                                    recognizeProvider = response.provider.orEmpty()
                                    recognizeModel = response.model.orEmpty()
                                    recognizeCropStrategy = response.cropStrategy.orEmpty()
                                }.onFailure {
                                    snackbarHostState.showSnackbar(it.message ?: "识别失败")
                                }
                            }
                        },
                        enabled = selectedImageUri != null && !isRecognizing,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        if (isRecognizing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isRecognizing) "识别中..." else "识别患者信息")
                    }

                    OutlinedButton(
                        onClick = {
                            selectedImageUri = null
                            recognizedName = ""
                            recognizedGender = ""
                            recognizedAge = ""
                            recognizedDate = ""
                            recognizedDiagnosis = ""
                            experience = ""
                            medicines.clear()
                            boxes = emptyList()
                            dragStart = null
                            dragCurrent = null
                            recognizeMethod = ""
                            recognizeProvider = ""
                            recognizeModel = ""
                            recognizeCropStrategy = ""
                        }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("重新上传")
                    }
                }
                if (recognizeMethod.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "识别方式: $recognizeMethod | provider: ${recognizeProvider.ifBlank { "-" }} | model: ${recognizeModel.ifBlank { "-" }}",
                        fontSize = 12.sp,
                        color = Color(0xFF6D7C6F)
                    )
                    if (recognizeCropStrategy.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "裁剪策略: $recognizeCropStrategy",
                            fontSize = 12.sp,
                            color = Color(0xFF6D7C6F)
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)), shape = RoundedCornerShape(28.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader("患者信息", Icons.Default.NoteAdd)
                        OutlinedTextField(value = recognizedName, onValueChange = { recognizedName = it }, label = { Text("姓名") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(value = recognizedGender, onValueChange = { recognizedGender = it }, label = { Text("性别") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = recognizedAge, onValueChange = { recognizedAge = it }, label = { Text("年龄") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = recognizedDate, onValueChange = { recognizedDate = it }, label = { Text("就诊日期") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = recognizedDiagnosis, onValueChange = { recognizedDiagnosis = it }, label = { Text("主诉") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = experience,
                            onValueChange = { experience = it },
                            label = { Text("跟诊心得") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                    }
                }
            }

            if (boxes.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)), shape = RoundedCornerShape(28.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader("药物标注 (${boxes.size} 味)", Icons.Default.LocalPharmacy)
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
                                            },
                                            onDosageChange = { newDosage ->
                                                medicines[index].dosage = newDosage
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - (rowEndExclusive - rowStart)) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                val uploadedPhoto = selectedImageUri?.let { uri ->
                                    uploadRecordPhoto(context, uri).getOrElse {
                                        snackbarHostState.showSnackbar(it.message ?: "病案照片上传失败")
                                        return@launch
                                    }
                                }
                                onApplyToHome(
                                    PrescriptionImportData(
                                        patientName = recognizedName,
                                        patientGender = recognizedGender,
                                        patientAge = recognizedAge,
                                        diagnosis = recognizedDiagnosis,
                                        experience = experience,
                                        medicines = medicines.filter { it.name.isNotBlank() || it.dosage.isNotBlank() }.toList(),
                                        uploadedPhoto = uploadedPhoto
                                    )
                                )
                                onBack()
                            }
                        },
                        enabled = recognizedName.isNotBlank() || medicines.any { it.name.isNotBlank() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("填入主页")
                    }
                    OutlinedButton(
                        onClick = {
                            val uri = selectedImageUri ?: return@OutlinedButton
                            scope.launch {
                                isSaving = true
                                val result = saveAnnotation(
                                    context = context,
                                    uri = uri,
                                    name = recognizedName,
                                    gender = recognizedGender,
                                    age = recognizedAge,
                                    date = recognizedDate,
                                    diagnosis = recognizedDiagnosis,
                                    experience = experience,
                                    medicines = medicines.toList(),
                                    boxes = boxes,
                                    modelProvider = recognizeProvider,
                                    modelName = recognizeModel,
                                    cropStrategy = recognizeCropStrategy
                                )
                                isSaving = false
                                snackbarHostState.showSnackbar(
                                    result.fold(
                                        onSuccess = { it.message ?: "标注已保存" },
                                        onFailure = { it.message ?: "保存标注失败" }
                                    )
                                )
                            }
                        },
                        enabled = selectedImageUri != null && !isSaving
                    ) {
                        Text(if (isSaving) "保存中..." else "保存标注")
                    }
                }
            }
        }
    }
}

@Composable
private fun PrescriptionCanvas(
    imageUri: Uri?,
    imageSize: Pair<Int, Int>?,
    boxes: List<SelectionBox>,
    draftStart: Offset?,
    draftCurrent: Offset?,
    onDraftStart: (Offset) -> Unit,
    onDraftMove: (Offset) -> Unit,
    onDraftEnd: (Offset, Offset) -> Unit,
    onDeleteBox: (Int) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .background(Color(0xFFF5F8F5), RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFFD7E5D8), RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        val boxWidth = maxWidth
        val boxHeight = maxHeight
        val imageFrame = remember(imageSize, boxWidth, boxHeight) {
            calculateImageFrame(imageSize, boxWidth, boxHeight)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .offset(x = imageFrame.left, y = imageFrame.top)
                    .width(imageFrame.width)
                    .height(imageFrame.height)
                    .pointerInput(imageUri, boxes, imageSize) {
                        awaitPointerEventScope {
                            while (true) {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val start = Offset(
                                    x = (down.position.x / size.width).coerceIn(0f, 1f),
                                    y = (down.position.y / size.height).coerceIn(0f, 1f)
                                )
                                var current = start
                                onDraftStart(start)

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull() ?: break

                                    if (!change.pressed) {
                                        onDraftEnd(start, current)
                                        break
                                    }

                                    if (change.positionChanged()) {
                                        current = Offset(
                                            x = (change.position.x / size.width).coerceIn(0f, 1f),
                                            y = (change.position.y / size.height).coerceIn(0f, 1f)
                                        )
                                        onDraftMove(current)
                                        change.consume()
                                    }
                                }
                            }
                        }
                }
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "处方图片",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(72.dp), tint = Color(0xFFAAC7AF))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("请选择处方图片后开始框选", color = Color(0xFF708070))
                    }
                }
            }

            boxes.forEachIndexed { index, box ->
                SelectionBoxOverlay(
                    index = index,
                    box = box,
                    frame = imageFrame,
                    onDelete = { onDeleteBox(index) }
                )
            }

            if (draftStart != null && draftCurrent != null) {
                val normalized = toFreeformSelectionBox(draftStart, draftCurrent)
                SelectionBoxOverlay(
                    index = boxes.size,
                    box = SelectionBox(-1, normalized.x, normalized.y, normalized.width, normalized.height),
                    frame = imageFrame,
                    onDelete = {},
                    isDraft = true
                )
            }
        }
    }
}

@Composable
private fun SelectionBoxOverlay(
    index: Int,
    box: SelectionBox,
    frame: ImageFrame,
    onDelete: () -> Unit,
    isDraft: Boolean = false
) {
    Box(
        modifier = Modifier
            .padding(
                start = frame.left + frame.width * box.x,
                top = frame.top + frame.height * box.y
            )
            .width(frame.width * box.width)
            .height(frame.height * box.height)
            .border(
                width = if (isDraft) 1.dp else 2.dp,
                color = if (isDraft) Color(0xFFE57373) else Color(0xFFD32F2F),
                shape = RoundedCornerShape(8.dp)
            )
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp)
                .offset(y = (-10).dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White
        ) {
            Text(
                text = "${index + 1}",
                color = Color(0xFFD32F2F),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
        if (!isDraft) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 10.dp)
                    .offset(y = (-10).dp)
                    .clickable(onClick = onDelete),
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.92f)
            ) {
                Text(
                    text = "×",
                    color = Color(0xFFC62828),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

private fun toFreeformSelectionBox(start: Offset, end: Offset): SelectionBox {
    val left = min(start.x, end.x)
    val top = min(start.y, end.y)
    val width = abs(end.x - start.x)
    val height = abs(end.y - start.y)
    return SelectionBox(
        id = -1,
        x = left.coerceIn(0f, 1f),
        y = top.coerceIn(0f, 1f),
        width = width.coerceIn(0f, 1f - left.coerceIn(0f, 1f)),
        height = height.coerceIn(0f, 1f - top.coerceIn(0f, 1f))
    )
}

private data class ImageFrame(
    val left: Dp,
    val top: Dp,
    val width: Dp,
    val height: Dp
)

private fun calculateImageFrame(imageSize: Pair<Int, Int>?, containerWidth: Dp, containerHeight: Dp): ImageFrame {
    if (imageSize == null || imageSize.first <= 0 || imageSize.second <= 0) {
        return ImageFrame(0.dp, 0.dp, containerWidth, containerHeight)
    }
    val imageAspect = imageSize.first.toFloat() / imageSize.second.toFloat()
    val containerAspect = containerWidth.value / containerHeight.value
    return if (imageAspect > containerAspect) {
        val renderedHeight = containerWidth.value / imageAspect
        val top = (containerHeight.value - renderedHeight) / 2f
        ImageFrame(0.dp, top.dp, containerWidth, renderedHeight.dp)
    } else {
        val renderedWidth = containerHeight.value * imageAspect
        val left = (containerWidth.value - renderedWidth) / 2f
        ImageFrame(left.dp, 0.dp, renderedWidth.dp, containerHeight)
    }
}

private fun loadImageSize(context: Context, uri: Uri): Pair<Int, Int>? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(input, null, options)
            if (options.outWidth > 0 && options.outHeight > 0) {
                options.outWidth to options.outHeight
            } else {
                null
            }
        }
    }.getOrNull()
}

@Composable
private fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color(0xFF2E7D32))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

private suspend fun recognizePrescription(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("无法读取图片")
        val body = bytes.toRequestBody("image/*".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", "prescription.jpg", body)
        val response = RetrofitClient.apiService.recognizePrescription(part)
        if (!response.isSuccessful || response.body() == null) {
            val errorBody = response.errorBody()?.string()
            error(errorBody ?: "识别失败: ${response.code()}")
        }
        response.body()!!
    }
}

private suspend fun saveAnnotation(
    context: Context,
    uri: Uri,
    name: String,
    gender: String,
    age: String,
    date: String,
    diagnosis: String,
    experience: String,
    medicines: List<Medicine>,
    boxes: List<SelectionBox>,
    modelProvider: String,
    modelName: String,
    cropStrategy: String
) = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("无法读取图片")
        val imageSize = loadImageSize(context, uri)
        val fileBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val extension = when (mimeType.lowercase()) {
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            "image/bmp" -> ".bmp"
            else -> ".jpg"
        }
        val cropRatio = cropStrategy.removePrefix("top_").toFloatOrNull()?.div(100f) ?: 0.28f
        val filePart = MultipartBody.Part.createFormData("file", "annotation$extension", fileBody)
        val annotationsJson = Gson().toJson(
            mapOf(
                "image_info" to mapOf(
                    "width" to (imageSize?.first ?: 0),
                    "height" to (imageSize?.second ?: 0),
                    "mime_type" to mimeType,
                    "source" to "android_app"
                ),
                "patient_info" to mapOf(
                    "name" to name,
                    "gender" to gender,
                    "age" to age,
                    "date" to date,
                    "chief_complaint" to diagnosis,
                    "diagnosis" to diagnosis
                ),
                "patient_info_region" to mapOf(
                    "x" to 0f,
                    "y" to 0f,
                    "w" to 1f,
                    "h" to cropRatio,
                    "coord_type" to "normalized"
                ),
                "experience" to experience,
                "model_info" to mapOf(
                    "provider" to modelProvider,
                    "model" to modelName,
                    "crop_strategy" to cropStrategy
                ),
                "medicine_boxes" to boxes.mapIndexed { index, box ->
                    mapOf(
                        "seq" to index + 1,
                        "x" to box.x,
                        "y" to box.y,
                        "w" to box.width,
                        "h" to box.height,
                        "name" to medicines.getOrNull(index)?.name.orEmpty(),
                        "dosage" to medicines.getOrNull(index)?.dosage.orEmpty()
                    )
                }
            )
        )
        val response = RetrofitClient.apiService.savePrescriptionAnnotation(
            filePart,
            annotationsJson.toRequestBody("text/plain".toMediaTypeOrNull())
        )
        if (!response.isSuccessful || response.body() == null) {
            val errorBody = response.errorBody()?.string()
            error(errorBody ?: "保存失败: ${response.code()}")
        }
        response.body()!!
    }
}

private suspend fun uploadRecordPhoto(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("无法读取图片")
        val fileBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
        val filePart = MultipartBody.Part.createFormData("file", "record-photo.jpg", fileBody)
        val response = RetrofitClient.apiService.uploadRecordPhoto(
            filePart,
            "prescription_capture".toRequestBody("text/plain".toMediaTypeOrNull())
        )
        if (!response.isSuccessful || response.body() == null) {
            val errorBody = response.errorBody()?.string()
            error(errorBody ?: "上传病案照片失败: ${response.code()}")
        }
        response.body()!!.photo
    }
}
