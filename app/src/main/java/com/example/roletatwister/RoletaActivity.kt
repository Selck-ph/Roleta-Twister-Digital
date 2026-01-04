package com.example.roletatwister

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roletatwister.ui.theme.RoletaTwisterTheme
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TwisterMove(
        val part: String,
        val side: String,
        val colorName: String,
        val colorValue: Color,
        val number: Int
)

class RoletaActivity : ComponentActivity() {
        private var tts: TextToSpeech? = null

        override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)

                tts =
                        TextToSpeech(this) { status ->
                                if (status == TextToSpeech.SUCCESS) {
                                        tts?.language = Locale("pt", "BR")
                                }
                        }

                val playerCount = intent.getIntExtra("PLAYER_COUNT", 2)
                val playerNames = intent.getStringArrayListExtra("PLAYER_NAMES") ?: arrayListOf()
                enableEdgeToEdge()
                setContent {
                        RoletaTwisterTheme {
                                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                                        RoletaScreen(
                                                modifier = Modifier.padding(innerPadding),
                                                playerNames =
                                                        if (playerNames.all { it.isBlank() })
                                                                List(playerCount) {
                                                                        "Jogador ${it + 1}"
                                                                }
                                                        else playerNames,
                                                tts = tts
                                        )
                                }
                        }
                }
        }

        override fun onDestroy() {
                tts?.stop()
                tts?.shutdown()
                super.onDestroy()
        }
}

@Composable
fun RoletaScreen(modifier: Modifier = Modifier, playerNames: List<String>, tts: TextToSpeech?) {
        var currentPlayerIndex by remember { mutableStateOf(0) }
        var currentMove by remember { mutableStateOf<TwisterMove?>(null) }
        var timer by remember { mutableStateOf(10) }
        var rotationAngle by remember { mutableStateOf(0f) }
        var isSpinning by remember { mutableStateOf(false) }
        var showInitialCountdown by remember { mutableStateOf(true) }
        var initialCountdownSeconds by remember { mutableStateOf(5) }

        val coroutineScope = rememberCoroutineScope()
        var timerJob by remember { mutableStateOf<Job?>(null) }

        val colorsMap = remember {
                linkedMapOf(
                        "Azul" to Color(0xFF1E88E5),
                        "Vermelho" to Color(0xFFE53935),
                        "Amarelo" to Color(0xFFFFD600),
                        "Verde" to Color(0xFF43A047)
                )
        }
        val colorList = remember { colorsMap.toList() }

        val animatedRotation by
                animateFloatAsState(
                        targetValue = rotationAngle,
                        animationSpec = tween(durationMillis = 3000, easing = EaseOutCubic),
                        label = "pointerRotation",
                        finishedListener = { isSpinning = false }
                )

        fun spinAndAnnounce(move: TwisterMove) {
                isSpinning = true

                val targetColorIndex = colorList.indexOfFirst { it.first == move.colorName }
                val targetSliceMiddleAngle = (targetColorIndex * 90f) + 45f
                val randomOffset = (-35..35).random().toFloat()
                val targetAngle = targetSliceMiddleAngle + randomOffset

                val currentAngle = (rotationAngle % 360).let { if (it < 0) it + 360 else it }
                val delta = (targetAngle - currentAngle + 360) % 360

                rotationAngle += (360 * 5) + delta

                coroutineScope.launch {
                        val sentence =
                                "${playerNames[currentPlayerIndex]}. ${move.part} ${move.side} no ${move.colorName}"
                        tts?.speak(sentence, TextToSpeech.QUEUE_FLUSH, null, null)
                }
        }

        fun playTurn() {
                timerJob?.cancel()
                coroutineScope.launch {
                        val randomPart = listOf("Mão", "Pé").random()
                        val randomSide = listOf("Direita", "Esquerda").random()
                        val randomColorEntry = colorList.random()
                        val randomNumber = (1..6).random()
                        val newMove =
                                TwisterMove(
                                        randomPart,
                                        randomSide,
                                        randomColorEntry.first,
                                        randomColorEntry.second,
                                        randomNumber
                                )
                        currentMove = newMove

                        spinAndAnnounce(newMove)

                        timerJob =
                                coroutineScope.launch {
                                        delay(4000) // Wait for spin and narration to finish
                                        for (t in 10 downTo 1) {
                                                timer = t
                                                delay(1000)
                                        }
                                        currentPlayerIndex =
                                                (currentPlayerIndex + 1) % playerNames.size
                                        playTurn()
                                }
                }
        }

        LaunchedEffect(Unit) {
                if (playerNames.isNotEmpty()) {
                        for (i in 5 downTo 1) {
                                initialCountdownSeconds = i
                                tts?.speak(i.toString(), TextToSpeech.QUEUE_ADD, null, null)
                                delay(1000)
                        }
                        showInitialCountdown = false

                        tts?.speak("Valendo!", TextToSpeech.QUEUE_FLUSH, null, null)
                        delay(500)
                        playTurn()
                }
        }

        val backgroundBrush =
                Brush.verticalGradient(colors = listOf(Color(0xFF4C3A8E), Color(0xFF2C1A4C)))

        Box(modifier = modifier.fillMaxSize()) {
                Column(
                        modifier =
                                Modifier.fillMaxSize().background(backgroundBrush).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Text(
                                        text = "Vez de: ",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 20.sp
                                )
                                Text(
                                        text = playerNames[currentPlayerIndex],
                                        color = Color.Yellow,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                        modifier = Modifier.size(220.dp),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                                colorList.forEachIndexed { index, (_, color) ->
                                                        drawArc(
                                                                color = color,
                                                                startAngle = index * 90f,
                                                                sweepAngle = 90f,
                                                                useCenter = true
                                                        )
                                                }
                                                drawCircle(
                                                        color = Color.White,
                                                        radius = 20.dp.toPx()
                                                )
                                        }
                                        Canvas(
                                                modifier =
                                                        Modifier.fillMaxSize()
                                                                .rotate(animatedRotation)
                                        ) {
                                                drawLine(
                                                        color = Color.White,
                                                        start =
                                                                Offset(
                                                                        center.x + 20.dp.toPx(),
                                                                        center.y
                                                                ),
                                                        end =
                                                                Offset(
                                                                        center.x + 85.dp.toPx(),
                                                                        center.y
                                                                ),
                                                        strokeWidth = 5.dp.toPx(),
                                                        cap = StrokeCap.Round
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                Text(
                                        text = "Ordem:",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 18.sp
                                )
                                currentMove?.let {
                                        Text(
                                                buildAnnotatedString {
                                                        append("${it.part} ${it.side} no ")
                                                        withStyle(
                                                                style =
                                                                        androidx.compose.ui.text
                                                                                .SpanStyle(
                                                                                        color =
                                                                                                it.colorValue,
                                                                                        fontWeight =
                                                                                                FontWeight
                                                                                                        .Bold
                                                                                )
                                                        ) { append(it.colorName.uppercase()) }
                                                },
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.White
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Box(
                                                modifier =
                                                        Modifier.background(
                                                                        Color.White.copy(
                                                                                alpha = 0.15f
                                                                        ),
                                                                        RoundedCornerShape(8.dp)
                                                                )
                                                                .padding(
                                                                        horizontal = 24.dp,
                                                                        vertical = 8.dp
                                                                ),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Text(
                                                        text = it.number.toString(),
                                                        color = Color.White,
                                                        fontSize = 24.sp,
                                                        fontWeight = FontWeight.Bold
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Box(
                                        modifier =
                                                Modifier.background(
                                                                Color.White.copy(alpha = 0.15f),
                                                                RoundedCornerShape(12.dp)
                                                        )
                                                        .padding(
                                                                horizontal = 24.dp,
                                                                vertical = 12.dp
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                        text = "${timer}s",
                                                        color = Color.White,
                                                        fontSize = 28.sp,
                                                        fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                        text = "Próximo giro em...",
                                                        color = Color.White.copy(alpha = 0.7f),
                                                        fontSize = 12.sp
                                                )
                                        }
                                }
                        }

                        Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                Button(
                                        onClick = {
                                                if (!isSpinning) {
                                                        timerJob?.cancel()
                                                        currentPlayerIndex =
                                                                (currentPlayerIndex + 1) %
                                                                        playerNames.size
                                                        playTurn()
                                                }
                                        },
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .height(60.dp)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                                Brush.horizontalGradient(
                                                                        colors =
                                                                                listOf(
                                                                                        Color(
                                                                                                0xFFE94057
                                                                                        ),
                                                                                        Color(
                                                                                                0xFFF27121
                                                                                        )
                                                                                )
                                                                )
                                                        ),
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = Color.Transparent
                                                ),
                                        shape = RoundedCornerShape(16.dp),
                                        enabled = !isSpinning
                                ) {
                                        Text(
                                                text = "GIRAR AGORA",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                        )
                                }

                                Spacer(Modifier.height(8.dp))

                                val context = LocalContext.current
                                TextButton(
                                        onClick = {
                                                val intent =
                                                        Intent(context, MainActivity::class.java)
                                                intent.flags =
                                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                context.startActivity(intent)
                                        }
                                ) {
                                        Text(
                                                text = "Reiniciar jogo",
                                                color = Color.White.copy(alpha = 0.7f),
                                                fontSize = 14.sp
                                        )
                                }
                        }
                }

                if (showInitialCountdown) {
                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.85f)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                                Text(
                                        text = "O jogo começará em",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                        text = "$initialCountdownSeconds",
                                        color = Color.Yellow,
                                        fontSize = 90.sp,
                                        fontWeight = FontWeight.Bold
                                )
                        }
                }
        }
}

@Preview(showBackground = true)
@Composable
fun RoletaScreenPreview() {
        RoletaScreen(playerNames = listOf("Mariana", "Paulo"), tts = null)
}
