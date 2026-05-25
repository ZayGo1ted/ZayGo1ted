package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.ui.MainViewModel
import com.example.ui.components.CustomHeader

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Folder
import com.example.util.StorageUtil

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("alischicken_prefs", Context.MODE_PRIVATE)
    var logoUri by remember { mutableStateOf(prefs.getString("logo_uri", null)) }
    
    var supplierName by remember { mutableStateOf(prefs.getString("supplier_name", "Ali's Chicken") ?: "Ali's Chicken") }
    var supplierAddress by remember { mutableStateOf(prefs.getString("supplier_address", "Quartier Industriel, Kénitra, Maroc") ?: "Quartier Industriel, Kénitra, Maroc") }
    var supplierPhone by remember { mutableStateOf(prefs.getString("supplier_phone", "+212 678-678-087") ?: "+212 678-678-087") }
    var supplierSlogan by remember { mutableStateOf(prefs.getString("supplier_slogan", "Distribution en Gros de Volaille Premium") ?: "Distribution en Gros de Volaille Premium") }
    
    var storageRootUri by remember { mutableStateOf(StorageUtil.getRootFolderUri(context)) }

    val logoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val uriString = it.toString()
            prefs.edit().putString("logo_uri", uriString).apply()
            logoUri = uriString
        }
    }
    
    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            StorageUtil.saveRootFolderUri(context, it)
            storageRootUri = it
        }
    }

    Scaffold(
        topBar = {
            CustomHeader(title = "Réglages", subtitle = "Ali's Chicken Dashboard")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Logo de l'entreprise",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                if (logoUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(logoUri),
                        contentDescription = "Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Pas de logo",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = { logoLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Sélectionner un logo")
            }
            
            Divider(modifier = Modifier.padding(vertical = 24.dp))
            
            Text(text = "Informations Fournisseur (NOUS)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = supplierName,
                onValueChange = { supplierName = it; prefs.edit().putString("supplier_name", it).apply() },
                label = { Text("Nom de l'entreprise") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = supplierSlogan,
                onValueChange = { supplierSlogan = it; prefs.edit().putString("supplier_slogan", it).apply() },
                label = { Text("Slogan / Activité") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = supplierAddress,
                onValueChange = { supplierAddress = it; prefs.edit().putString("supplier_address", it).apply() },
                label = { Text("Adresse") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = supplierPhone,
                onValueChange = { supplierPhone = it; prefs.edit().putString("supplier_phone", it).apply() },
                label = { Text("Tél / Contact") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Divider(modifier = Modifier.padding(vertical = 24.dp))
            
            Text(text = "Dossier de Stockage des Bons", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (storageRootUri != null) "Dossier sélectionné" else "Aucun dossier sélectionné",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (storageRootUri != null) {
                            Text(
                                text = storageRootUri?.path ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { folderLauncher.launch(null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Choisir le dossier racine")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
