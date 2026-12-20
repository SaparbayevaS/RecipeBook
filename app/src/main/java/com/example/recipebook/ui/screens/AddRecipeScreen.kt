
package com.example.recipebook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.runtime.LaunchedEffect

private val recipeCategories = listOf(
    "Cold Rolls",
    "Baked Rolls",
    "Fried Rolls"
)

private const val MAX_COOKING_TIME = 1440
private const val MAX_INGREDIENTS = 30
private const val MAX_INSTRUCTIONS = 30
private const val MAX_NAME_LENGTH = 80
private const val MAX_DESCRIPTION_LENGTH = 500

private val stringListSaver = listSaver<SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { it.toMutableStateList() }
)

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
    var name by rememberSaveable {
        mutableStateOf("")
    }

    var category by rememberSaveable {
        mutableStateOf("Cold Rolls")
    }

    var cookingTime by rememberSaveable {
        mutableStateOf("")
    }

    var description by rememberSaveable {
        mutableStateOf("")
    }

    val ingredients = rememberSaveable(
        saver = stringListSaver
    ) {
        mutableStateListOf("")
    }

    val instructions = rememberSaveable(
        saver = stringListSaver
    ) {
        mutableStateListOf("")
    }

    var selectedPhotoPath by rememberSaveable {
        mutableStateOf(photoPath)
    }

    var categoryExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(photoPath) {
        if (!photoPath.isNullOrBlank()) {
            selectedPhotoPath = photoPath
        }
    }

    val colors = MaterialTheme.colorScheme

    val cookingTimeValue = cookingTime.toIntOrNull()

    val validName = name.trim().length in 2..MAX_NAME_LENGTH

    val validCookingTime = cookingTimeValue != null &&
            cookingTimeValue in 1..MAX_COOKING_TIME

    val validIngredients = ingredients.isNotEmpty() &&
            ingredients.size <= MAX_INGREDIENTS &&
            ingredients.all {
                it.trim().isNotEmpty() && it.trim().length <= 120
            }

    val validInstructions = instructions.isNotEmpty() &&
            instructions.size <= MAX_INSTRUCTIONS &&
            instructions.all {
                it.trim().isNotEmpty() && it.trim().length <= 500
            }

    val validDescription = description.length <= MAX_DESCRIPTION_LENGTH

    val canSave = validName &&
            validCookingTime &&
            validIngredients &&
            validInstructions &&
            validDescription &&
            category in recipeCategories

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Create Recipe",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Share your sushi creation",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Introduction
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Your recipe, your story ♡",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )

                Text(
                    text = "Add the details below and create something delicious.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }

            // Photo section
            FormSection(title = "Recipe photo") {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!selectedPhotoPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(selectedPhotoPath!!),
                                contentDescription = "Recipe photo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(20.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🍣",
                                    style = MaterialTheme.typography.displayLarge
                                )

                                Text(
                                    text = "Your sushi photo goes here",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onCameraClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text(
                        text = if (selectedPhotoPath.isNullOrBlank()) {
                            "📸  Take a photo"
                        } else {
                            "📸  Retake photo"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (!selectedPhotoPath.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            selectedPhotoPath = null
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Remove photo",
                            color = colors.error
                        )
                    }
                }
            }

            // Basic information
            FormSection(title = "Basic information") {

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= MAX_NAME_LENGTH) {
                            name = it
                        }
                    },
                    label = { Text("Recipe name") },
                    placeholder = { Text("e.g. Philadelphia Roll") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = name.isNotEmpty() && !validName,
                    supportingText = {
                        Text(
                            if (name.isBlank()) {
                                "Enter a recipe name."
                            } else if (name.trim().length < 2) {
                                "Name must contain at least 2 characters."
                            } else {
                                "${name.length}/$MAX_NAME_LENGTH"
                            }
                        )
                    },
                    shape = RoundedCornerShape(14.dp)
                )

                // Category selector
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )

                    Box {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Choose category") },
                            trailingIcon = {
                                Text(
                                    text = if (categoryExpanded) "▲" else "▼",
                                    color = colors.onSurfaceVariant
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Box(
                            modifier = Modifier.matchParentSize()
                        ) {
                            TextButton(
                                onClick = {
                                    categoryExpanded = true
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Spacer(modifier = Modifier.fillMaxSize())
                            }
                        }

                        DropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = {
                                categoryExpanded = false
                            },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            recipeCategories.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(item)
                                    },
                                    onClick = {
                                        category = item
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Choose the type of sushi roll.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }

                // Cooking time
                OutlinedTextField(
                    value = cookingTime,
                    onValueChange = { input ->
                        if (input.length <= 4 && input.all { it.isDigit() }) {
                            cookingTime = input
                        }
                    },
                    label = { Text("Cooking time (minutes)") },
                    placeholder = { Text("e.g. 30") },
                    suffix = { Text("min") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    isError = cookingTime.isNotEmpty() && !validCookingTime,
                    supportingText = {
                        Text(
                            when {
                                cookingTime.isBlank() ->
                                    "Enter time from 1 to 1440 minutes."

                                cookingTimeValue == null ->
                                    "Enter a valid number."

                                cookingTimeValue == 0 ->
                                    "Cooking time cannot be zero."

                                cookingTimeValue > MAX_COOKING_TIME ->
                                    "Maximum cooking time is 1440 minutes."

                                else ->
                                    "Approximately ${cookingTimeValue / 60} h ${cookingTimeValue % 60} min, if over an hour."
                            }
                        )
                    },
                    shape = RoundedCornerShape(14.dp)
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        if (it.length <= MAX_DESCRIPTION_LENGTH) {
                            description = it
                        }
                    },
                    label = { Text("Description (optional)") },
                    placeholder = {
                        Text("Tell us a little about your recipe...")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    isError = !validDescription,
                    supportingText = {
                        Text("${description.length}/$MAX_DESCRIPTION_LENGTH")
                    },
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Ingredients
            FormSection(title = "Ingredients") {

                Text(
                    text = "Add every ingredient separately. Include quantities when possible.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )

                ingredients.forEachIndexed { index, ingredient ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ingredient,
                            onValueChange = {
                                if (it.length <= 120) {
                                    ingredients[index] = it
                                }
                            },
                            label = { Text("Ingredient ${index + 1}") },
                            placeholder = {
                                Text(
                                    when (index) {
                                        0 -> "e.g. 200 g sushi rice"
                                        1 -> "e.g. 100 g salmon"
                                        else -> "Enter ingredient"
                                    }
                                )
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            isError = ingredient.isNotEmpty() &&
                                    ingredient.isBlank(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        TextButton(
                            onClick = {
                                if (ingredients.size > 1) {
                                    ingredients.removeAt(index)
                                } else {
                                    ingredients[0] = ""
                                }
                            }
                        ) {
                            Text(
                                text = "×",
                                color = colors.error,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }

                TextButton(
                    onClick = {
                        if (ingredients.size < MAX_INGREDIENTS) {
                            ingredients.add("")
                        }
                    },
                    enabled = ingredients.size < MAX_INGREDIENTS
                ) {
                    Text("+ Add ingredient")
                }

                Text(
                    text = "${ingredients.size}/$MAX_INGREDIENTS ingredients",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            // Instructions
            FormSection(title = "Cooking instructions") {

                Text(
                    text = "Describe the preparation process step by step.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )

                instructions.forEachIndexed { index, instruction ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier.padding(top = 12.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.secondaryContainer
                            )
                        ) {
                            Text(
                                text = "${index + 1}",
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                ),
                                color = colors.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = instruction,
                            onValueChange = {
                                if (it.length <= 500) {
                                    instructions[index] = it
                                }
                            },
                            label = { Text("Step ${index + 1}") },
                            placeholder = {
                                Text("Describe what to do...")
                            },
                            modifier = Modifier.weight(1f),
                            minLines = 2,
                            isError = instruction.isNotEmpty() &&
                                    instruction.isBlank(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        TextButton(
                            onClick = {
                                if (instructions.size > 1) {
                                    instructions.removeAt(index)
                                } else {
                                    instructions[0] = ""
                                }
                            }
                        ) {
                            Text(
                                text = "×",
                                color = colors.error,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }

                TextButton(
                    onClick = {
                        if (instructions.size < MAX_INSTRUCTIONS) {
                            instructions.add("")
                        }
                    },
                    enabled = instructions.size < MAX_INSTRUCTIONS
                ) {
                    Text("+ Add step")
                }

                Text(
                    text = "${instructions.size}/$MAX_INSTRUCTIONS steps",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            // Save button
            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    if (canSave) {
                        onSaveClick(
                            name.trim(),
                            category,
                            cookingTimeValue.toString(),
                            description.trim(),
                            ingredients.map { it.trim() },
                            instructions.map { it.trim() },
                            selectedPhotoPath
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = canSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.surfaceVariant,
                    disabledContentColor = colors.onSurfaceVariant
                )
            ) {
                Text(
                    text = "Save Recipe  ♡",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Required: name, cooking time, at least one ingredient and one instruction step.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            content()
        }
    }
}
