package com.erkamyazilim.guvenliktarayici.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayici.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayici.ui.theme.BorderDarkStrong
import com.erkamyazilim.guvenliktarayici.ui.theme.TextTertiary
import com.erkamyazilim.guvenliktarayici.viewmodel.ScanStep

private val stepLabels = listOf(
    ScanStep.ZARARLI_YAZILIM to "Zararlı yazılım taraması",
    ScanStep.IZIN_KONTROLU to "İzin listesi kontrolü",
    ScanStep.REKLAM_SDK to "Reklam SDK analizi",
    ScanStep.IMZA_KONTROLU to "İmza ve bütünlük kontrolü",
)

@Composable
fun ScanningScreen(fileName: String, currentStep: ScanStep) {
    val currentIndex = stepLabels.indexOfFirst { it.first == currentStep }.coerceAtLeast(0)
    val progress = (currentIndex + 1f) / stepLabels.size

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            fileName,
            style = MaterialTheme.typography.bodyMedium,
            color = TextTertiary,
            modifier = Modifier.padding(start = 24.dp, top = 24.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SpinningRing()
            Spacer(Modifier.height(28.dp))
            Text(
                "Dosya taranıyor",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                "Bu birkaç saniye sürebilir",
                style = MaterialTheme.typography.bodyMedium,
                color = TextTertiary,
            )
            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                stepLabels.forEachIndexed { index, (_, label) ->
                    StepRow(
                        label = label,
                        state = when {
                            index < currentIndex -> StepState.DONE
                            index == currentIndex -> StepState.ACTIVE
                            else -> StepState.PENDING
                        },
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.outline),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(AccentTeal),
                )
            }
        }
    }
}

private enum class StepState { DONE, ACTIVE, PENDING }

@Composable
private fun StepRow(label: String, state: StepState) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        when (state) {
            StepState.DONE -> Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(AccentTealSoft),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Check, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(14.dp)) }

            StepState.ACTIVE -> Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = AccentTeal,
                )
            }

            StepState.PENDING -> Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent),
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (state == StepState.PENDING) TextTertiary else MaterialTheme.colorScheme.onBackground,
            fontWeight = if (state == StepState.ACTIVE) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun SpinningRing() {
    val transition = rememberInfiniteTransition(label = "spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "angle",
    )
    Box(
        modifier = Modifier
            .size(76.dp)
            .rotate(angle),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(76.dp),
            strokeWidth = 5.dp,
            color = AccentTeal,
            trackColor = BorderDarkStrong,
        )
    }
}
