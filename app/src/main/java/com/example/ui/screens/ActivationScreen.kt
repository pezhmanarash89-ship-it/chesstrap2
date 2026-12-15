package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.ActivationUiState
import com.example.ui.LocalizedStrings
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.theme.DeepRedBright
import com.example.ui.theme.DeepRedContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldUnlocked
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface

@Composable
fun ActivationScreen(
    isPremiumActivated: Boolean,
    activationState: ActivationUiState,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onActivate: (String) -> Unit,
    onInputEdited: () -> Unit,
    modifier: Modifier = Modifier
) {
    var codeInput by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NavyDeep,
        topBar = {
            ChessTrapTopBar(
                title = strings.enterActivationCode,
                strings = strings,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NavyDeep),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_premium_crest),
                    contentDescription = strings.enterActivationCode,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                if (isPremiumActivated) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activation_success_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                        border = BorderStroke(1.dp, EmeraldUnlocked.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = strings.alreadyActivated,
                                tint = EmeraldUnlocked,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = strings.activationSuccessTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = EmeraldUnlocked,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.activationSuccessDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryWhite
                            )
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = strings.unlockPremiumTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.unlockPremiumSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightGrayText
                            )

                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { raw ->
                                    codeInput = raw.filter { it.isDigit() }
                                    onInputEdited()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("activation_code_input"),
                                placeholder = {
                                    Text(strings.activationCodeHint, color = MutedSlateText)
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Key, contentDescription = null, tint = GoldMetallic)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldMetallic,
                                    unfocusedBorderColor = NavyOutline,
                                    focusedContainerColor = NavySurface,
                                    unfocusedContainerColor = NavySurface,
                                    focusedTextColor = IvoryWhite,
                                    unfocusedTextColor = IvoryWhite
                                )
                            )

                            if (activationState is ActivationUiState.Error) {
                                Surface(
                                    color = DeepRedContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, DeepRedBright.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("activation_error_banner")
                                ) {
                                    Text(
                                        text = strings.activationError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepRedBright,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { onActivate(codeInput) },
                                enabled = codeInput.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("activation_submit_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldMetallic,
                                    contentColor = NavyDeep
                                )
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.activationButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
