package com.example.appnote

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    viewModel: NoteViewModel,
    onNoteClick: (Note) -> Unit,
    onAddNewClick: () -> Unit,
    onLogout: () -> Unit
) {
    // TRẠNG THÁI HIỆN THỊ HỘP THOẠI XÁC NHẬN XÓA
    var showDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<Note?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Danh sách Ghi chú", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D47A1),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        onLogout()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            if (viewModel.isAdmin.value) {
                FloatingActionButton(
                    onClick = onAddNewClick,
                    containerColor = Color(0xFF0D47A1),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Thêm")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(viewModel.notes.value) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNoteClick(note) }
                            .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (note.file.isNotEmpty()) {
                                AsyncImage(
                                    model = note.file,
                                    contentDescription = null,
                                    modifier = Modifier.size(50.dp).padding(end = 12.dp),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.Black
                                )
                                Text(
                                    text = note.decription,
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // CÁC ICON HÀNH ĐỘNG CHO ADMIN
                            if (viewModel.isAdmin.value) {
                                Row {
                                    // Bấm vào Icon Sửa sẽ mở màn hình chi tiết
                                    IconButton(onClick = { onNoteClick(note) }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Sửa",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    // BẤM VÀO ICON XÓA SẼ HIỆN DIALOG XÁC NHẬN
                                    IconButton(onClick = {
                                        noteToDelete = note
                                        showDialog = true
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Xóa",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Divider(
                            modifier = Modifier.padding(top = 12.dp),
                            color = Color(0xFFEEEEEE),
                            thickness = 1.dp
                        )
                    }
                }
            }

            // HỘP THOẠI XÁC NHẬN XÓA (ALERT DIALOG)
            if (showDialog && noteToDelete != null) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Xác nhận xóa") },
                    text = { Text("Bạn có chắc chắn muốn xóa ghi chú '${noteToDelete?.title}' không? Hành động này không thể hoàn tác.") },
                    confirmButton = {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            onClick = {
                                viewModel.deleteNote(noteToDelete!!.id) {
                                    showDialog = false
                                    noteToDelete = null
                                }
                            }
                        ) {
                            Text("Xóa ngay", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("Hủy bỏ")
                        }
                    }
                )
            }
        }
    }
}