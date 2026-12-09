package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_3
import com.example.data.model.TermTag.EQUIPMENT
import com.example.data.model.TermTag.MATERIAL
import com.example.data.model.TermTag.PRACTICE
import com.example.data.model.TermTag.TOOL
import com.example.data.model.WordEntity
import com.example.data.model.WordType.DAS
import com.example.data.model.WordType.DER
import com.example.data.model.WordType.DIE

/**
 * Stage 3: Печать и плоттер (Druck & Plotten).
 */
internal object SeedStage3 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (6) ====================
        SeedHelpers.noun(
            german = "Schneideplotter", type = DER, plural = "Pl: -",
            ru = "режущий плоттер", stage = STAGE_3, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Leg bitte die schwarze Folie in den Schneideplotter ein.",
            exRu = "Заправь, пожалуйста, чёрную плёнку в режущий плоттер.",
            workshop = "Plotter / Summa", breakdown = "schneiden + der Plotter",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Großformatdrucker", type = DER, plural = "Pl: -",
            ru = "широкоформатный принтер", stage = STAGE_3, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Der Großformatdrucker druckt gerade das Banner.",
            exRu = "Широкоформатный принтер сейчас печатает баннер.",
            workshop = "LFP / Roland / Mimaki", breakdown = "Großformat + der Drucker",
            schematic = "grossformatdrucker", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Laminator", type = DER, plural = "Pl: -en",
            ru = "ламинатор", stage = STAGE_3, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Nach dem Druck muss der Aufkleber durch den Laminator.",
            exRu = "После печати наклейка должна пройти через ламинатор.",
            workshop = "Kaltlaminator", breakdown = "laminieren + -tor (муж. род)",
            schematic = "laminator", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ausgasen", type = DAS, plural = "Sg",
            ru = "дегазация / просушка краски перед ламинацией", stage = STAGE_3, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Nach dem Lösemitteldruck braucht die Folie 24 Stunden zum Ausgasen.",
            exRu = "После сольвентной печати плёнке нужно 24 часа на просушку (дегазацию).",
            workshop = "Ablüften lassen", breakdown = "aus- + das Gas (глагол → das)",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Entgitterpinzette", type = DIE, plural = "Pl: -n",
            ru = "пинцет для выборки", stage = STAGE_3, tag = TOOL, difficulty = BASIS,
            exDe = "Mit der Entgitterpinzette geht die Arbeit schneller.",
            exRu = "С пинцетом для выборки работа идёт быстрее.",
            workshop = "Weeding-Pinzette", breakdown = "entgittern + die Pinzette",
            schematic = "entgitterpinzette", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Übertragungsfolie", type = DIE, plural = "Pl: -n",
            ru = "монтажная плёнка", stage = STAGE_3, tag = MATERIAL, difficulty = BASIS,
            exDe = "Wir kleben die Übertragungsfolie auf das entgitterte Logo.",
            exRu = "Мы наносим монтажную плёнку на выбранный логотип.",
            workshop = "Application Tape / Transferfolie", breakdown = "Übertragung + die Folie",
            schematic = "uebertragungsfolie", nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (17) ====================
        SeedHelpers.noun(
            german = "Trägerpapier", type = DAS, plural = "Pl: -e",
            ru = "подложка плёнки (силиконизированная бумага)", stage = STAGE_3, tag = MATERIAL, difficulty = BASIS,
            exDe = "Beim Plotten darf das Messer das Trägerpapier nicht durchschneiden.",
            exRu = "При плоттерной резке нож не должен прорезать подложку насквозь.",
            workshop = "Liner / Silikonpapier", breakdown = "Träger + das Papier (→ das!)",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schleppmesser", type = DAS, plural = "Pl: -",
            ru = "флюгерный нож плоттера", stage = STAGE_3, tag = TOOL, difficulty = MEISTER,
            exDe = "Wenn die Buchstaben ausfransen, ist das Schleppmesser stumpf und muss neu.",
            exRu = "Если края букв махрятся, флюгерный нож затупился и его пора менять.",
            workshop = "Plottermesser / 45°-Messer", breakdown = "schleppen + das Messer (→ das!)",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Stahllineal", type = DAS, plural = "Pl: -e",
            ru = "стальная линейка (для резки ножом)", stage = STAGE_3, tag = TOOL, difficulty = BASIS,
            exDe = "Schneide das Schild immer an einem schweren Stahllineal mit Fingerschutz.",
            exRu = "Режь табличку всегда по тяжёлой стальной линейке с защитой пальцев.",
            workshop = "Sicherheitslineal", breakdown = "Stahl + das Lineal (→ das!)",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schneidematte", type = DIE, plural = "Pl: -n",
            ru = "раскройный коврик (самовосстанавливающийся)", stage = STAGE_3, tag = TOOL, difficulty = BASIS,
            exDe = "Leg die Drucke auf die Schneidematte, damit die Tischplatte ganz bleibt.",
            exRu = "Положи отпечатки на раскройный коврик, чтобы не испортить столешницу.",
            workshop = "Unterlage / Cutting Mat", breakdown = "schneiden + die Matte",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Druckkopf", type = DER, plural = "Pl: Druckköpfe",
            ru = "печатная голова принтера", stage = STAGE_3, tag = EQUIPMENT, difficulty = MEISTER,
            exDe = "Jeden Morgen machen wir einen Düsentest, um den Druckkopf zu prüfen.",
            exRu = "Каждое утро мы делаем тест дюз, чтобы проверить печатную голову.",
            workshop = "Printhead / Düsentest", breakdown = "Druck + der Kopf",
            schematic = "grossformatdrucker", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Tinte", type = DIE, plural = "Pl: -n",
            ru = "чернила (сольвентные / латексные / УФ)", stage = STAGE_3, tag = MATERIAL, difficulty = BASIS,
            exDe = "Die gelbe Tinte ist fast leer — bitte leg eine neue Kartusche bereit.",
            exRu = "Жёлтые чернила почти закончились — приготовь, пожалуйста, новый картридж.",
            workshop = "Eco-Solvent / Latex-Tinte", breakdown = "die Tinte (-e → die)",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kartusche", type = DIE, plural = "Pl: -n",
            ru = "картридж (для принтера или герметика)", stage = STAGE_3, tag = MATERIAL, difficulty = BASIS,
            exDe = "Schüttle die weiße Kartusche leicht, bevor du sie in den Drucker steckst.",
            exRu = "Слегка встряхни белый картридж перед тем, как вставить его в принтер.",
            workshop = "Tintenkartusche", breakdown = "die Kartusche (-e → die)",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schutzlaminat", type = DAS, plural = "Pl: -e",
            ru = "защитный ламинат (матовый / глянцевый УФ)", stage = STAGE_3, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Das matte Schutzlaminat verhindert Spiegelungen im Schaufenster.",
            exRu = "Матовый защитный ламинат предотвращает блики на витрине.",
            workshop = "UV-Laminat / Kaltlaminat", breakdown = "Schutz + das Laminat",
            schematic = "laminator", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Rolle", type = DIE, plural = "Pl: -n",
            ru = "рулон (плёнки, баннера, ламината)", stage = STAGE_3, tag = MATERIAL, difficulty = BASIS,
            exDe = "Eine volle Rolle Selbstklebefolie ist meistens 50 Meter lang.",
            exRu = "Полный рулон самоклеящейся плёнки обычно имеет длину 50 метров.",
            workshop = "Folienrolle / Rollenware", breakdown = "die Rolle (-e → die)",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Andruckrolle", type = DIE, plural = "Pl: -n",
            ru = "прижимной ролик (плоттера / принтера)", stage = STAGE_3, tag = EQUIPMENT, difficulty = WERKSTATT,
            exDe = "Positioniere die Andruckrollen genau auf den blauen Markierungen.",
            exRu = "Выставь прижимные ролики точно по синим меткам.",
            workshop = "Pinch Roller", breakdown = "Andruck + die Rolle",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Andruck", type = DER, plural = "Pl: -e",
            ru = "пробный оттиск / цветопроба на плёнке", stage = STAGE_3, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Wir machen erst einen kleinen Andruck, um das Firmenrot zu kontrollieren.",
            exRu = "Сначала мы сделаем небольшой пробный отпечаток, чтобы проверить фирменный красный.",
            workshop = "Testdruck / Probedruck", breakdown = "an- + der Druck",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Fehldruck", type = DER, plural = "Pl: -e",
            ru = "брак печати", stage = STAGE_3, tag = PRACTICE, difficulty = BASIS,
            exDe = "Wegen eines Düsenausfalls hatten wir leider zwei Meter Fehldruck.",
            exRu = "Из-за выпадения дюз у нас, к сожалению, вышло два метра брака печати.",
            workshop = "Ausschuss / Druckfehler", breakdown = "fehl + der Druck",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Streifen", type = DER, plural = "Pl: -",
            ru = "полоса / полошение при печати (banding)", stage = STAGE_3, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Im blauen Hintergrund sind feine Streifen — wir müssen den Druckkopf reinigen.",
            exRu = "На синем фоне видны тонкие полосы — нужно почистить печатную голову.",
            workshop = "Banding / Druckstreifen", breakdown = "der Streifen (-en → обычно der)",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Verschnitt", type = DER, plural = "Sg",
            ru = "обрезки / отход материала при раскрое", stage = STAGE_3, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Durch geschicktes Verschachteln im RIP sparen wir 20 Prozent Verschnitt.",
            exRu = "За счёт грамотной раскладки в RIP мы экономим 20 процентов обрезков.",
            workshop = "Materialabfall / Reststück", breakdown = "ver- + der Schnitt",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Entgittermesser", type = DAS, plural = "Pl: -",
            ru = "нож-крючок / скальпель для выборки плёнки", stage = STAGE_3, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Kleine Buchstaben hebe ich am liebsten mit dem spitzen Entgittermesser aus.",
            exRu = "Мелкие буквы я предпочитаю выбирать острым ножом для выборки.",
            workshop = "Weeding-Haken / Skalpell", breakdown = "entgittern + das Messer",
            schematic = "entgitterpinzette", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Anpressdruck", type = DER, plural = "Pl: Anpressdrücke",
            ru = "давление ножа плоттера / прижим валов", stage = STAGE_3, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Mach erst einen Testschnitt, um den richtigen Anpressdruck einzustellen.",
            exRu = "Сначала сделай тестовый рез, чтобы настроить правильное давление ножа.",
            workshop = "Messerdruck / Grammzahl", breakdown = "anpressen + der Druck",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Digitaldruck", type = DER, plural = "Pl: -e",
            ru = "широкоформатная цифровая печать", stage = STAGE_3, tag = PRACTICE, difficulty = BASIS,
            exDe = "Der Digitaldruck auf Polymerfolie wird nach 24 Stunden kalt laminiert.",
            exRu = "Цифровую печать на полимерной плёнке через 24 часа ламинируют холодным способом.",
            workshop = "4C-Druck / LFP-Druck", breakdown = "Digital + der Druck",
            schematic = "plotter_print", nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (8) ====================
        SeedHelpers.verb(
            german = "entgittern", perfekt = "hat entgittert",
            ru = "выбирать плёнку", stage = STAGE_3, difficulty = BASIS,
            exDe = "Ich habe die Buchstaben schon geplottet und entgittert.",
            exRu = "Я уже порезал буквы на плоттере и сделал выборку.",
            workshop = "ausheben / weeden", breakdown = "ent- + das Gitter (снять лишнюю сетку)",
            schematic = "entgitterpinzette", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "plotten", perfekt = "hat geplottet",
            ru = "резать на плоттере (плоттерная резка)", stage = STAGE_3, difficulty = BASIS,
            exDe = "Wir plotten die Öffnungszeiten aus weißer Hochleistungsfolie.",
            exRu = "Мы режем режим работы на плоттере из белой стойкой плёнки.",
            workshop = "folienschneiden", breakdown = "Plotter + -en (проф. глагол)",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "drucken", perfekt = "hat gedruckt",
            ru = "печатать (на широкоформатном/УФ-принтере)", stage = STAGE_3, difficulty = BASIS,
            exDe = "Wir drucken das Banner heute im Großformatdrucker mit 720 dpi.",
            exRu = "Мы печатаем баннер сегодня на широкоформатном принтере в 720 dpi.",
            workshop = "ausdrucken / fahren", breakdown = "der Druck + -en (не путать с drücken!)",
            schematic = "grossformatdrucker", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "laminieren", perfekt = "hat laminiert",
            ru = "ламинировать (покрывать защитной плёнкой)", stage = STAGE_3, difficulty = BASIS,
            exDe = "Nach dem Ausgasen laminieren wir den Digitaldruck mit UV-Schutzlaminat.",
            exRu = "После просушки мы ламинируем цифровую печать УФ-ламинатом.",
            workshop = "Schutzlaminat aufziehen", breakdown = "Laminat + -ieren (без ge- в Perfekt)",
            schematic = "laminator", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "einlegen", perfekt = "hat eingelegt",
            ru = "заправлять рулон плёнки (в принтер или плоттер)", stage = STAGE_3, difficulty = BASIS,
            exDe = "Leg bitte eine neue Rolle 137 cm Polymerfolie in den Drucker ein.",
            exRu = "Заправь, пожалуйста, новый рулон полимерной плёнки 137 см в принтер.",
            workshop = "Rolle einspannen", breakdown = "ein- (отделяемая) + legen",
            schematic = "plotter_print", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "aufziehen", perfekt = "hat aufgezogen",
            ru = "накатывать плёнку / переносить на основу или монтажку", stage = STAGE_3, difficulty = WERKSTATT,
            exDe = "Wir ziehen die bedruckte Folie blasenfrei auf die Alu-Verbundplatte auf.",
            exRu = "Мы накатываем напечатанную плёнку без пузырей на композитную панель.",
            workshop = "aufkaschieren", breakdown = "auf- (отделяемая) + ziehen",
            schematic = "uebertragungsfolie", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "zuschneiden", perfekt = "hat zugeschnitten",
            ru = "подрезать в размер / раскраивать", stage = STAGE_3, difficulty = BASIS,
            exDe = "Schneide die Aufkleber am Lineal sauber auf Endformat zu.",
            exRu = "Подрежь наклейки по линейке аккуратно в чистовой формат.",
            workshop = "auf Format schneiden", breakdown = "zu- (отделяемая) + schneiden",
            schematic = "cuttermesser", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "ablüften", perfekt = "hat abgelüftet",
            ru = "проветриваться / просыхать от сольвента", stage = STAGE_3, difficulty = WERKSTATT,
            exDe = "Der Lösemitteldruck muss mindestens 24 Stunden offen ablüften.",
            exRu = "Сольвентная печать должна сохнуть в развёрнутом виде минимум 24 часа.",
            workshop = "ausgasen lassen", breakdown = "ab- (отделяемая) + lüften",
            schematic = "plotter_print", nowMillis = nowMillis
        ),

        // ==================== NEW VERBS (1) ====================
        SeedHelpers.verb(
            german = "kaschieren", perfekt = "hat kaschiert",
            ru = "кашировать / накатывать плёнку на жёсткую панель через ламинатор", stage = STAGE_3, difficulty = WERKSTATT,
            exDe = "Wir kaschieren den laminierten Druck direkt auf eine 3 mm Dibond-Platte.",
            exRu = "Мы накатываем ламинированный принт прямо на панель Dibond 3 мм.",
            workshop = "auf Platte aufziehen", breakdown = "kaschieren (-ieren → без ge- в Perfekt)",
            schematic = "laminator", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (5) ====================
        SeedHelpers.adj(
            german = "matt", ru = "матовый (без бликов)",
            stage = STAGE_3, difficulty = BASIS,
            exDe = "Für Innenräume empfehlen wir mattes Laminat, damit das Licht nicht blendet.",
            exRu = "Для помещений мы рекомендуем матовый ламинат, чтобы свет не бликовал.",
            workshop = "reflexionsfrei", breakdown = "matt (антоним: glänzend)",
            schematic = "adj_surface", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "glänzend", ru = "глянцевый (блестящий)",
            stage = STAGE_3, difficulty = BASIS,
            exDe = "Mit glänzendem Laminat wirken die Farben auf dem Transporter besonders kräftig.",
            exRu = "С глянцевым ламинатом цвета на фургоне выглядят особенно насыщенными.",
            workshop = "hochglänzend / Gloss", breakdown = "glänzen + -d (антоним: matt)",
            schematic = "adj_surface", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "seidenmatt", ru = "полуматовый / шелковисто-матовый (сатин)",
            stage = STAGE_3, difficulty = WERKSTATT,
            exDe = "Die Beschriftung wird in seidenmattem Schwarz geplottet.",
            exRu = "Надпись режется из полуматовой чёрной плёнки.",
            workshop = "Satin-Finish", breakdown = "Seide + -n- + matt",
            schematic = "adj_surface", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "selbstklebend", ru = "самоклеящийся",
            stage = STAGE_3, difficulty = BASIS,
            exDe = "Die selbstklebende Folie haftet optimal auf glattem Glas und Metall.",
            exRu = "Самоклеящаяся плёнка отлично держится на гладком стекле и металле.",
            workshop = "SK-Folie", breakdown = "selbst + kleben + -d",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "rückstandsfrei", ru = "без следов клея (при снятии)",
            stage = STAGE_3, difficulty = WERKSTATT,
            exDe = "Für kurzfristige Aktionen nutzen wir Folie, die rückstandsfrei ablösbar ist.",
            exRu = "Для краткосрочных акций мы используем плёнку, снимаемую без следов клея.",
            workshop = "ablösbar", breakdown = "Rückstand + -s- + frei",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (2) ====================
        SeedHelpers.phrase(
            german = "auf Format schneiden", ru = "подрезать в чистовой формат",
            stage = STAGE_3, difficulty = BASIS,
            exDe = "Nach dem Laminieren schneiden wir alle Plakate sauber auf Format.",
            exRu = "После ламинации мы аккуратно подрезаем все плакаты в чистовой формат.",
            workshop = "auf Endformat trimmen", breakdown = "auf Format + schneiden",
            schematic = "phrase_print", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "ausgasen lassen", ru = "дать отпечаткам просохнуть (дегазироваться)",
            stage = STAGE_3, difficulty = WERKSTATT,
            exDe = "Wir müssen den Lösemitteldruck erst über Nacht offen ausgasen lassen.",
            exRu = "Мы должны сначала оставить сольвентную печать на ночь в развёрнутом виде для просушки.",
            workshop = "24 Std. ablüften lassen", breakdown = "ausgasen + lassen",
            schematic = "phrase_print", nowMillis = nowMillis
        )
    )
}
