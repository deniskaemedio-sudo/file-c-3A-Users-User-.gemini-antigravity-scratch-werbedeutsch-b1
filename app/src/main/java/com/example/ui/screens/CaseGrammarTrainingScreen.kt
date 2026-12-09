package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo

private data class CaseClozeQuestion(
    val id: String,
    val wordId: Long?,
    val caseBadge: String, // "Dativ" or "Akkusativ"
    val sentenceWithBlankDe: String,
    val completedSentenceDe: String,
    val translationRu: String,
    val correctOption: String,
    val options: List<String>,
    val ruleRu: String
)

private fun buildCaseGrammarQuestions(words: List<WordEntity>): List<CaseClozeQuestion> {
    val curated = listOf(
        CaseClozeQuestion(
            id = "cur_1", wordId = null, caseBadge = "Dativ",
            sentenceWithBlankDe = "Wir messen die Fassadenbreite mit ___ Lasermessgerät.",
            completedSentenceDe = "Wir messen die Fassadenbreite mit dem Lasermessgerät.",
            translationRu = "Мы замеряем ширину фасада лазерным дальномером.",
            correctOption = "dem", options = listOf("dem", "das", "den", "der"),
            ruleRu = "Предлог «mit» всегда требует Dativ. das Lasermessgerät → dem."
        ),
        CaseClozeQuestion(
            id = "cur_2", wordId = null, caseBadge = "Dativ",
            sentenceWithBlankDe = "Ich streiche die Luftblase mit ___ Rakel sauber aus.",
            completedSentenceDe = "Ich streiche die Luftblase mit dem Rakel sauber aus.",
            translationRu = "Я аккуратно выгоняю пузырь воздуха ракелем.",
            correctOption = "dem", options = listOf("dem", "den", "der", "das"),
            ruleRu = "«mit» + Dativ: мужской род (der Rakel) в Dativ меняется на «dem»."
        ),
        CaseClozeQuestion(
            id = "cur_3", wordId = null, caseBadge = "Akkusativ",
            sentenceWithBlankDe = "Wir montieren den Leuchtkasten direkt an ___ Fassade.",
            completedSentenceDe = "Wir montieren den Leuchtkasten direkt an die Fassade.",
            translationRu = "Мы монтируем световой короб прямо на фасад (куда?).",
            correctOption = "die", options = listOf("die", "der", "den", "dem"),
            ruleRu = "Вопрос «куда?» (Wohin?) → Akkusativ. die Fassade остаётся «die»."
        ),
        CaseClozeQuestion(
            id = "cur_4", wordId = null, caseBadge = "Dativ",
            sentenceWithBlankDe = "Das neue Firmenschild hängt schon an ___ Fassade.",
            completedSentenceDe = "Das neue Firmenschild hängt schon an der Fassade.",
            translationRu = "Новая вывеска фирмы уже висит на фасаде (где?).",
            correctOption = "der", options = listOf("der", "die", "dem", "den"),
            ruleRu = "Вопрос «где?» (Wo?) → Dativ. Женский род (die Fassade) → «der»."
        ),
        CaseClozeQuestion(
            id = "cur_5", wordId = null, caseBadge = "Akkusativ",
            sentenceWithBlankDe = "Kannst du mir bitte ___ Heißluftföhn kurz reichen?",
            completedSentenceDe = "Kannst du mir bitte den Heißluftföhn kurz reichen?",
            translationRu = "Можешь подать мне строительный фен на секунду?",
            correctOption = "den", options = listOf("den", "der", "dem", "das"),
            ruleRu = "Глагол «reichen» (подать что?) требует Akkusativ: der Heißluftföhn → «den»."
        ),
        CaseClozeQuestion(
            id = "cur_6", wordId = null, caseBadge = "Dativ",
            sentenceWithBlankDe = "Auf ___ Hubarbeitsbühne tragen wir immer den Sicherheitsgurt.",
            completedSentenceDe = "Auf der Hubarbeitsbühne tragen wir immer den Sicherheitsgurt.",
            translationRu = "На автовышке (где?) мы всегда носим страховочный пояс.",
            correctOption = "der", options = listOf("der", "die", "dem", "den"),
            ruleRu = "Вопрос «где?» (Wo?) → Dativ. Женский род (die Hubarbeitsbühne) → «der»."
        ),
        CaseClozeQuestion(
            id = "cur_7", wordId = null, caseBadge = "Akkusativ",
            sentenceWithBlankDe = "Ohne ___ schriftliche Druckfreigabe starten wir die Produktion nicht.",
            completedSentenceDe = "Ohne die schriftliche Druckfreigabe starten wir die Produktion nicht.",
            translationRu = "Без письменного согласования печати мы не запускаем производство.",
            correctOption = "die", options = listOf("die", "der", "den", "dem"),
            ruleRu = "Предлог «ohne» всегда требует Akkusativ: die Druckfreigabe → «die»."
        ),
        CaseClozeQuestion(
            id = "cur_8", wordId = null, caseBadge = "Dativ",
            sentenceWithBlankDe = "Nach ___ Digitaldruck muss die Folie erst 24 Stunden ausgasen.",
            completedSentenceDe = "Nach dem Digitaldruck muss die Folie erst 24 Stunden ausgasen.",
            translationRu = "После цифровой печати плёнка должна 24 часа выветриваться.",
            correctOption = "dem", options = listOf("dem", "den", "der", "das"),
            ruleRu = "Предлог «nach» всегда требует Dativ: der Digitaldruck → «dem»."
        ),
        CaseClozeQuestion(
            id = "cur_9", wordId = null, caseBadge = "Dativ",
            sentenceWithBlankDe = "Unter ___ Schutzfolie ist die Alu-Verbundplatte komplett kratzerfrei.",
            completedSentenceDe = "Unter der Schutzfolie ist die Alu-Verbundplatte komplett kratzerfrei.",
            translationRu = "Под защитной плёнкой композитный лист абсолютно без царапин.",
            correctOption = "der", options = listOf("der", "die", "dem", "das"),
            ruleRu = "«unter» на вопрос «где?» → Dativ: die Schutzfolie → «der»."
        ),
        CaseClozeQuestion(
            id = "cur_10", wordId = null, caseBadge = "Akkusativ",
            sentenceWithBlankDe = "Für ___ Außenbereich brauchen wir unbedingt ein Netzteil mit IP67.",
            completedSentenceDe = "Für den Außenbereich brauchen wir unbedingt ein Netzteil mit IP67.",
            translationRu = "Для наружного применения нам обязательно нужен блок питания IP67.",
            correctOption = "den", options = listOf("den", "dem", "der", "das"),
            ruleRu = "Предлог «für» всегда требует Akkusativ: der Außenbereich → «den»."
        )
    )

    // Dynamically generate additional Cloze exercises from user's scoped singular nouns!
    val nouns = words.filter { it.isEligibleForArticleSprint }.shuffled().take(8)
    val dynamic = nouns.mapIndexed { idx, w ->
        val term = w.germanWord.trim()
        val ru = w.russianTranslation.trim()
        val useDativ = idx % 2 == 0
        if (useDativ) {
            val correct = when (w.parsedType) {
                WordType.DER -> "dem"
                WordType.DIE -> "der"
                WordType.DAS -> "dem"
                else -> "dem"
            }
            CaseClozeQuestion(
                id = "dyn_dat_${w.id}",
                wordId = w.id,
                caseBadge = "Dativ",
                sentenceWithBlankDe = "In der Werkstatt arbeiten wir heute mit ___ $term.",
                completedSentenceDe = "In der Werkstatt arbeiten wir heute mit $correct $term.",
                translationRu = "В цеху мы сегодня работаем с «$ru».",
                correctOption = correct,
                options = listOf("dem", "der", "den", "das").shuffled(),
                ruleRu = "«mit» всегда требует Dativ: ${w.fullGermanDisplay} → «$correct $term»."
            )
        } else {
            val correct = when (w.parsedType) {
                WordType.DER -> "den"
                WordType.DIE -> "die"
                WordType.DAS -> "das"
                else -> "den"
            }
            CaseClozeQuestion(
                id = "dyn_akk_${w.id}",
                wordId = w.id,
                caseBadge = "Akkusativ",
                sentenceWithBlankDe = "Hast du ___ $term schon für den Auftrag vorbereitet?",
                completedSentenceDe = "Hast du $correct $term schon für den Auftrag vorbereitet?",
                translationRu = "Ты уже подготовил(а) «$ru» для заказа?",
                correctOption = correct,
                options = listOf("den", "die", "das", "dem").shuffled(),
                ruleRu = "«vorbereiten» (подготовить что?) требует Akkusativ: ${w.fullGermanDisplay} → «$correct $term»."
            )
        }
    }

    return (curated.shuffled().take(8) + dynamic).shuffled().take(12)
}

@Composable
fun CaseGrammarTrainingScreen(
    words: List<WordEntity>,
    title: String,
    onMarkMistake: (Long, Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var restartSeed by remember { mutableIntStateOf(0) }
    val questions = remember(words, restartSeed) { buildCaseGrammarQuestions(words) }
    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var correctCount by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(currentIndex, questions) { mutableStateOf<String?>(null) }

    val current = questions.getOrNull(currentIndex)

    StudioCanvasBackground(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tactile3DIconButton(
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        modifier = Modifier.testTag("grammar_back_button")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (questions.isNotEmpty()) {
                            val shown = (currentIndex + 1).coerceAtMost(questions.size)
                            Text(
                                text = "Задание $shown из ${questions.size} · Верно: $correctCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Dat / Akk",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = StudioGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (current == null) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Sculpted3DCard(
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grammar_summary_card")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Tactile3DIconBadge(
                                    icon = Icons.Rounded.EmojiEvents,
                                    containerColor = StudioGold,
                                    size = 64.dp,
                                    iconSize = 34.dp,
                                    cornerRadius = 18.dp
                                )
                                Text(
                                    text = "Падежи отработаны!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Правильных ответов: $correctCount из ${questions.size}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Tactile3DButton(
                                        onClick = {
                                            restartSeed += 1
                                            currentIndex = 0
                                            correctCount = 0
                                        },
                                        variant = Tactile3DButtonVariant.Secondary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ещё раз", fontWeight = FontWeight.Bold)
                                    }
                                    Tactile3DButton(
                                        onClick = onBack,
                                        variant = Tactile3DButtonVariant.Primary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Готово", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    ThreeDProgressBar(
                        progress = currentIndex.toFloat() / questions.size.toFloat(),
                        fillColor = StudioGold,
                        height = 12.dp
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val isAnswered = selectedOption != null
                        val isCorrect = selectedOption == current.correctOption

                        // Sentence Card
                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (current.caseBadge == "Dativ") {
                                            StudioIndigo.copy(alpha = 0.14f)
                                        } else {
                                            ArticleDerBlue.copy(alpha = 0.14f)
                                        }
                                    ) {
                                        Text(
                                            text = "Падеж: ${current.caseBadge}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = if (current.caseBadge == "Dativ") StudioIndigo else ArticleDerBlue,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (isAnswered) {
                                        SpeakIconButton(
                                            onClick = { onSpeak(current.completedSentenceDe) },
                                            accentColor = ArticleDerBlue,
                                            contentDescription = "Озвучить предложение",
                                            testTagName = "grammar_speak_sentence"
                                        )
                                    }
                                }

                                Text(
                                    text = if (isAnswered) current.completedSentenceDe else current.sentenceWithBlankDe,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = current.translationRu,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 2x2 Tactile 3D Option Keys
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            current.options.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { option ->
                                        val isPicked = selectedOption == option
                                        val isRightOpt = option == current.correctOption
                                        val variant = when {
                                            !isAnswered -> Tactile3DButtonVariant.Secondary
                                            isRightOpt -> Tactile3DButtonVariant.Green
                                            isPicked -> Tactile3DButtonVariant.Red
                                            else -> Tactile3DButtonVariant.Secondary
                                        }
                                        Tactile3DButton(
                                            onClick = {
                                                if (!isAnswered) {
                                                    selectedOption = option
                                                    val ok = option == current.correctOption
                                                    if (ok) correctCount += 1
                                                    current.wordId?.let { id -> onMarkMistake(id, !ok) }
                                                    onSpeak(current.completedSentenceDe)
                                                }
                                            },
                                            variant = variant,
                                            enabled = !isAnswered || isRightOpt || isPicked,
                                            cornerRadius = 18.dp,
                                            lipDepth = 4.5.dp,
                                            contentPadding = PaddingValues(vertical = 15.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("grammar_option_$option")
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Grammar Rule Feedback
                        if (isAnswered) {
                            val accent = if (isCorrect) ArticleDasGreen else ArticleDieRed
                            Sculpted3DCard(
                                cornerRadius = 20.dp,
                                borderColor = accent.copy(alpha = 0.45f),
                                contentPadding = PaddingValues(15.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("grammar_rule_card")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (isCorrect) "Точно в цель!" else "Правильный вариант: «${current.correctOption}»",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accent
                                        )
                                    }
                                    Text(
                                        text = current.ruleRu,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (selectedOption != null) {
                        Tactile3DButton(
                            onClick = { currentIndex += 1 },
                            variant = Tactile3DButtonVariant.Primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grammar_next_button")
                        ) {
                            Text(
                                text = if (currentIndex >= questions.lastIndex) "Показать итоги" else "Дальше",
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
