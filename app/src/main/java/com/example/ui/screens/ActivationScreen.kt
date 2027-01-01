package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ActivationUiState
import com.example.ui.LocalizedStrings
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline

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
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NavyDeep,
        topBar = {
            ChessTrapTopBar(
                title = if (isPremiumActivated) strings.premiumActivatedBadge else strings.unlockPremiumTitle,
                strings = strings,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding).background(NavyDeep),
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp).padding(20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isPremiumActivated) strings.premiumActivatedBadge else strings.unlockPremiumTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPremiumActivated) strings.premiumActiveBanner
                        else "نسخه کامل فقط از طریق خرید درون‌برنامه‌ای کافه‌بازار فعال می‌شود. گزینه خرید و بازیابی خرید پس از اتصال شناسه محصول فعال خواهد شد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isPremiumActivated) IvoryWhite else LightGrayText
                    )
                }
            }
        }
    }
}
