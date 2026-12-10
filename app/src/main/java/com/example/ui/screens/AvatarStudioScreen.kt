package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvatarCatalog
import com.example.data.AvatarCategory
import com.example.data.AvatarOption
import com.example.data.StudentProfile
import com.example.ui.components.BlockyAvatar3D
import com.example.ui.theme.ButterGold
import com.example.ui.theme.PastelLavenderTint
import com.example.ui.theme.PastelMintTint

@Composable
fun AvatarStudioScreen(
    profile: StudentProfile,
    isSaving: Boolean,
    onSaveAvatar: (
        skin: String,
        hair: String,
        outfit: String,
        accessory: String,
        accent: String,
        expression: String
    ) -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draftSkin by remember(profile.avatarSkin) { mutableStateOf(profile.avatarSkin) }
    var draftHair by remember(profile.avatarHair) { mutableStateOf(profile.avatarHair) }
    var draftOutfit by remember(profile.avatarOutfit) { mutableStateOf(profile.avatarOutfit) }
    var draftAccessory by remember(profile.avatarAccessory) { mutableStateOf(profile.avatarAccessory) }
    var draftAccent by remember(profile.avatarAccent) { mutableStateOf(profile.avatarAccent) }
    var draftExpression by remember(profile.avatarExpression) { mutableStateOf(profile.avatarExpression) }

    var selectedCategory by remember { mutableStateOf(AvatarCategory.HAIR) }
    var autoSpin by remember { mutableStateOf(false) }

    val hasChanges = draftSkin != profile.avatarSkin ||
        draftHair != profile.avatarHair ||
        draftOutfit != profile.avatarOutfit ||
        draftAccessory != profile.avatarAccessory ||
        draftAccent != profile.avatarAccent ||
        draftExpression != profile.avatarExpression

    val categoryOptions = remember(selectedCategory) {
        when (selectedCategory) {
            AvatarCategory.SKIN -> AvatarCatalog.skins
            AvatarCategory.HAIR -> AvatarCatalog.hairs
            AvatarCategory.OUTFIT -> AvatarCatalog.outfits
            AvatarCategory.ACCESSORY -> AvatarCatalog.accessories
            AvatarCategory.ACCENT -> AvatarCatalog.accents
        }
    }

    val currentSelectionId = when (selectedCategory) {
        AvatarCategory.SKIN -> draftSkin
        AvatarCategory.HAIR -> draftHair
        AvatarCategory.OUTFIT -> draftOutfit
        AvatarCategory.ACCESSORY -> draftAccessory
        AvatarCategory.ACCENT -> draftAccent
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 3D Stage Card
        Card(
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PastelLavenderTint, PastelMintTint.copy(alpha = 0.65f))
                        )
                    )
            ) {
                BlockyAvatar3D(
                    skinId = draftSkin,
                    hairId = draftHair,
                    outfitId = draftOutfit,
                    accessoryId = draftAccessory,
                    accentId = draftAccent,
                    expression = draftExpression,
                    interactive = true,
                    autoSpin = autoSpin,
                    modifier = Modifier.fillMaxSize()
                )

                // Top stage controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Drag to rotate 3D • Tap to jump",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = { autoSpin = !autoSpin },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (autoSpin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            contentColor = if (autoSpin) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("toggle_autospin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoMode,
                            contentDescription = "Toggle turntable spin"
                        )
                    }
                }
            }
        }

        // Expression Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mood:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(end = 4.dp)
            )
            AvatarCatalog.expressions.forEach { (id, label) ->
                FilterChip(
                    selected = draftExpression == id,
                    onClick = { draftExpression = id },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier.testTag("expression_chip_$id")
                )
            }
        }

        // Category Tabs
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(AvatarCategory.entries) { category ->
                val selected = category == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                )
            }
        }

        // Items Grid / Row
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            categoryOptions.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { option ->
                        val isOwned = option.price == 0L || profile.ownedItems.contains(option.id)
                        val isSelected = currentSelectionId == option.id
                        AvatarOptionCard(
                            option = option,
                            isOwned = isOwned,
                            isSelected = isSelected,
                            onClick = {
                                if (isOwned) {
                                    when (selectedCategory) {
                                        AvatarCategory.SKIN -> draftSkin = option.id
                                        AvatarCategory.HAIR -> draftHair = option.id
                                        AvatarCategory.OUTFIT -> draftOutfit = option.id
                                        AvatarCategory.ACCESSORY -> draftAccessory = option.id
                                        AvatarCategory.ACCENT -> draftAccent = option.id
                                    }
                                } else {
                                    onOpenShop()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Button(
            onClick = {
                onSaveAvatar(
                    draftSkin,
                    draftHair,
                    draftOutfit,
                    draftAccessory,
                    draftAccent,
                    draftExpression
                )
            },
            enabled = hasChanges && !isSaving,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_avatar_button")
        ) {
            Icon(imageVector = Icons.Rounded.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isSaving -> "Saving Avatar..."
                    hasChanges -> "Save 3D Avatar Look"
                    else -> "Avatar Saved"
                },
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AvatarOptionCard(
    option: AvatarOption,
    isOwned: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        !isOwned -> MaterialTheme.colorScheme.outlineVariant
        else -> MaterialTheme.colorScheme.outline
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("avatar_option_${option.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(option.previewColor),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Equipped",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(3.dp)
                        )
                    }
                } else if (!isOwned) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isOwned) {
                    Text(
                        text = if (isSelected) "Equipped" else "Unlocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "${option.price} EP • Shop",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ButterGold
                    )
                }
            }
        }
    }
}
