package com.madlab.deifa_vault.presentation.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.madlab.deifa_vault.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToChangePassword: () -> Unit,
    onNavigateToUpdateAnswers: () -> Unit,
    onNavigateToMediaViewer: (String) -> Unit,
    onLockVault: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val deifaBlue = Color(0xFF0066FF)
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // ViewModel State
    val mediaFiles = viewModel.filteredMedia.value
    val currentFilter = viewModel.currentFilter.value

    // Sheet State
    var selectedFileForAction by remember { mutableStateOf<File?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // All Files Permission Trigger
    val openAllFilesSettings = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
            } else {
                Toast.makeText(context, "Permission already granted!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 🌟 Using OpenMultipleDocuments to get actionable URIs
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.importMediaToVault(uris)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White, modifier = Modifier.width(280.dp)) {
                Column(modifier = Modifier.fillMaxWidth().background(deifaBlue).padding(24.dp)) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // 🌟 ADDED HOME SCREEN LOGO (Inverted for blue background)
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("D", color = deifaBlue, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Deifa Vault", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Secure & Private", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                DrawerMenuItem(
                    icon = Icons.Default.Menu, title = "All Media",
                    isSelected = currentFilter == "All Media",
                    onClick = { viewModel.applyFilter("All Media"); scope.launch { drawerState.close() } }
                )
                DrawerMenuItem(
                    icon = Icons.Default.Face, title = "Images",
                    isSelected = currentFilter == "Images",
                    onClick = { viewModel.applyFilter("Images"); scope.launch { drawerState.close() } }
                )
                DrawerMenuItem(
                    icon = Icons.Default.PlayArrow, title = "Videos",
                    isSelected = currentFilter == "Videos",
                    onClick = { viewModel.applyFilter("Videos"); scope.launch { drawerState.close() } }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                DrawerMenuItem(icon = Icons.Default.Lock, title = "Change Password", onClick = { scope.launch { drawerState.close() }; onNavigateToChangePassword() })

                // Trigger for All Files Access
                DrawerMenuItem(icon = Icons.Default.Build, title = "Permissions", onClick = {
                    scope.launch { drawerState.close() }
                    openAllFilesSettings()
                })

                DrawerMenuItem(icon = Icons.Default.Edit, title = "Update Answers", onClick = { scope.launch { drawerState.close() }; onNavigateToUpdateAnswers() })
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(currentFilter, fontSize = 20.sp) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = deifaBlue,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Default.Menu, "Menu") }
                    },
                    actions = {
                        IconButton(onClick = onLockVault) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock Vault")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        // 🌟 Requesting images and videos via the Document Picker
                        galleryLauncher.launch(arrayOf("image/*", "video/*"))
                    },
                    containerColor = deifaBlue,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(50)
                ) { Icon(Icons.Default.Add, "Add") }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color.White)) {
                if (mediaFiles.isEmpty()) {
                    Text("No $currentFilter Found", modifier = Modifier.align(Alignment.Center), color = Color.Gray)
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(mediaFiles) { file ->
                            SecretMediaItem(
                                file = file,
                                onClick = {
                                    val encodedPath = URLEncoder.encode(file.absolutePath, "UTF-8")
                                    onNavigateToMediaViewer(encodedPath)
                                },
                                onLongClick = {
                                    selectedFileForAction = file
                                    showSheet = true
                                }
                            )
                        }
                    }
                }

                // --- PREMIUM MEDIA MANAGEMENT BOTTOM SHEET ---
                if (showSheet && selectedFileForAction != null) {
                    ModalBottomSheet(
                        onDismissRequest = { showSheet = false },
                        sheetState = sheetState,
                        containerColor = Color.White,
                        dragHandle = { BottomSheetDefaults.DragHandle() }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 32.dp)
                        ) {
                            // Sheet Header
                            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                                Text(
                                    text = "Manage File",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = Color.Black
                                )
                                Text(
                                    text = "Select an action for this item",
                                    color = Color.Gray,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                                )
                            }

                            // 🔵 RESTORE BUTTON
                            BottomSheetActionItem(
                                title = "Restore to Gallery",
                                subtitle = "Move back to public pictures",
                                icon = Icons.Default.Refresh,
                                iconTint = deifaBlue,
                                containerTint = deifaBlue.copy(alpha = 0.1f),
                                onClick = {
                                    viewModel.restoreMedia(selectedFileForAction!!)
                                    showSheet = false
                                }
                            )

                            // 🔴 DELETE BUTTON
                            BottomSheetActionItem(
                                title = "Delete Permanently",
                                subtitle = "This action cannot be undone",
                                icon = Icons.Default.Delete,
                                iconTint = Color.Red,
                                titleColor = Color.Red,
                                containerTint = Color.Red.copy(alpha = 0.1f),
                                onClick = {
                                    viewModel.deleteMedia(selectedFileForAction!!)
                                    showSheet = false
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomSheetActionItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    containerTint: Color,
    titleColor: Color = Color.Black,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Colored Icon Circle
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color = containerTint, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = iconTint)
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Column
        Column {
            Text(
                text = title,
                color = titleColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SecretMediaItem(file: File, onClick: () -> Unit, onLongClick: () -> Unit) {
    AsyncImage(
        model = file,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .aspectRatio(1f)
            .background(Color.LightGray)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    )
}

@Composable
fun DrawerMenuItem(icon: ImageVector, title: String, isSelected: Boolean = false, onClick: () -> Unit = {}) {
    val backgroundColor = if (isSelected) Color(0xFFE3F2FD) else Color.Transparent
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp).background(backgroundColor, RoundedCornerShape(8.dp)).clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = if (isSelected) Color(0xFF0066FF) else Color.Gray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = Color.Black, fontSize = 16.sp, fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal)
    }
}