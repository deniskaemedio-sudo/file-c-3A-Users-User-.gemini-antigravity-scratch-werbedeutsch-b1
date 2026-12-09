package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_1
import com.example.data.model.TermTag.EQUIPMENT
import com.example.data.model.TermTag.MATERIAL
import com.example.data.model.TermTag.PRACTICE
import com.example.data.model.TermTag.PRODUCT
import com.example.data.model.TermTag.TOOL
import com.example.data.model.WordEntity
import com.example.data.model.WordType.DAS
import com.example.data.model.WordType.DER
import com.example.data.model.WordType.DIE

/**
 * Stage 1: Замер и расчёт (Aufmaß & Planung).
 * Contains all original Stage 1 terms (with difficulty tags) plus expanded Werbetechnik lexicon.
 */
internal object SeedStage1 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (4) ====================
        SeedHelpers.noun(
            german = "Aufmaß", type = DAS, plural = "Pl: Aufmaße",
            ru = "замер объекта / чертёж замера", stage = STAGE_1, tag = PRACTICE, difficulty = BASIS,
            exDe = "Ohne genaues Aufmaß können wir den Leuchtkasten nicht bestellen.",
            exRu = "Без точного замера мы не сможем заказать лайтбокс.",
            workshop = "Vor-Ort-Aufmaß", breakdown = "auf + das Maß",
            schematic = "docs_design", query = "Laserentfernungsmesser", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lasermessgerät", type = DAS, plural = "Pl: -e",
            ru = "лазерный дальномер", stage = STAGE_1, tag = TOOL, difficulty = BASIS,
            exDe = "Mit dem Lasermessgerät messen wir die Fassadenbreite in Sekunden.",
            exRu = "Лазерным дальномером мы замеряем ширину фасада за секунды.",
            workshop = "Disto / Laser", breakdown = "Laser + messen + das Gerät",
            schematic = "ausmessen", query = "Bosch laser distance meter", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kostenvoranschlag", type = DER, plural = "Pl: Kostenvoranschläge",
            ru = "смета / предварительный расчёт", stage = STAGE_1, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Der Kunde hat den Kostenvoranschlag für die Schaufensterbeschriftung genehmigt.",
            exRu = "Клиент утвердил смету на оклейку витрины.",
            workshop = "KVA / Angebot", breakdown = "Kosten + vor + der Anschlag",
            schematic = "dokument", query = "Kostenvoranschlag", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Fassade", type = DIE, plural = "Pl: -n",
            ru = "фасад здания", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Die Fassade hat eine 16 cm dicke Wärmedämmung — wir brauchen Thermax-Dübel.",
            exRu = "На фасаде утеплитель 16 см — нам нужны специальные дюбели Thermax.",
            workshop = "Außenwand / Gebäudefront", breakdown = "die Fassade (заимств. -e → die)",
            schematic = "leuchtkasten_3d", query = "building facade storefront", nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (25) ====================
        SeedHelpers.noun(
            german = "Werbeanlage", type = DIE, plural = "Pl: -n",
            ru = "рекламная конструкция", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Die neue Werbeanlage über dem Eingang muss beim Bauamt angemeldet werden.",
            exRu = "Новую рекламную конструкцию над входом нужно согласовать в стройнадзоре.",
            workshop = "Lichtwerbeanlage / Anlage", breakdown = "werben + die Anlage",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Werbepylon", type = DER, plural = "Pl: -e",
            ru = "рекламный пилон", stage = STAGE_1, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "An der Zufahrt zum Gewerbepark planen wir einen vier Meter hohen Werbepylon.",
            exRu = "На въезде в промзону мы планируем четырёхметровый рекламный пилон.",
            workshop = "Pylon / Leuchtpylon", breakdown = "werben + der Pylon",
            schematic = "pylon", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Stele", type = DIE, plural = "Pl: -n",
            ru = "рекламная стела", stage = STAGE_1, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Die beleuchtete Stele zeigt den Besuchern alle Firmen im Gebäude.",
            exRu = "Световая стела показывает посетителям все компании в здании.",
            workshop = "Werbestele / Infostele", breakdown = "die Stele (-e → die)",
            schematic = "pylon", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ausleger", type = DER, plural = "Pl: -",
            ru = "панель-кронштейн (консоль)", stage = STAGE_1, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Der doppelseitige Ausleger hängt rechtwinklig zur Fassade über dem Gehweg.",
            exRu = "Двусторонняя консоль висит перпендикулярно фасаду над тротуаром.",
            workshop = "Ausstecker / Wandausleger", breakdown = "auslegen + -er (→ der)",
            schematic = "ausleger", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Nasenschild", type = DAS, plural = "Pl: -er",
            ru = "двусторонняя консоль на фасад", stage = STAGE_1, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Das Nasenschild darf erst ab 2,50 Meter Höhe über dem Gehweg montiert werden.",
            exRu = "Фасадную консоль разрешено монтировать только на высоте от 2,50 метра над тротуаром.",
            workshop = "Aussteckschild", breakdown = "Nase + das Schild (вывеска → das!)",
            schematic = "ausleger", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Bauschild", type = DAS, plural = "Pl: -er",
            ru = "строительный щит", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Für das neue Wohnprojekt drucken und montieren wir ein 3x2 Meter großes Bauschild.",
            exRu = "Для нового жилого проекта мы печатаем и монтируем строительный щит 3x2 метра.",
            workshop = "Bautafel", breakdown = "Bau + das Schild (щит-вывеска → das!)",
            schematic = "ausleger", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Firmenschild", type = DAS, plural = "Pl: -er",
            ru = "вывеска фирмы / табличка компании", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Neben der Klingel befestigen wir ein elegantes Firmenschild aus Acrylglas.",
            exRu = "Рядом со звонком мы крепим элегантную табличку фирмы из акрила.",
            workshop = "Kanzleischild / Praxisschild", breakdown = "Firma + -n- + das Schild",
            schematic = "acrylglas", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Leitsystem", type = DAS, plural = "Pl: -e",
            ru = "система навигации (указатели)", stage = STAGE_1, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Für das Krankenhaus entwickeln wir ein klares Leitsystem mit Piktogrammen.",
            exRu = "Для больницы мы разрабатываем понятную систему навигации с пиктограммами.",
            workshop = "Orientierungssystem / Wegweiser", breakdown = "leiten + das System",
            schematic = "pylon", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schaufensterbeschriftung", type = DIE, plural = "Pl: -en",
            ru = "оклейка / оформление витрины", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Die Schaufensterbeschriftung besteht aus weißer Plotterfolie und Milchglasfolie.",
            exRu = "Оформление витрины состоит из белой плоттерной плёнки и матовой плёнки.",
            workshop = "Glasbeklebung", breakdown = "Schaufenster + die Beschriftung (-ung → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Fahrzeugbeschriftung", type = DIE, plural = "Pl: -en",
            ru = "оклейка коммерческого транспорта", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Bei der Fahrzeugbeschriftung messen wir alle Sicken und Griffmulden genau aus.",
            exRu = "При оклейке авто мы точно замеряем все выштамповки и ниши ручек.",
            workshop = "Autobeschriftung / Flottenbeschriftung", breakdown = "Fahrzeug + die Beschriftung (-ung → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kundenstopper", type = DER, plural = "Pl: -",
            ru = "штендер (уличная раскладушка)", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Der Kunde bestellt zwei wetterfeste Kundenstopper für den Eingangsbereich.",
            exRu = "Клиент заказывает два всепогодных штендера для входной зоны.",
            workshop = "Gehwegaufsteller / A-Ständer", breakdown = "Kunde + -n- + der Stopper (-er → der)",
            schematic = "ausleger", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Beachflag", type = DIE, plural = "Pl: -s",
            ru = "виндер / рекламный флаг-парус", stage = STAGE_1, tag = PRODUCT, difficulty = BASIS,
            exDe = "Für die Messe liefern wir vier Beachflags mit Wassertank als Standfuß.",
            exRu = "Для выставки мы поставляем четыре виндера с водоналивной подставкой.",
            workshop = "Werbefahne / Dropflag", breakdown = "die Beachflag (от die Flagge)",
            schematic = "beachflag", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Fahnenmast", type = DER, plural = "Pl: -en",
            ru = "флагшток", stage = STAGE_1, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Für den acht Meter hohen Fahnenmast muss erst ein Betonfundament gegossen werden.",
            exRu = "Для восьмиметрового флагштока нужно сначала залить бетонный фундамент.",
            workshop = "Alu-Mast mit Ausleger", breakdown = "Fahne + -n- + der Mast",
            schematic = "beachflag", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Bauantrag", type = DER, plural = "Pl: Bauanträge",
            ru = "заявка на согласование вывески в Bauamt", stage = STAGE_1, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Für große beleuchtete Werbeanlagen stellen wir zuerst einen Bauantrag.",
            exRu = "Для крупных световых вывесок мы сначала подаём заявку на разрешение.",
            workshop = "Werbeanlagenantrag", breakdown = "Bau + der Antrag",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Baugenehmigung", type = DIE, plural = "Pl: -en",
            ru = "разрешение на установку рекламы", stage = STAGE_1, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Ohne gültige Baugenehmigung dürfen wir den Pylon nicht aufstellen.",
            exRu = "Без действующего разрешения мы не имеем права устанавливать пилон.",
            workshop = "Genehmigung vom Bauamt", breakdown = "Bau + die Genehmigung (-ung → die)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Statik", type = DIE, plural = "Sg",
            ru = "расчёт статики / несущей прочности", stage = STAGE_1, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Der Prüfingenieur braucht die Statik für die Stahlkonstruktion auf dem Dach.",
            exRu = "Проверяющему инженеру нужен расчёт статики для стальной рамы на крыше.",
            workshop = "Standsicherheitsnachweis", breakdown = "die Statik (-ik → всегда die)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Windlast", type = DIE, plural = "Pl: -en",
            ru = "ветровая нагрузка", stage = STAGE_1, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Bei hoher Windlast empfehlen wir ein luftdurchlässiges Mesh-Banner.",
            exRu = "При высокой ветровой нагрузке мы рекомендуем продуваемую баннерную сетку.",
            workshop = "Windlastzone", breakdown = "Wind + die Last",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Wärmedämmverbundsystem", type = DAS, plural = "Pl: -e",
            ru = "фасадная система утепления (WDVS)", stage = STAGE_1, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Bei einem Wärmedämmverbundsystem brauchen wir thermisch getrennte Abstandsmontage.",
            exRu = "На утеплённом фасаде WDVS нам нужен дистанционный крепёж с терморазрывом.",
            workshop = "WDVS / Vollwärmeschutz", breakdown = "Wärme + Dämm + Verbund + das System",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Zollstock", type = DER, plural = "Pl: Zollstöcke",
            ru = "складной метр", stage = STAGE_1, tag = TOOL, difficulty = BASIS,
            exDe = "Hast du den Zollstock dabei? Wir müssen kurz die Türbreite nachmessen.",
            exRu = "У тебя есть складной метр с собой? Нам нужно быстро перемерить ширину двери.",
            workshop = "Gliedermaßstab / Meterstab", breakdown = "Zoll + der Stock",
            schematic = "zollstock", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Maßband", type = DAS, plural = "Pl: Maßbänder",
            ru = "рулетка", stage = STAGE_1, tag = TOOL, difficulty = BASIS,
            exDe = "Mit dem Maßband prüfen wir die genaue Länge der Fahrzeugseite.",
            exRu = "Рулеткой мы проверяем точную длину борта автомобиля.",
            workshop = "Bandmaß", breakdown = "Maß + das Band",
            schematic = "zollstock", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Skizze", type = DIE, plural = "Pl: -n",
            ru = "эскиз / чертёж от руки на замере", stage = STAGE_1, tag = PRACTICE, difficulty = BASIS,
            exDe = "Ich zeichne eine schnelle Skizze mit allen Maßen und Stromanschlüssen.",
            exRu = "Я рисую быстрый эскиз со всеми размерами и точками вывода электричества.",
            workshop = "Aufmaßskizze", breakdown = "die Skizze (-e → die)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Angebot", type = DAS, plural = "Pl: -e",
            ru = "коммерческое предложение", stage = STAGE_1, tag = PRACTICE, difficulty = BASIS,
            exDe = "Wir schicken Ihnen das schriftliche Angebot noch heute per E-Mail.",
            exRu = "Мы отправим вам письменное коммерческое предложение уже сегодня по почте.",
            workshop = "Offert / Preisangebot", breakdown = "an- + das Gebot (→ das)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Auftrag", type = DER, plural = "Pl: Aufträge",
            ru = "заказ / наряд на работу", stage = STAGE_1, tag = PRACTICE, difficulty = BASIS,
            exDe = "Sobald der Auftrag unterschrieben ist, bestellen wir das Acrylglas.",
            exRu = "Как только заказ подписан, мы заказываем акрил.",
            workshop = "Auftragsbestätigung (AB)", breakdown = "auf + tragen (от глагола auftragen)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Liefertermin", type = DER, plural = "Pl: -e",
            ru = "срок поставки / дата готовности", stage = STAGE_1, tag = PRACTICE, difficulty = BASIS,
            exDe = "Der Liefertermin für den Leuchtkasten ist nächste Woche Donnerstag.",
            exRu = "Срок готовности лайтбокса — в следующий четверг.",
            workshop = "Fertigstellungstermin", breakdown = "liefern + der Termin",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Quadratmeter", type = DER, plural = "Pl: -",
            ru = "квадратный метр", stage = STAGE_1, tag = PRACTICE, difficulty = BASIS,
            exDe = "Für die Schaufenster brauchen wir insgesamt zwölf Quadratmeter Folie.",
            exRu = "Для витрин нам нужно в сумме двенадцать квадратных метров плёнки.",
            workshop = "m² / qm", breakdown = "Quadrat + der Meter",
            schematic = "zollstock", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Laufmeter", type = DER, plural = "Pl: -",
            ru = "погонный метр (рулона / профиля)", stage = STAGE_1, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Die Folie auf der 152er Rolle berechnen wir nach Laufmetern.",
            exRu = "Плёнку из рулона шириной 152 см мы считаем погонными метрами.",
            workshop = "lfm (laufender Meter)", breakdown = "laufen + der Meter",
            schematic = "zollstock", nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (6) ====================
        SeedHelpers.verb(
            german = "ausmessen", perfekt = "hat ausgemessen",
            ru = "замерять", stage = STAGE_1, difficulty = BASIS,
            exDe = "Morgen fahren wir zum Kunden, um das Schaufenster auszumessen.",
            exRu = "Завтра мы едем к клиенту, чтобы замерить витрину.",
            workshop = "Aufmaß nehmen", breakdown = "aus- (отделяемая) + messen",
            schematic = "ausmessen", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "aufnehmen", perfekt = "hat aufgenommen",
            ru = "снимать замер / фиксировать данные объекта", stage = STAGE_1, difficulty = BASIS,
            exDe = "Wir nehmen heute alle Maße und Fotos direkt an der Fassade auf.",
            exRu = "Сегодня мы снимаем все размеры и делаем фото прямо на фасаде.",
            workshop = "Maße aufnehmen / Aufmaß machen", breakdown = "auf- (отделяемая) + nehmen",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "berechnen", perfekt = "hat berechnet",
            ru = "рассчитывать (площадь, стоимость, нагрузку)", stage = STAGE_1, difficulty = BASIS,
            exDe = "Ich berechne jetzt die genaue Quadratmeterzahl für die Folie.",
            exRu = "Я сейчас рассчитаю точную площадь в квадратных метрах для плёнки.",
            workshop = "durchrechnen", breakdown = "be- (неотделяемая) + rechnen",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "planen", perfekt = "hat geplant",
            ru = "планировать (монтаж, раскрой, сроки)", stage = STAGE_1, difficulty = BASIS,
            exDe = "Für die Montage in der Innenstadt müssen wir den Hubsteiger früh planen.",
            exRu = "Для монтажа в центре города нам нужно заранее запланировать автовышку.",
            workshop = "Montage einplanen", breakdown = "der Plan + -en (базовый глагол)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "beraten", perfekt = "hat beraten",
            ru = "консультировать клиента (по материалам и свету)", stage = STAGE_1, difficulty = WERKSTATT,
            exDe = "Wir beraten den Kunden, ob Acrylglas oder Alu-Verbund besser passt.",
            exRu = "Мы консультируем клиента, что лучше подойдёт: акрил или композит.",
            workshop = "Kundenberatung", breakdown = "be- (неотделяемая) + raten",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "anbieten", perfekt = "hat angeboten",
            ru = "предлагать (вариант вывески, цену в смете)", stage = STAGE_1, difficulty = BASIS,
            exDe = "Wir können Ihnen das Firmenschild auch mit LED-Beleuchtung anbieten.",
            exRu = "Мы можем предложить вам вывеску также со светодиодной подсветкой.",
            workshop = "Angebot erstellen", breakdown = "an- (отделяемая) + bieten",
            schematic = "dokument", nowMillis = nowMillis
        ),

        // ==================== NEW VERBS (2) ====================
        SeedHelpers.verb(
            german = "kalkulieren", perfekt = "hat kalkuliert",
            ru = "калькулировать / обсчитывать заказ (материалы + часы)", stage = STAGE_1, difficulty = MEISTER,
            exDe = "Wir müssen Material, Hubsteiger und zwei Monteure sauber kalkulieren.",
            exRu = "Мы должны точно обсчитать материалы, автовышку и работу двух монтажников.",
            workshop = "Preis kalkulieren", breakdown = "Kalkulation + -ieren (без ge- в Perfekt)",
            schematic = "docs_design", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "beschriften", perfekt = "hat beschriftet",
            ru = "наносить надписи / брендировать (витрину, авто, щит)", stage = STAGE_1, difficulty = BASIS,
            exDe = "Diese Woche beschriften wir drei Lieferwagen und eine Glasfassade.",
            exRu = "На этой неделе мы брендируем три фургона и стеклянный фасад.",
            workshop = "bekleben / betexten", breakdown = "be- (неотделяемая) + die Schrift",
            schematic = "car_wrap", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (4) ====================
        SeedHelpers.adj(
            german = "wetterfest", ru = "атмосферостойкий / всепогодный",
            stage = STAGE_1, difficulty = BASIS,
            exDe = "Für den Außenbereich verwenden wir nur wetterfeste Materialien.",
            exRu = "Для улицы мы используем только атмосферостойкие материалы.",
            workshop = "witterungsbeständig", breakdown = "Wetter + fest",
            schematic = "adj_weather", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "windfest", ru = "ветроустойчивый",
            stage = STAGE_1, difficulty = WERKSTATT,
            exDe = "Das Bauschild steht auf freiem Feld und muss absolut windfest verankert sein.",
            exRu = "Строительный щит стоит на открытом участке и должен быть ветроустойчиво закреплён.",
            workshop = "sturmsicher", breakdown = "Wind + fest",
            schematic = "adj_weather", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "lichtecht", ru = "светостойкий (не выгорает на солнце)",
            stage = STAGE_1, difficulty = WERKSTATT,
            exDe = "Durch das UV-Laminat bleibt der Druck mehrere Jahre lichtecht.",
            exRu = "Благодаря УФ-ламинату печать остаётся светостойкой несколько лет.",
            workshop = "UV-beständig", breakdown = "Licht + echt",
            schematic = "adj_weather", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "tragfähig", ru = "способный нести нагрузку (о стене / грунте)",
            stage = STAGE_1, difficulty = MEISTER,
            exDe = "Zuerst prüfen wir, ob das Mauerwerk unter dem Putz tragfähig genug ist.",
            exRu = "Сначала мы проверяем, достаточно ли прочная кладка под штукатуркой.",
            workshop = "belastbar", breakdown = "tragen + fähig",
            schematic = "adj_alignment", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (2) ====================
        SeedHelpers.phrase(
            german = "auf Maß zuschneiden", ru = "резать точно в размер",
            stage = STAGE_1, difficulty = BASIS,
            exDe = "Wir schneiden die Alu-Verbundplatten direkt nach dem Aufmaß auf Maß zu.",
            exRu = "Мы раскраиваем композитные панели точно в размер сразу после замера.",
            workshop = "exakt auf Endmaß schneiden", breakdown = "auf Maß + zuschneiden",
            schematic = "phrase_measure", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "vor Ort ausmessen", ru = "замерять на месте (на объекте)",
            stage = STAGE_1, difficulty = BASIS,
            exDe = "Bevor wir produzieren, müssen wir die Fassade immer selbst vor Ort ausmessen.",
            exRu = "Перед запуском в производство мы всегда должны сами замерить фасад на объекте.",
            workshop = "Vor-Ort-Termin", breakdown = "vor Ort (на месте) + ausmessen",
            schematic = "phrase_measure", nowMillis = nowMillis
        )
    )
}
