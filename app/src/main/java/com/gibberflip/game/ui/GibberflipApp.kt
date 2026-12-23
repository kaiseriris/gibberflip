package com.gibberflip.game.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class WordCard(val word: String, val category: String)
private val wordBank = listOf(
    WordCard("banana","Food"), WordCard("elephant","Animals"), WordCard("guitar","Music"),
    WordCard("rainbow","Nature"), WordCard("computer","Technology"), WordCard("pancake","Food"),
    WordCard("dinosaur","Animals"), WordCard("volcano","Nature"), WordCard("backpack","Everyday"),
    WordCard("strawberry","Food"), WordCard("helicopter","Travel"), WordCard("butterfly","Animals"),
    WordCard("spaceship","Space"), WordCard("watermelon","Food"), WordCard("toothbrush","Everyday"),
    WordCard("basketball","Sports"), WordCard("pineapple","Food"), WordCard("octopus","Animals"),
    WordCard("chocolate","Food"), WordCard("lighthouse","Places"), WordCard("kangaroo","Animals"),
    WordCard("microscope","Science"), WordCard("adventure","Everyday"), WordCard("marshmallow","Food"),
    WordCard("telescope","Science"), WordCard("firefighter","Jobs"), WordCard("blueberry","Food"),
    WordCard("skateboard","Sports"), WordCard("alligator","Animals"), WordCard("headphones","Everyday"),
    WordCard("caterpillar","Animals"), WordCard("astronaut","Space"), WordCard("sandwich","Food"),
    WordCard("trampoline","Sports"), WordCard("penguin","Animals"), WordCard("popcorn","Food"),
    WordCard("waterfall","Nature"), WordCard("dragonfly","Animals"), WordCard("jellyfish","Animals"),
    WordCard("toothpaste","Everyday"), WordCard("motorcycle","Travel"), WordCard("snowflake","Nature"),
    WordCard("calculator","Technology"), WordCard("hamburger","Food"), WordCard("tornado","Nature"),
    WordCard("mermaid","Fantasy"), WordCard("cheesecake","Food"), WordCard("crocodile","Animals"),
    WordCard("spacesuit","Space"), WordCard("saxophone","Music"), WordCard("blueprint","Everyday"),
    WordCard("windmill","Places"), WordCard("avocado","Food"), WordCard("binoculars","Everyday"),
    WordCard("fireworks","Nature"), WordCard("playground","Places"), WordCard("pterodactyl","Animals")
)

@Composable
fun GibberflipApp(
    onRecord: (((Boolean, String) -> Unit) -> Unit),
    onPlayReversed: (((Boolean) -> Unit) -> Unit)
) {
    var current by remember { mutableStateOf(wordBank.random()) }
    var recording by remember { mutableStateOf(false) }
    var hasRecording by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("record") }
    var guess by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("Record yourself saying the word normally.") }
    var score by remember { mutableIntStateOf(0) }
    var rounds by remember { mutableIntStateOf(0) }
    var showWord by remember { mutableStateOf(true) }
    var tutorial by remember { mutableStateOf(false) }

    fun newRound() {
        var next = wordBank.random()
        while (next.word == current.word) next = wordBank.random()
        current = next
        recording = false; hasRecording = false; playing = false
        phase = "record"; guess = ""; showWord = true
        feedback = "New word! Say it normally into the microphone."
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF0D0B19)) {
        Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("GIBBERFLIP", color = Color(0xFF9B8CFF), fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("Record it. Reverse it. Guess it.", color = Color(0xFFB8B2D0), fontSize = 12.sp)
                }
                TextButton(onClick = { tutorial = true }) { Text("HOW TO PLAY", color = Color(0xFFB9ADFF)) }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat("SCORE", score.toString()); Stat("ROUNDS", rounds.toString())
            }
            Spacer(Modifier.height(18.dp))
            Card(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF211B3D))) {
                Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text(if (phase == "record") "YOUR SECRET WORD" else "PASS THE PHONE",
                        color = Color(0xFF8FE8F2), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(12.dp))
                    if (showWord) {
                        Text(current.word, color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                        Text(current.category.uppercase(), color = Color(0xFFAAA0D3), fontSize = 11.sp, letterSpacing = 2.sp)
                    } else {
                        Text("🤫 Word hidden", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Listen to the backwards recording.", color = Color(0xFFB8B2D0))
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(feedback, color = Color(0xFFD4CEEA), textAlign = TextAlign.Center, fontSize = 14.sp)
                    Spacer(Modifier.height(20.dp))
                    if (phase == "record") {
                        Button(onClick = {
                            recording = true
                            feedback = "Recording for up to 5 seconds… say the word clearly!"
                            onRecord { ok, message ->
                                recording = false; hasRecording = ok
                                if (ok) { phase = "guess"; showWord = false }
                                feedback = message
                            }
                        }, enabled = !recording, modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF765BFA))) {
                            Text(if (recording) "● RECORDING…" else "● RECORD MY VOICE", fontWeight = FontWeight.Bold)
                        }
                        Text("Say the displayed word normally. Recording stops automatically.",
                            color = Color(0xFF9990B8), fontSize = 11.sp, textAlign = TextAlign.Center)
                    } else if (phase == "guess") {
                        Button(onClick = {
                            playing = true; feedback = "Playing your voice backward…"
                            onPlayReversed { ok ->
                                playing = false
                                feedback = if (ok) "Now type what you think the original word was." else "Couldn't play that recording. Try recording again."
                            }
                        }, enabled = hasRecording && !playing, modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AFA5))) {
                            Text(if (playing) "▶ PLAYING BACKWARDS…" else "▶ PLAY REVERSED VOICE", fontWeight = FontWeight.Bold)
                        }
                        Text("Give the phone to the next player before they listen.",
                            color = Color(0xFF9990B8), fontSize = 11.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = guess, onValueChange = { guess = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text("What was the original word?") }, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF9B8CFF), unfocusedBorderColor = Color(0xFF70678F),
                                focusedLabelColor = Color(0xFFB9ADFF), unfocusedLabelColor = Color(0xFFAAA0D3), cursorColor = Color.White))
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            rounds++
                            val correct = guess.trim().equals(current.word, ignoreCase = true)
                            if (correct) score++
                            feedback = if (correct) "CORRECT! It was " + current.word + "." else "Not quite! The word was " + current.word + "."
                            phase = "result"; showWord = true
                        }, enabled = guess.isNotBlank() && !playing, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text("CHECK GUESS")
                        }
                    } else {
                        Text(feedback, color = if (guess.trim().equals(current.word, true)) Color(0xFF5CE1A0) else Color(0xFFFF8C9B),
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Button(onClick = { newRound() }, modifier = Modifier.fillMaxWidth()) { Text("NEXT WORD  →") }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("One player records. The next player listens and guesses.", color = Color(0xFF9189AE), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
    if (tutorial) {
        AlertDialog(onDismissRequest = { tutorial = false }, title = { Text("How to play Gibberflip") },
            text = { Text("1. Player one reads the secret word and taps RECORD MY VOICE to say it normally.\n\n2. Pass the phone to the next player without showing them the word.\n\n3. They tap PLAY REVERSED VOICE and hear the actual recording played backward.\n\n4. They type what they think the original word was and tap CHECK GUESS.\n\n5. Get a point for each correct guess, then move to a new random word.") },
            confirmButton = { TextButton(onClick = { tutorial = false }) { Text("LET'S PLAY") } })
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF9189AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}
