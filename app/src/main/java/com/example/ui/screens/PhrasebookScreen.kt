package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo

enum class PhrasebookCategory(
    val titleRu: String,
    val icon: ImageVector,
    val accent: Color
) {
    WORKSHOP_TOOLS("Инструменты и цех", Icons.Rounded.Build, ArticleDerBlue),
    CLIENT_MEASURE("Замер у клиента", Icons.Rounded.Straighten, StudioIndigo),
    MOUNTING_SAFETY("Монтаж и безопасность", Icons.Rounded.Construction, StudioGold),
    WRAPPING_PRINT("Оклейка и печать", Icons.Rounded.Layers, ArticleDasGreen),
    DEFECTS_HANDOVER("Брак и сдача", Icons.Rounded.ReportProblem, ArticleDieRed)
}

data class WorkshopPhrase(
    val id: String,
    val category: PhrasebookCategory,
    val german: String,
    val russian: String,
    val noteRu: String = ""
)

private val OFFLINE_WORKSHOP_PHRASES: List<WorkshopPhrase> = listOf(
    // 1. Инструменты и цех
    WorkshopPhrase(
        id = "wt_1",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Kannst du mir bitte kurz den Rakel und das Cuttermesser geben?",
        russian = "Можешь, пожалуйста, подать мне ракель и канцелярский нож?",
        noteRu = "Вежливая просьба коллеге в цеху"
    ),
    WorkshopPhrase(
        id = "wt_2",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Wo liegt der Akkuschrauber? Der Akku ist leer.",
        russian = "Где лежит шуруповёрт? Аккумулятор разрядился.",
        noteRu = "der Akku ist leer — батарея села"
    ),
    WorkshopPhrase(
        id = "wt_3",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Ich brauche noch frische Abbrechklingen und Isopropanol.",
        russian = "Мне нужны ещё свежие сегментные лезвия и изопропанол.",
        noteRu = "Обезжириватель перед оклейкой"
    ),
    WorkshopPhrase(
        id = "wt_4",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Können wir das Alu-Dibond heute noch auf der Fräse schneiden?",
        russian = "Мы сможем сегодня ещё раскроить алюмокомпозит на фрезере?",
        noteRu = "auf der Fräse — на фрезерном станке (Dativ)"
    ),
    WorkshopPhrase(
        id = "wt_5",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Halte bitte das Profil kurz fest, ich bohre das Loch.",
        russian = "Подержи, пожалуйста, профиль, я просверлю отверстие.",
        noteRu = "festhalten — крепко держать"
    ),
    WorkshopPhrase(
        id = "wt_6",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Haben wir noch genug Klebefolie in Weiß matt auf Lager?",
        russian = "У нас на складе ещё хватит белой матовой плёнки?",
        noteRu = "auf Lager — в наличии на складе"
    ),
    WorkshopPhrase(
        id = "wt_7",
        category = PhrasebookCategory.WORKSHOP_TOOLS,
        german = "Lass uns das Schild erst entgraten und sauber abwischen.",
        russian = "Давай сначала снимем заусенцы с вывески и чисто протрём её.",
        noteRu = "entgraten — убирать острые края после резки"
    ),

    // 2. Замер у клиента
    WorkshopPhrase(
        id = "cm_1",
        category = PhrasebookCategory.CLIENT_MEASURE,
        german = "Guten Tag! Ich bin für das Aufmaß der Fassade hier.",
        russian = "Добрый день! Я приехал на замер фасада.",
        noteRu = "das Aufmaß — официальный замер объекта"
    ),
    WorkshopPhrase(
        id = "cm_2",
        category = PhrasebookCategory.CLIENT_MEASURE,
        german = "Darf ich kurz ein paar Fotos von der Wand und dem Stromanschluss machen?",
        russian = "Можно я сделаю пару фото стены и вывода электричества?",
        noteRu = "der Stromanschluss — точка подключения 230V"
    ),
    WorkshopPhrase(
        id = "cm_3",
        category = PhrasebookCategory.CLIENT_MEASURE,
        german = "Aus welchem Material besteht die Fassade — Beton, Ziegel oder Dämmung?",
        russian = "Из какого материала фасад — бетон, кирпич или утеплитель?",
        noteRu = "die Dämmung / WDVS — утепление, нужны спецдюбели"
    ),
    WorkshopPhrase(
        id = "cm_4",
        category = PhrasebookCategory.CLIENT_MEASURE,
        german = "Wo genau soll der Leuchtkasten später hängen?",
        russian = "Где именно позже должен висеть световой короб?",
        noteRu = "soll hängen — планируется повесить"
    ),
    WorkshopPhrase(
        id = "cm_5",
        category = PhrasebookCategory.CLIENT_MEASURE,
        german = "Gibt es hier schon eine 230-Volt-Leitung für die LED-Beleuchtung?",
        russian = "Здесь уже есть провод 230 Вольт для светодиодной подсветки?",
        noteRu = "die Leitung — кабель / проводка"
    ),
    WorkshopPhrase(
        id = "cm_6",
        category = PhrasebookCategory.CLIENT_MEASURE,
        german = "Wir schicken Ihnen morgen eine Fotomontage zur Freigabe.",
        russian = "Мы пришлём вам завтра фотопривязку на согласование.",
        noteRu = "die Freigabe — утверждение макета клиентом"
    ),

    // 3. Монтаж и безопасность
    WorkshopPhrase(
        id = "ms_1",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Bitte den Bereich unter der Leiter absperren!",
        russian = "Пожалуйста, огородите зону под лестницей!",
        noteRu = "Обязательно по ТБ на улице и в ТЦ"
    ),
    WorkshopPhrase(
        id = "ms_2",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Ist der Strom sicher abgeschaltet? Ich prüfe kurz mit dem Spannungsprüfer.",
        russian = "Электричество точно отключено? Я проверю индикатором напряжения.",
        noteRu = "Безопасность перед подключением блока питания"
    ),
    WorkshopPhrase(
        id = "ms_3",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Schau mal von unten: Hängt der Schriftzug gerade im Wasser?",
        russian = "Посмотри снизу: надпись висит ровно по уровню?",
        noteRu = "im Wasser sein — в уровне (жаргон монтажников)"
    ),
    WorkshopPhrase(
        id = "ms_4",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Links muss es noch drei Millimeter hoch, rechts passt es.",
        russian = "Слева нужно ещё на три миллиметра выше, справа идеально.",
        noteRu = "passt — подходит / точно встало"
    ),
    WorkshopPhrase(
        id = "ms_5",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Für diese Wand brauchen wir Schwerlastdübel und Gewindestangen.",
        russian = "Для этой стены нам нужны усиленные дюбели и резьбовые шпильки.",
        noteRu = "Тяжёлые короба и объёмные буквы"
    ),
    WorkshopPhrase(
        id = "ms_6",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Wir brauchen für die Montage eine Hebebühne oder ein Rollgerüst.",
        russian = "Для монтажа нам понадобится подъёмник или передвижные леса.",
        noteRu = "die Hebebühne — автовышка / ножничный подъёмник"
    ),
    WorkshopPhrase(
        id = "ms_7",
        category = PhrasebookCategory.MOUNTING_SAFETY,
        german = "Bitte die Bohrschablone erst mit Kreppband ausrichten.",
        russian = "Сначала выровняй, пожалуйста, шаблон для сверления малярным скотчем.",
        noteRu = "die Bohrschablone — трафарет для сверления"
    ),

    // 4. Оклейка и печать
    WorkshopPhrase(
        id = "wp_1",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Der Untergrund muss absolut sauber, trocken und fettfrei sein.",
        russian = "Поверхность должна быть абсолютно чистой, сухой и обезжиренной.",
        noteRu = "Главное правило перед оклейкой авто и витрин"
    ),
    WorkshopPhrase(
        id = "wp_2",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Kleben wir das Schaufenster nass oder trocken?",
        russian = "Мы клеим эту витрину «на мокрую» или «на сухую»?",
        noteRu = "nass verkleben — с мыльной водой"
    ),
    WorkshopPhrase(
        id = "wp_3",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Wird die Schrift von innen spiegelverkehrt oder von außen geklebt?",
        russian = "Надпись клеится изнутри зеркально или снаружи?",
        noteRu = "spiegelverkehrt — в зеркальном отражении"
    ),
    WorkshopPhrase(
        id = "wp_4",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Vorsicht mit dem Heißluftföhn, die Folie nicht überdehnen!",
        russian = "Осторожно с промышленным феном, не перетяни плёнку!",
        noteRu = "überdehnen — перегреть и перерастянуть винил"
    ),
    WorkshopPhrase(
        id = "wp_5",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Der Druck muss noch 24 Stunden ausgasen, bevor wir laminieren.",
        russian = "Печать должна ещё 24 часа выветриться, прежде чем мы заламинируем.",
        noteRu = "ausgasen — выход сольвента перед ламинацией"
    ),
    WorkshopPhrase(
        id = "wp_6",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Kannst du die Folie schon entgittern und Übertragungspapier aufziehen?",
        russian = "Можешь уже выбрать лишнюю плёнку и накатать монтажку?",
        noteRu = "entgittern — выборка плоттерной резки"
    ),
    WorkshopPhrase(
        id = "wp_7",
        category = PhrasebookCategory.WRAPPING_PRINT,
        german = "Hier ist noch eine kleine Luftblase — ich steche sie vorsichtig an.",
        russian = "Тут ещё маленький пузырь воздуха — я аккуратно проколю его.",
        noteRu = "anstechen — проколоть иглой для оклейки"
    ),

    // 5. Брак и сдача
    WorkshopPhrase(
        id = "dh_1",
        category = PhrasebookCategory.DEFECTS_HANDOVER,
        german = "Stopp, der Farbton passt nicht zum RAL-Muster des Kunden.",
        russian = "Стоп, оттенок не совпадает с образцом RAL клиента.",
        noteRu = "Вовремя остановить печать при несовпадении цвета"
    ),
    WorkshopPhrase(
        id = "dh_2",
        category = PhrasebookCategory.DEFECTS_HANDOVER,
        german = "Im Druck sind Streifen — wir müssen die Druckköpfe reinigen.",
        russian = "На печати полосы — нам нужно прочистить печатающие головки.",
        noteRu = "Streifen — полошение принтера"
    ),
    WorkshopPhrase(
        id = "dh_3",
        category = PhrasebookCategory.DEFECTS_HANDOVER,
        german = "Auf dem Acrylglas ist leider ein Kratzer, wir müssen es neu schneiden.",
        russian = "На акриле, к сожалению, царапина, придётся вырезать заново.",
        noteRu = "der Kratzer — царапина"
    ),
    WorkshopPhrase(
        id = "dh_4",
        category = PhrasebookCategory.DEFECTS_HANDOVER,
        german = "Wir sind mit der Montage fertig. Möchten Sie kurz alles anschauen?",
        russian = "Мы закончили монтаж. Хотите всё быстро посмотреть?",
        noteRu = "Вежливое приглашение клиента на приёмку"
    ),
    WorkshopPhrase(
        id = "dh_5",
        category = PhrasebookCategory.DEFECTS_HANDOVER,
        german = "Wenn alles passt, unterschreiben Sie bitte hier den Montagebericht.",
        russian = "Если всё устраивает, подпишите, пожалуйста, здесь акт монтажа.",
        noteRu = "der Montagebericht / Abnahmeprotokoll — акт приёмки"
    ),
    WorkshopPhrase(
        id = "dh_6",
        category = PhrasebookCategory.DEFECTS_HANDOVER,
        german = "Bitte das Fahrzeug 48 Stunden nicht in der Waschanlage waschen.",
        russian = "Пожалуйста, не мойте машину на автомойке ближайшие 48 часов.",
        noteRu = "Важная памятка клиенту после оклейки авто"
    )
)

@Composable
fun PhrasebookScreen(
    onSpeak: (text: String, slow: Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = {
        onStopSpeaking()
        onBack()
    })

    var selectedCategory by remember { mutableStateOf<PhrasebookCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var fullscreenPhrase by remember { mutableStateOf<WorkshopPhrase?>(null) }

    val filteredPhrases = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        OFFLINE_WORKSHOP_PHRASES.filter { phrase ->
            val matchCat = selectedCategory == null || phrase.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                phrase.german.lowercase().contains(q) ||
                phrase.russian.lowercase().contains(q) ||
                phrase.noteRu.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    StudioCanvasBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Tactile3DIconButton(
                            onClick = {
                                onStopSpeaking()
                                onBack()
                            },
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Назад",
                            size = 44.dp,
                            modifier = Modifier.testTag("phrasebook_back_button")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Разговорник на объекте",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Офлайн · ${OFFLINE_WORKSHOP_PHRASES.size} готовых фраз для цеха и монтажа",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Instant Search Field
                item {
                    Recessed3DTray(
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ArticleDerBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Найти фразу: замер, фасад, пузырь, RAL…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    cursorBrush = SolidColor(ArticleDerBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phrasebook_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Очистить",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Category Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Tactile3DChip(
                                label = "Все (${OFFLINE_WORKSHOP_PHRASES.size})",
                                selected = selectedCategory == null,
                                accentColor = ArticleDerBlue,
                                onClick = { selectedCategory = null },
                                modifier = Modifier.testTag("phrasebook_cat_all")
                            )
                        }
                        items(PhrasebookCategory.entries, key = { it.name }) { cat ->
                            val count = OFFLINE_WORKSHOP_PHRASES.count { it.category == cat }
                            Tactile3DChip(
                                label = "${cat.titleRu} ($count)",
                                selected = selectedCategory == cat,
                                accentColor = cat.accent,
                                leadingIcon = cat.icon,
                                onClick = { selectedCategory = cat },
                                modifier = Modifier.testTag("phrasebook_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                if (filteredPhrases.isEmpty()) {
                    item {
                        Sculpted3DCard(
                            cornerRadius = 20.dp,
                            contentPadding = PaddingValues(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "По запросу «$searchQuery» фразы не найдены. Попробуйте другое ключевое слово.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredPhrases, key = { it.id }) { phrase ->
                        PhrasebookItemCard(
                            phrase = phrase,
                            onSpeakNormal = { onSpeak(phrase.german, false) },
                            onSpeakSlow = { onSpeak(phrase.german, true) },
                            onShowFullscreen = { fullscreenPhrase = phrase }
                        )
                    }
                }
            }
        }
    }

    fullscreenPhrase?.let { activePhrase ->
        FullscreenPhraseDialog(
            phrase = activePhrase,
            onSpeak = { slow -> onSpeak(activePhrase.german, slow) },
            onDismiss = { fullscreenPhrase = null }
        )
    }
}

@Composable
private fun PhrasebookItemCard(
    phrase: WorkshopPhrase,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onShowFullscreen: () -> Unit
) {
    val accent = phrase.category.accent
    Sculpted3DCard(
        cornerRadius = 20.dp,
        lipDepth = 4.dp,
        contentPadding = PaddingValues(15.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phrasebook_item_${phrase.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = phrase.category.icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = phrase.category.titleRu,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clickable(onClick = onShowFullscreen)
                        .testTag("phrasebook_fullscreen_${phrase.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Показать крупно",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Крупно",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = phrase.german,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = phrase.russian,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (phrase.noteRu.isNotBlank()) {
                Text(
                    text = "💡 ${phrase.noteRu}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tactile3DButton(
                    onClick = onSpeakNormal,
                    variant = Tactile3DButtonVariant.Primary,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("phrasebook_speak_${phrase.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Озвучить",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Tactile3DButton(
                    onClick = onSpeakSlow,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("phrasebook_slow_${phrase.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = null,
                        tint = ArticleDerBlue,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Медленно",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun FullscreenPhraseDialog(
    phrase: WorkshopPhrase,
    onSpeak: (slow: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ПОКАЗАТЬ КОЛЛЕГЕ / КЛИЕНТУ",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = phrase.category.accent
                    )
                    Tactile3DIconButton(
                        onClick = onDismiss,
                        icon = Icons.Rounded.Close,
                        contentDescription = "Закрыть",
                        size = 44.dp,
                        modifier = Modifier.testTag("phrasebook_fullscreen_close")
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = phrase.german,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 32.sp,
                            lineHeight = 40.sp
                        ),
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = phrase.category.accent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, phrase.category.accent.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = phrase.russian,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tactile3DButton(
                        onClick = { onSpeak(false) },
                        variant = Tactile3DButtonVariant.Primary,
                        cornerRadius = 18.dp,
                        lipDepth = 4.5.dp,
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("phrasebook_fullscreen_speak")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Озвучить",
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Tactile3DButton(
                        onClick = { onSpeak(true) },
                        variant = Tactile3DButtonVariant.Secondary,
                        cornerRadius = 18.dp,
                        lipDepth = 4.5.dp,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("phrasebook_fullscreen_slow")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SlowMotionVideo,
                            contentDescription = null,
                            tint = ArticleDerBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Медленно",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
