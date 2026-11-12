package com.example.baseballwinrate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // 시스템 상태바/내비게이션바 투명 처리
        setContent {
            BaseballTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WinRateCalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun BaseballTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // 시스템 화이트/다크 설정 자동 추적
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (darkTheme) {
        dynamicDarkColorScheme(context)
    } else {
        dynamicLightColorScheme(context)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@Composable
fun WinRateCalculatorScreen() {
    var winsInput by remember { mutableStateOf("") }
    var lossesInput by remember { mutableStateOf("") }

    val wins = winsInput.toIntOrNull() ?: 0
    val losses = lossesInput.toIntOrNull() ?: 0
    val totalGames = wins + losses

    // 할푼리 및 소수점 승률 계산
    val (decimalText, halPunRiText) = remember(wins, losses) {
        if (totalGames == 0) {
            "0.000" to "0할 0푼 0리"
        } else {
            val rawRate = wins.toDouble() / totalGames.toDouble()
            // 소수점 넷째 자리에서 반올림해 천분율(리 단위) 정수 추출
            val thousandths = (rawRate * 1000).roundToInt()

            val hal = thousandths / 100
            val pun = (thousandths % 100) / 10
            val ri = thousandths % 10

            val formattedDecimal = String.format("%.3f", thousandths / 1000.0)
            val formattedHalPunRi = if (thousandths == 1000) {
                "10할 (전승)"
            } else {
                "${hal}할 ${pun}푼 ${ri}리"
            }
            formattedDecimal to formattedHalPunRi
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "야구 승률 계산기",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = winsInput,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it.isDigit() }) {
                        winsInput = input
                    }
                },
                label = { Text("승수") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = lossesInput,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it.isDigit() }) {
                        lossesInput = input
                    }
                },
                label = { Text("패수") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "승률 결과 (총 ${totalGames}경기)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = halPunRiText,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "($decimalText)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(
            onClick = {
                winsInput = ""
                lossesInput = ""
            }
        ) {
            Text("초기화")
        }
    }
}
