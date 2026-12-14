package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.PersonalityQuestions
import com.example.duofinder.models.personalityType

/** Collects play-style answers and returns the resulting personality type to the profile form. */
@Composable
internal fun PersonalityQuiz(
    onComplete: (String) -> Unit,
    onChooseManually: () -> Unit,
    modifier: Modifier = Modifier
) {
    var answers by rememberSaveable(
        stateSaver = listSaver<List<Int>, Int>(save = { it }, restore = { it })
    ) { mutableStateOf(List(PersonalityQuestions.size) { -1 }) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var showingResult by rememberSaveable { mutableStateOf(false) }
    val result = personalityType(answers)

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your gaming personality", style = MaterialTheme.typography.headlineSmall)
        if (showingResult && result != null) {
            Text("Your suggested type", style = MaterialTheme.typography.titleMedium)
            Text(result, style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary)
            Text("Based on your answers, you tend to prefer:")
            Text(if (result[0] == 'E') "• Thinking and recharging through interaction" else "• Time to reflect and recharge independently")
            Text(if (result[1] == 'S') "• Concrete details and practical experience" else "• Possibilities and new patterns")
            Text(if (result[2] == 'T') "• Comparing options through consistent reasoning" else "• Considering values and how people are affected")
            Text(if (result[3] == 'J') "• Planning and having a clear structure" else "• Flexibility and adapting along the way")
            Text("This is an informal MBTI-style preference quiz, not an official assessment. You can change your type in your profile.",
                style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { onComplete(result) }, modifier = Modifier.fillMaxWidth()) {
                Text("Use $result and continue")
            }
            OutlinedButton(onClick = {
                showingResult = false
                questionIndex = 0
            },
                modifier = Modifier.fillMaxWidth()) { Text("Review my answers") }
        } else {
            val question = PersonalityQuestions[questionIndex]
            Text("12 quick questions about how you like to play. Choose the answer that feels closer to you; there are no right or wrong answers.")
            Text("Question ${questionIndex + 1} of ${PersonalityQuestions.size}",
                style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(
                progress = { (questionIndex + 1).toFloat() / PersonalityQuestions.size },
                modifier = Modifier.fillMaxWidth()
            )
            Text(question.prompt, style = MaterialTheme.typography.titleLarge)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(question.firstAnswer, question.secondAnswer).forEachIndexed { choice, label ->
                    Surface(shape = MaterialTheme.shapes.medium,
                        color = if (answers[questionIndex] == choice) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant) {
                        Row(
                            Modifier.fillMaxWidth().selectable(
                                selected = answers[questionIndex] == choice,
                                role = Role.RadioButton,
                                onClick = { answers = answers.mapIndexed { index, answer ->
                                    if (index == questionIndex) choice else answer
                                } }
                            ).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(selected = answers[questionIndex] == choice, onClick = null)
                            Text(label, Modifier.weight(1f))
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { questionIndex-- }, enabled = questionIndex > 0,
                    modifier = Modifier.weight(1f)) { Text("Previous") }
                Button(
                    enabled = answers[questionIndex] in 0..1,
                    onClick = {
                        if (questionIndex == PersonalityQuestions.lastIndex) showingResult = true
                        else questionIndex++
                    }, modifier = Modifier.weight(1f)
                ) { Text(if (questionIndex == PersonalityQuestions.lastIndex) "See result" else "Next") }
            }
        }
        TextButton(onClick = onChooseManually, modifier = Modifier.fillMaxWidth()) {
            Text("Choose my type manually")
        }
    }
}
