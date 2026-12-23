package com.gibberflip.game.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class RoundWord(val word: String, val category: String)
private val words = listOf(
    RoundWord("banana", "Food"), RoundWord("elephant", "Animals"),
    RoundWord("guitar", "Music"), RoundWord("rainbow", "Nature"),
    RoundWord("computer", "Technology"), RoundWord("pancake", "Food"),
    RoundWord("dinosaur", "Animals"), RoundWord("volcano", "Nature"),
    RoundWord("backpack", "Everyday"), RoundWord("strawberry", "Food"),
    RoundWord("helicopter", "Travel"), RoundWord("butterfly", "Animals"),
    RoundWord("spaceship", "Space"), RoundWord("watermelon", "Food"),
    RoundWord("toothbrush", "Everyday"), RoundWord("basketball", "Sports"),
    RoundWord("pineapple", "Food"), RoundWord("octopus", "Animals")
)

@Composable
fun GibberflipApp(
    onSpeak: (String) -> Unit,
    onListen: ((String?) -> Unit) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf<String?>(null) }
    var listening by remember { mutableStateOf(false) }
    var tutorial by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("Classic") }
    var seconds by remember { mutableIntStateOf(60) }
    var playing by remember { mutableStateOf(false) }
    val current = words[index % words.size]
    val reversed = current.word.reversed()

    LaunchedEffect(playing, mode) {
        if (playing && mode == "Time Attack") {
            while (seconds > 0 && playing) {
                delay(1000)
                seconds--
            }
            if (seconds == 0) playing = false
        }
    }

    fun nextWord() {
        index = (index + 1) % words.size
        answer = null
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("GIBBERFLIP", color = MaterialTheme.colorScheme.secondary,
                        fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("Say it. Flip it.", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = { tutorial = true }) { Text("HOW TO PLAY") }
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Classic", "Time Attack").forEach { item ->
                    if (mode == item) Button(onClick = {
                        mode = item; playing = false; seconds = 60; score = 0; attempts = 0; answer = null
                    }, shape = RoundedCornerShape(18.dp)) { Text(item) }
                    else OutlinedButton(onClick = {
                        mode = item; playing = false; seconds = 60; score = 0; attempts = 0; answer = null
                    }, shape = RoundedCornerShape(18.dp)) { Text(item) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat("SCORE", score.toString())
                Stat("ROUNDS", attempts.toString())
                if (mode == "Time Attack") Stat("TIME", "${seconds}s")
            }
            Spacer(Modifier.height(22.dp))
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF211C45))
            ) {
                Column(
                    Modifier.fillMaxSize().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(current.category.uppercase(), color = Color(0xFF67E8F9),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(current.word, color = Color.White, fontSize = 38.sp,
                        fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    Text("Listen to the word, then say it backwards.",
                        color = Color(0xFFC4BEE8), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    OutlinedButton(
                        onClick = { onSpeak(current.word) },
                        enabled = !listening,
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("▶  PLAY PRONUNCIATION") }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            listening = true
                            answer = null
                            onListen { result ->
                                listening = false
                                answer = result
                                attempts++
                                val cleaned = result.orEmpty().lowercase().filter { it.isLetterOrDigit() }
                                if (cleaned == reversed) score += 1
                            }
                        },
                        enabled = !listening && (mode != "Time Attack" || playing),
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) { Text(if (listening) "LISTENING…" else "🎙  SAY IT BACKWARDS") }
                    Spacer(Modifier.height(16.dp))
                    answer?.let { spoken ->
                        val correct = spoken.lowercase().filter { it.isLetterOrDigit() } == reversed
                        Text(if (correct) "NICE FLIP! +1 POINT" else "YOU SAID: ${spoken.ifBlank { "nothing" }}",
                            color = if (correct) Color(0xFF34D399) else Color(0xFFFB7185),
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        if (!correct) Text("The backwards spelling is $reversed",
                            color = Color(0xFFC4BEE8), fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { nextWord() }) { Text("NEXT WORD  →") }
                    }
                    if (mode == "Time Attack" && !playing) {
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { seconds = 60; score = 0; attempts = 0; playing = true; answer = null }) {
                            Text("START 60-SECOND ROUND")
                        }
                    }
                    if (mode == "Time Attack" && playing && seconds == 0) {
                        Text("TIME'S UP!  Score: $score", color = Color(0xFF67E8F9), fontWeight = FontWeight.Bold)
                        Button(onClick = { seconds = 60; score = 0; attempts = 0; playing = true; answer = null }) {
                            Text("PLAY AGAIN")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Tip: say each letter sound in reverse order.", color = Color(0xFF9B94C8),
                fontSize = 12.sp, textAlign = TextAlign.Center)
            if (mode == "Classic") {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { nextWord() }, modifier = Modifier.fillMaxWidth()) {
                    Text("SKIP WORD")
                }
            }
        }
    }

    if (tutorial) {
        AlertDialog(
            onDismissRequest = { tutorial = false },
            title = { Text("How to play Gibberflip") },
            text = { Text("1. Tap PLAY PRONUNCIATION to hear the word.\n\n2. Reverse the word in your head. For example, CAT becomes TAC.\n\n3. Tap SAY IT BACKWARDS and speak your answer.\n\n4. Earn points for correct flips. Try Time Attack for a 60-second challenge.") },
            confirmButton = { TextButton(onClick = { tutorial = false }) { Text("LET'S PLAY") } }
        )
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF9B94C8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
    }
}
