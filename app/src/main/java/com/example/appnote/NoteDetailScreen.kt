package com.example.appnote

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(viewModel: NoteViewModel, note: Note?, onBack: () -> Unit) {
    val context = LocalContext.current
    val isEditMode = note != null
    val isAdmin = viewModel.isAdmin.value

    var title by remember { mutableStateOf(note?.title ?: "") }
    var decription by remember { mutableStateOf(note?.decription ?: "") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    // TRẠNG THÁI HIỆN DIALOG XÁC NHẬN XÓA
    var showDeleteDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> imageUri = uri }

    Scaffold(
        topBar = {
            TopAppBar(
                // ĐỔI TIÊU ĐỀ CHO ĐỒNG BỘ TIẾNG VIỆT
                title = { Text(if (isEditMode) "Chi tiết Ghi chú" else "Thêm mới Ghi chú", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                // ĐƯA NÚT XÓA LÊN TRÊN CÙNG BÊN PHẢI (CHỈ HIỆN KHI LÀ ADMIN VÀ ĐANG SỬA)
                actions = {
                    if (isAdmin && isEditMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa")
                        }
                    }
                },
                // MÀU XANH ĐẬM ĐỒNG BỘ VỚI NOTELISTSCREEN
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D47A1),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // MỤC HÌNH ẢNH
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                val displayModel = imageUri ?: note?.file.takeIf { it?.isNotEmpty() == true }
                if (displayModel != null) {
                    AsyncImage(
                        model = displayModel,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(Color.LightGray), contentAlignment = Alignment.Center) {
                        Text("Chưa có hình ảnh", color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isAdmin) {
                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1))
                ) {
                    Text(if (imageUri != null) "Thay đổi ảnh khác" else "Chọn ảnh từ thiết bị")
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                Text(
                    "Chế độ xem (Chỉ Admin mới có quyền chỉnh sửa)",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Ô NHẬP TIÊU ĐỀ
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tiêu đề (Title)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isAdmin,
                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ô NHẬP MÔ TẢ
            OutlinedTextField(
                value = decription,
                onValueChange = { decription = it },
                label = { Text("Mô tả (Decription)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isAdmin,
                minLines = 5,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // NÚT LƯU CẬP NHẬT (CHỈ ADMIN THẤY)
            if (isAdmin) {
                if (isUploading) {
                    CircularProgressIndicator(color = Color(0xFF0D47A1))
                } else {
                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                isUploading = true
                                viewModel.saveNote(
                                    context = context,
                                    existingId = note?.id,
                                    title = title,
                                    decription = decription,
                                    newImageUri = imageUri,
                                    oldImageUrl = note?.file ?: ""
                                ) {
                                    isUploading = false
                                    onBack()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1))
                    ) {
                        Text(if (isEditMode) "CẬP NHẬT GHI CHÚ" else "LƯU GHI CHÚ MỚI", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // HỘP THOẠI XÁC NHẬN XÓA
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Xác nhận xóa") },
                text = { Text("Bạn có chắc chắn muốn xóa ghi chú này không?") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        onClick = {
                            viewModel.deleteNote(note!!.id) {
                                showDeleteDialog = false
                                onBack()
                            }
                        }
                    ) {
                        Text("Xóa ngay", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Hủy")
                    }
                }
            )
        }
    }
}