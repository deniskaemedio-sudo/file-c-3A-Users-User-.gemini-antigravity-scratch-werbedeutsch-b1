package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_2
import com.example.data.model.TermTag.MATERIAL
import com.example.data.model.TermTag.PRACTICE
import com.example.data.model.WordEntity
import com.example.data.model.WordType.DAS
import com.example.data.model.WordType.DER
import com.example.data.model.WordType.DIE

/**
 * Stage 2: Макет и допечатка (Grafik & Druckvorstufe).
 */
internal object SeedStage2 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (5) ====================
        SeedHelpers.noun(
            german = "Korrekturabzug", type = DER, plural = "Pl: Korrekturabzüge",
            ru = "макет на согласование / цветопроба", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Bitte prüfen Sie den Korrekturabzug auf Tippfehler vor dem Druck.",
            exRu = "Пожалуйста, проверьте макет на опечатки перед печатью.",
            workshop = "Proof / Layout-PDF", breakdown = "Korrektur + der Abzug",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Vektorgrafik", type = DIE, plural = "Pl: -en",
            ru = "векторная графика (кривые)", stage = STAGE_2, tag = MATERIAL, difficulty = BASIS,
            exDe = "Für den Schneideplotter brauchen wir das Logo unbedingt als Vektorgrafik.",
            exRu = "Для режущего плоттера нам обязательно нужен логотип в векторе.",
            workshop = "Vektordatei / Pfade (EPS/PDF)", breakdown = "Vektor + die Grafik",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Beschnitt", type = DER, plural = "Pl: -e",
            ru = "вылеты под обрез", stage = STAGE_2, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Leg bitte 3 mm Beschnitt an, damit beim Schneiden keine weißen Blitzer entstehen.",
            exRu = "Добавь 3 мм вылетов, чтобы при резке не было белых полос по краю.",
            workshop = "Beschnittzugabe / Bleed", breakdown = "be- + der Schnitt",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Fotomontage", type = DIE, plural = "Pl: -n",
            ru = "фотопривязка вывески к фасаду", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Wir schicken dem Kunden eine Fotomontage, damit er die Größe sieht.",
            exRu = "Мы отправляем клиенту фотопривязку, чтобы он увидел размер на фасаде.",
            workshop = "Visualisierung / Mockup", breakdown = "Foto + die Montage (-age → die)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Druckfreigabe", type = DIE, plural = "Pl: -n",
            ru = "подтверждение макета в печать", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Ohne schriftliche Druckfreigabe per E-Mail starten wir keinen Auftrag.",
            exRu = "Без письменного подтверждения макета по почте мы заказ не запускаем.",
            workshop = "Freigabe / OK zum Druck", breakdown = "Druck + frei + die Gabe",
            schematic = "dokument", nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (16) ====================
        SeedHelpers.noun(
            german = "Druckdaten", type = DIE, plural = "Pl.",
            ru = "файлы для печати (макеты в печать)", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Bitte schicken Sie uns die Druckdaten als PDF im Maßstab 1:10.",
            exRu = "Пожалуйста, пришлите нам файлы для печати в PDF в масштабе 1:10.",
            workshop = "Druckdateien (nur Pl.)", breakdown = "Druck + die Daten (только Pl.!)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schnittpfad", type = DER, plural = "Pl: -e",
            ru = "контур реза (для плоттера / ЧПУ)", stage = STAGE_2, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Der Schnittpfad muss als geschlossene Linie und Volltonfarbe angelegt sein.",
            exRu = "Контур реза должен быть задан замкнутой линией и спотовым цветом.",
            workshop = "CutContour / Konturpfad", breakdown = "Schnitt + der Pfad",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Konturlinie", type = DIE, plural = "Pl: -n",
            ru = "контурная линия (вырезка по контуру)", stage = STAGE_2, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Das RIP erkennt die Konturlinie nur, wenn sie exakt CutContour heißt.",
            exRu = "RIP распознаёт контурную линию только если она называется ровно CutContour.",
            workshop = "CutContour", breakdown = "Kontur + die Linie",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Passermarke", type = DIE, plural = "Pl: -n",
            ru = "оптическая метка резки (для плоттера)", stage = STAGE_2, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Der Plotter liest zuerst alle vier Passermarken, bevor er die Aufkleber schneidet.",
            exRu = "Плоттер сначала считывает все четыре оптические метки, прежде чем резать наклейки.",
            workshop = "OPOS-Marke / Schnittmarke", breakdown = "Passer + die Marke",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Auflösung", type = DIE, plural = "Pl: -en",
            ru = "разрешение изображения (DPI)", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Für ein Großformat-Banner reicht eine Auflösung von 100 dpi im Endformat.",
            exRu = "Для широкоформатного баннера достаточно разрешения 100 dpi в итоговом размере.",
            workshop = "DPI / Bildauflösung", breakdown = "auflösen + -ung (→ всегда die)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Farbmodus", type = DER, plural = "Pl: Farbmodi",
            ru = "цветовой режим (CMYK / RGB)", stage = STAGE_2, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Vor dem Export müssen wir den Farbmodus von RGB auf CMYK umstellen.",
            exRu = "Перед экспортом нам нужно перевести цветовой режим из RGB в CMYK.",
            workshop = "CMYK vs. RGB", breakdown = "Farbe + der Modus",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Volltonfarbe", type = DIE, plural = "Pl: -n",
            ru = "плашечный / спотовый цвет", stage = STAGE_2, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Der Schnittpfad und Weißdruck werden immer als eigene Volltonfarbe angelegt.",
            exRu = "Контур реза и печать белым всегда задаются отдельным спотовым цветом.",
            workshop = "Schmuckfarbe / Spotfarbe", breakdown = "voll + Ton + die Farbe",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "RAL-Ton", type = DER, plural = "Pl: RAL-Töne",
            ru = "оттенок по каталогу RAL", stage = STAGE_2, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Die Hausfarbe des Kunden ist exakt der RAL-Ton 5002 Ultramarinblau.",
            exRu = "Фирменный цвет клиента — точно оттенок RAL 5002 ультрамарин.",
            workshop = "RAL-Farbfächer", breakdown = "RAL + der Ton",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Pantone-Ton", type = DER, plural = "Pl: Pantone-Töne",
            ru = "оттенок по вееру Pantone", stage = STAGE_2, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Wir drucken ein Testmuster, um den Pantone-Ton im CMYK möglichst genau zu treffen.",
            exRu = "Мы печатаем цветопробу, чтобы максимально точно попасть в оттенок Pantone в CMYK.",
            workshop = "HKS / Pantone-Farbe", breakdown = "Pantone + der Ton",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schriftart", type = DIE, plural = "Pl: -en",
            ru = "шрифт (гарнитура)", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Wandle bitte jede Schriftart vor dem Speichern in Pfade um.",
            exRu = "Переведи, пожалуйста, каждый шрифт в кривые перед сохранением.",
            workshop = "Font / Typo", breakdown = "Schrift + die Art",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Maßstab", type = DER, plural = "Pl: Maßstäbe",
            ru = "масштаб (например, 1:10 или 1:1)", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Große Fassadenlayouts legen wir meistens im Maßstab 1:10 an.",
            exRu = "Крупные макеты фасадов мы обычно верстаем в масштабе 1:10.",
            workshop = "1:1 / 1:10 Skalierung", breakdown = "Maß + der Stab",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Datei", type = DIE, plural = "Pl: -en",
            ru = "файл", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Die Datei ist leider beschädigt — können Sie sie noch einmal schicken?",
            exRu = "Файл, к сожалению, повреждён — можете отправить его ещё раз?",
            workshop = "Druckdatei / Plotdatei", breakdown = "die Datei (-ei → всегда die)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ebene", type = DIE, plural = "Pl: -n",
            ru = "слой (в графическом редакторе)", stage = STAGE_2, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Leg den Schnittpfad bitte auf eine separate Ebene ganz oben.",
            exRu = "Положи контур реза, пожалуйста, на отдельный слой самым верхним.",
            workshop = "Layer", breakdown = "die Ebene (-e → die)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Rand", type = DER, plural = "Pl: Ränder",
            ru = "край / поле (отступ от края)", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Lass mindestens 5 cm Sicherheitsabstand zum Rand wegen der Ösen.",
            exRu = "Оставь минимум 5 см безопасного отступа до края из-за люверсов.",
            workshop = "Sicherheitsrand", breakdown = "der Rand (Pl: Ränder)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ansicht", type = DIE, plural = "Pl: -en",
            ru = "вид / проекция (спереди, сбоку)", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Im Korrekturabzug zeigen wir eine Frontansicht und eine Seitenansicht.",
            exRu = "В макете на согласование мы показываем вид спереди и вид сбоку.",
            workshop = "Front- / Seitenansicht", breakdown = "an + die Sicht",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Entwurf", type = DER, plural = "Pl: Entwürfe",
            ru = "дизайн-проект / черновой макет", stage = STAGE_2, tag = PRACTICE, difficulty = BASIS,
            exDe = "Der zweite Entwurf mit größerer Schrift gefällt dem Kunden am besten.",
            exRu = "Второй вариант макета с более крупным шрифтом нравится клиенту больше всего.",
            workshop = "Designentwurf / Layout", breakdown = "entwerfen → der Entwurf",
            schematic = "docs_design", nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (6) ====================
        SeedHelpers.verb(
            german = "entwerfen", perfekt = "hat entworfen",
            ru = "разрабатывать макет / проектировать дизайн", stage = STAGE_2, difficulty = BASIS,
            exDe = "Die Grafikerin entwirft zwei Varianten für die Fahrzeugbeschriftung.",
            exRu = "Дизайнер разрабатывает два варианта оклейки автомобиля.",
            workshop = "Layout machen / gestalten", breakdown = "ent- (неотделяемая) + werfen",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "skalieren", perfekt = "hat skaliert",
            ru = "масштабировать (увеличивать/уменьшать макет)", stage = STAGE_2, difficulty = WERKSTATT,
            exDe = "Eine Vektorgrafik kann man ohne Qualitätsverlust auf 10 Meter skalieren.",
            exRu = "Векторную графику можно масштабировать до 10 метров без потери качества.",
            workshop = "auf Maßstab 1:1 ziehen", breakdown = "Skala + -ieren (без ge- в Perfekt)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "vektorisieren", perfekt = "hat vektorisiert",
            ru = "векторизовать / переводить логотип в кривые", stage = STAGE_2, difficulty = WERKSTATT,
            exDe = "Das Kundenlogo ist nur ein JPG, wir müssen es zuerst vektorisieren.",
            exRu = "Логотип клиента только в JPG, нам нужно сначала перевести его в вектор.",
            workshop = "in Pfade umwandeln", breakdown = "Vektor + -isieren (без ge- в Perfekt)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "anlegen", perfekt = "hat angelegt",
            ru = "задавать параметры в макете (вылеты, контур реза)", stage = STAGE_2, difficulty = WERKSTATT,
            exDe = "Bitte leg die CutContour als Volltonfarbe und 3 mm Beschnitt an.",
            exRu = "Пожалуйста, задай контур реза спотовым цветом и 3 мм вылетов.",
            workshop = "Druckdatei anlegen", breakdown = "an- (отделяемая) + legen",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "spiegeln", perfekt = "hat gespiegelt",
            ru = "зеркально отражать (для оклейки стекла изнутри)", stage = STAGE_2, difficulty = BASIS,
            exDe = "Die Schrift kommt von innen an das Schaufenster — bitte vor dem Plotten spiegeln!",
            exRu = "Надпись клеится на витрину изнутри — пожалуйста, отзеркаль перед резкой!",
            workshop = "spiegelverkehrt plotten", breakdown = "der Spiegel + -n",
            schematic = "schneideplotter", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "freigeben", perfekt = "hat freigegeben",
            ru = "утверждать макет в печать / давать допуск", stage = STAGE_2, difficulty = BASIS,
            exDe = "Erst wenn der Kunde den Korrekturabzug freigibt, starten wir den Druck.",
            exRu = "Только когда клиент утвердит макет, мы запускаем печать.",
            workshop = "Druckfreigabe erteilen", breakdown = "frei- (отделяемая) + geben",
            schematic = "dokument", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (5) ====================
        SeedHelpers.adj(
            german = "spiegelverkehrt", ru = "зеркально отражённый (для оклейки изнутри)",
            stage = STAGE_2, difficulty = WERKSTATT,
            exDe = "Wenn die Folie von innen ans Glas kommt, müssen wir spiegelverkehrt plotten.",
            exRu = "Если плёнка клеится изнутри на стекло, нам нужно резать её в зеркальном виде.",
            workshop = "gespiegelt", breakdown = "Spiegel + verkehrt",
            schematic = "adj_layout", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "verpixelt", ru = "пиксельный / размытый (низкое разрешение)",
            stage = STAGE_2, difficulty = BASIS,
            exDe = "Das Foto aus dem Internet ist viel zu klein und wird im Druck verpixelt.",
            exRu = "Фото из интернета слишком маленькое и при печати пойдёт пикселями.",
            workshop = "unscharf / zu wenig DPI", breakdown = "ver- + Pixel + -t",
            schematic = "adj_layout", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "deckend", ru = "укрывистый / непрозрачный (о цвете или плёнке)",
            stage = STAGE_2, difficulty = WERKSTATT,
            exDe = "Auf dunklen Flächen brauchen wir eine stark deckende Folie mit grauer Rückseite.",
            exRu = "На тёмных поверхностях нужна плотная укрывистая плёнка с серой подложкой.",
            workshop = "blickdicht / Blockout", breakdown = "decken + -d",
            schematic = "adj_surface", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "transparent", ru = "прозрачный (пропускающий свет и изображение)",
            stage = STAGE_2, difficulty = BASIS,
            exDe = "Für die Glastür drucken wir das Logo mit Weißunterdruck auf transparente Folie.",
            exRu = "Для стеклянной двери мы печатаем логотип с белой подложкой на прозрачной плёнке.",
            workshop = "klarsichtig / glasklar", breakdown = "transparent (лат.)",
            schematic = "adj_surface", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "opak", ru = "непрозрачный / светонепроницаемый",
            stage = STAGE_2, difficulty = MEISTER,
            exDe = "Die Rückseite des Leuchtkastens ist opak, damit kein Streulicht nach hinten austritt.",
            exRu = "Задняя стенка лайтбокса светонепроницаемая, чтобы свет не уходил назад.",
            workshop = "lichtundurchlässig", breakdown = "opak (антоним: transparent / transluzent)",
            schematic = "adj_surface", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (2) ====================
        SeedHelpers.phrase(
            german = "auf 1:1 anlegen", ru = "верстать макет в натуральную величину 1:1",
            stage = STAGE_2, difficulty = WERKSTATT,
            exDe = "Kleinere Schilder und Aufkleber legen wir immer direkt auf 1:1 an.",
            exRu = "Небольшие таблички и наклейки мы всегда верстаем сразу в масштабе 1:1.",
            workshop = "in Originalgröße anlegen", breakdown = "auf 1:1 + anlegen",
            schematic = "phrase_layout", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "zur Druckfreigabe schicken", ru = "отправить макет клиенту на утверждение",
            stage = STAGE_2, difficulty = BASIS,
            exDe = "Ich schicke die fertige Fotomontage heute Nachmittag zur Druckfreigabe.",
            exRu = "Я отправлю готовую фотопривязку сегодня после обеда на утверждение в печать.",
            workshop = "Freigabe einholen", breakdown = "zur + Druckfreigabe + schicken",
            schematic = "phrase_layout", nowMillis = nowMillis
        )
    )
}
