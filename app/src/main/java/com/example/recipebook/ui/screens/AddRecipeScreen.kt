package com.example.recipebook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeScreen(
    onBackClick: () -> Unit = {},
    onCameraClick: () -> Unit = {},
    photoPath: String? = null,
    onSaveClick: (
        String,
        String,
        String,
        String,
        List<String>,
        List<String>,
        String?
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Rolls") }
    var cookingTime by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ingredientsText by remember { mutableStateOf("") }
    var instructionsText by remember { mutableStateOf("") }
    var selectedPhotoPath by remember(photoPath) {
        mutableStateOf(photoPath)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add sushi recipe") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "←",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Recipe photo",
                style = MaterialTheme.typography.titleMedium
            )

            if (selectedPhotoPath != null) {
                AsyncImage(
                    model = File(selectedPhotoPath!!),
                    contentDescription = "Recipe photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                TextButton(
                    onClick = {
                        selectedPhotoPath = null
                    }
                ) {
                    Text("Remove photo")
                }
            }

            Button(
                onClick = onCameraClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    if (selectedPhotoPath == null) {
                        "Take photo 📸"
                    } else {
                        "Retake photo 📸"
                    }
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Recipe name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category (Rolls, Maki, Nigiri...)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = cookingTime,
                onValueChange = { cookingTime = it },
                label = { Text("Cooking time (e.g. 30 min)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = ingredientsText,
                onValueChange = { ingredientsText = it },
                label = { Text("Ingredients (one per line)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            OutlinedTextField(
                value = instructionsText,
                onValueChange = { instructionsText = it },
                label = { Text("Cooking instructions (one per line)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    if (
                        name.isNotBlank() &&
                        cookingTime.isNotBlank() &&
                        ingredientsText.isNotBlank() &&
                        instructionsText.isNotBlank()
                    ) {
                        onSaveClick(
                            name.trim(),
                            category.trim(),
                            cookingTime.trim(),
                            description.trim(),
                            ingredientsText.lines().filter { it.isNotBlank() },
                            instructionsText.lines().filter { it.isNotBlank() },
                            selectedPhotoPath
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = name.isNotBlank() &&
                    cookingTime.isNotBlank() &&
                    ingredientsText.isNotBlank() &&
                    instructionsText.isNotBlank()
            ) {
                Text("Save Recipe")
            }
        }
    }
}
