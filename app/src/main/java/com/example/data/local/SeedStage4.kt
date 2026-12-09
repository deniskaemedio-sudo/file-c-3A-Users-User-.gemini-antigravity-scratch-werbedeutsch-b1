package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_4
import com.example.data.model.TermTag.EQUIPMENT
import com.example.data.model.TermTag.MATERIAL
import com.example.data.model.TermTag.PRACTICE
import com.example.data.model.TermTag.PRODUCT
import com.example.data.model.TermTag.TOOL
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType.DAS
import com.example.data.model.WordType.DER
import com.example.data.model.WordType.DIE

/**
 * Stage 4: Цех и светотехника (Werkstatt & Lichtbau).
 */
internal object SeedStage4 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (8) ====================
        SeedHelpers.noun(
            german = "Cuttermesser", type = DAS, plural = "Pl: -",
            ru = "макетный нож", stage = STAGE_4, tag = TOOL, difficulty = BASIS,
            exDe = "Wechsel bitte die Klinge am Cuttermesser.",
            exRu = "Поменяй, пожалуйста, лезвие в ноже.",
            workshop = "Cutter / Olfa", breakdown = "Cutter + das Messer",
            schematic = "cuttermesser", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Acrylglas", type = DAS, plural = "Sg",
            ru = "акрил / оргстекло", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Die Front des Leuchtkastens besteht aus weißem Acrylglas.",
            exRu = "Лицевая часть лайтбокса сделана из белого акрила.",
            workshop = "Plexiglas / PMMA", breakdown = "Acryl + das Glas",
            schematic = "acrylglas", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Alu-Verbundplatte", type = DIE, plural = "Pl: -n",
            ru = "композитная панель (Dibond)", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Wir fräsen das Firmenschild aus einer 3 mm Alu-Verbundplatte.",
            exRu = "Мы фрезеруем вывеску из композитной панели 3 мм.",
            workshop = "Dibond", breakdown = "Alu + Verbund + die Platte",
            schematic = "alu_verbundplatte", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Leuchtkasten", type = DER, plural = "Pl: Leuchtkästen",
            ru = "лайтбокс / световой короб", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Der neue Leuchtkasten hängt schon über dem Eingang.",
            exRu = "Новый лайтбокс уже висит над входом.",
            workshop = "Lightbox / Leuchttransparent", breakdown = "leuchten + der Kasten",
            schematic = "leuchtkasten", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Profilbuchstaben", type = DIE, plural = "Pl.",
            ru = "объёмные буквы", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Der Kunde möchte beleuchtete Profilbuchstaben an der Fassade.",
            exRu = "Клиент хочет светящиеся объёмные буквы на фасаде.",
            workshop = "3D-Buchstaben / Profil 5", breakdown = "Profil + die Buchstaben (только Pl.!)",
            schematic = "profilbuchstaben", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Banner", type = DAS, plural = "Pl: -",
            ru = "баннер", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Das Banner muss rundum geöst werden.",
            exRu = "На баннер нужно поставить люверсы по периметру.",
            workshop = "Frontlit / Mesh-Plane", breakdown = "das Banner (заимств. ср. род)",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "LED-Modul", type = DAS, plural = "Pl: -e",
            ru = "светодиодный модуль", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Zwei LED-Module im Kasten leuchten nicht mehr.",
            exRu = "Два светодиодных модуля в коробе больше не горят.",
            workshop = "LED-Kette / 12V-Modul", breakdown = "LED + das Modul",
            schematic = "led_modul", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Netzteil", type = DAS, plural = "Pl: -e",
            ru = "блок питания", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Das Netzteil muss wasserdicht sein (IP67).",
            exRu = "Блок питания должен быть влагозащищённым, IP67.",
            workshop = "Trafo / MeanWell", breakdown = "Netz + das Teil",
            schematic = "netzteil", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (32) ====================
        SeedHelpers.noun(
            german = "Zarge", type = DIE, plural = "Pl: -n",
            ru = "борт / боковая стенка объёмной буквы или короба", stage = STAGE_4, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Die Zarge der Profilbuchstaben wird aus 1 mm Aluminium gebogen.",
            exRu = "Борт объёмных букв гнётся из алюминия толщиной 1 мм.",
            workshop = "Buchstabenzarge / Seitenwand", breakdown = "die Zarge (-e → die)",
            schematic = "profilbuchstaben_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Spanntuch", type = DAS, plural = "Pl: Spanntücher",
            ru = "транслюцентное натяжное полотно (для больших коробов)", stage = STAGE_4, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Ab vier Metern Länge bauen wir den Leuchtkasten lieber mit Spanntuch statt Acryl.",
            exRu = "При длине более четырёх метров мы делаем короб с натяжным полотном вместо акрила.",
            workshop = "Backlit-Spanntuch", breakdown = "spannen + das Tuch (→ das!)",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Keder", type = DER, plural = "Pl: -",
            ru = "кедер (силиконовый или ПВХ-кант по краю полотна)", stage = STAGE_4, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Der angenähte Silikon-Keder wird rundum in die Nut des Alurahmens gedrückt.",
            exRu = "Пришитый силиконовый кедер вдавливается по периметру в паз алюминиевой рамы.",
            workshop = "Flachkeder / Gummikeder", breakdown = "der Keder (-er → der)",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Multimeter", type = DAS, plural = "Pl: -",
            ru = "мультиметр", stage = STAGE_4, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Mit dem Multimeter prüfen wir Durchgang und Ausgangsspannung am LED-Trafo.",
            exRu = "Мультиметром мы проверяем прозвонку и выходное напряжение на LED-блоке.",
            workshop = "Messgerät / Voltmeter", breakdown = "Multi + das Meter (прибор → das!)",
            schematic = "multimeter", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Trafo", type = DER, plural = "Pl: -s",
            ru = "трансформатор / блок питания (разг. в цеху)", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Für die zwölf Buchstaben planen wir einen 150-Watt-Trafo mit Reserve ein.",
            exRu = "Для двенадцати букв мы закладываем трансформатор на 150 Вт с запасом.",
            workshop = "LED-Trafo / Konverter", breakdown = "der Trafo (сокр. от der Transformator)",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Senker", type = DER, plural = "Pl: -",
            ru = "зенкер / зенковка (для потайных винтов)", stage = STAGE_4, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Nimm den 90-Grad-Senker, damit die Schraubenköpfe bündig im Profil sitzen.",
            exRu = "Возьми зенкер на 90 градусов, чтобы шляпки винтов сели заподлицо в профиль.",
            workshop = "Kegelsenker", breakdown = "senken + -er (инструмент → der)",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "CNC-Fräse", type = DIE, plural = "Pl: -n",
            ru = "фрезерный станок с ЧПУ", stage = STAGE_4, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Die CNC-Fräse schneidet die 10 mm Acrylglas-Buchstaben auf den Zehntelmillimeter genau.",
            exRu = "ЧПУ-фрезер вырезает буквы из акрила 10 мм с точностью до десятой миллиметра.",
            workshop = "Portalfräse / Zünd", breakdown = "CNC + die Fräse",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Plattensäge", type = DIE, plural = "Pl: -n",
            ru = "вертикальная форматно-раскроечная пила", stage = STAGE_4, tag = EQUIPMENT, difficulty = WERKSTATT,
            exDe = "Auf der vertikalen Plattensäge schneiden wir ganze 3x1,5 m Dibond-Tafeln zu.",
            exRu = "На вертикальной пиле мы раскраиваем целые листы Dibond 3x1,5 метра.",
            workshop = "Striebig / Tafelsäge", breakdown = "Platte + -n- + die Säge",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kantbank", type = DIE, plural = "Pl: Kantbänke",
            ru = "листогибочный станок (листогиб)", stage = STAGE_4, tag = EQUIPMENT, difficulty = MEISTER,
            exDe = "Die Aluminium-Kassette kanten wir sauber auf der Kantbank um 90 Grad ab.",
            exRu = "Алюминиевую кассету мы аккуратно загибаем на листогибе под 90 градусов.",
            workshop = "Abkantbank / Schwenkbiegemaschine", breakdown = "kanten + die Bank",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Winkelschleifer", type = DER, plural = "Pl: -",
            ru = "болгарка / угловая шлифмашина", stage = STAGE_4, tag = TOOL, difficulty = BASIS,
            exDe = "Vergiss beim Schneiden mit dem Winkelschleifer niemals die Schutzbrille!",
            exRu = "При резке болгаркой никогда не забывай защитные очки!",
            workshop = "Flex", breakdown = "Winkel + der Schleifer (-er → der)",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Nietzange", type = DIE, plural = "Pl: -n",
            ru = "заклёпочник", stage = STAGE_4, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Mit der Nietzange befestigen wir die Rückwand schnell am Aluminiumrahmen.",
            exRu = "Заклёпочником мы быстро крепим заднюю стенку к алюминиевой раме.",
            workshop = "Popnietzange", breakdown = "Niet + die Zange",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Blindniete", type = DIE, plural = "Pl: -n",
            ru = "вытяжная заклёпка", stage = STAGE_4, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Für den Außenbereich nehmen wir korrosionsfreie Edelstahl-Blindnieten.",
            exRu = "Для улицы мы берём коррозионностойкие вытяжные заклёпки из нержавейки.",
            workshop = "Popniete", breakdown = "blind + die Niete",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Aluprofil", type = DAS, plural = "Pl: -e",
            ru = "алюминиевый профиль", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Wir sägen das 100 mm Hohlkammer-Aluprofil für das Leuchtkastengehäuse zu.",
            exRu = "Мы распиливаем алюминиевый профиль 100 мм для корпуса лайтбокса.",
            workshop = "Zargenprofil / Spannrahmenprofil", breakdown = "Alu + das Profil",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Rückwand", type = DIE, plural = "Pl: Rückwände",
            ru = "задняя стенка (короба / буквы)", stage = STAGE_4, tag = PRODUCT, difficulty = BASIS,
            exDe = "Die LED-Module werden gleichmäßig auf der weißen Rückwand verteilt.",
            exRu = "LED-модули равномерно распределяются по белой задней стенке.",
            workshop = "Bodenplatte", breakdown = "rück + die Wand",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Haube", type = DIE, plural = "Pl: -n",
            ru = "лицевая крышка / колпак короба или буквы", stage = STAGE_4, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Nach dem Verdrahten setzen wir die Acrylglas-Haube auf und verschrauben sie seitlich.",
            exRu = "После разводки проводов мы надеваем акриловую крышку и прикручиваем её сбоку.",
            workshop = "Acrylhaube / Spiegel", breakdown = "die Haube (-e → die)",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Hartschaumplatte", type = DIE, plural = "Pl: -n",
            ru = "плита вспененного ПВХ (Forex)", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Für leichte Innenschilder und Messestände nehmen wir 5 mm Hartschaumplatten.",
            exRu = "Для лёгких интерьерных табличек и выставок мы берём ПВХ-плиты 5 мм.",
            workshop = "Forex / PVC-Hartschaum", breakdown = "hart + Schaum + die Platte",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Hohlkammerplatte", type = DIE, plural = "Pl: -n",
            ru = "сотовый полипропилен / поликарбонат", stage = STAGE_4, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Wahlplakate und günstige Maklerschilder drucken wir direkt auf Hohlkammerplatten.",
            exRu = "Предвыборные плакаты и недорогие таблички мы печатаем прямо на сотовых панелях.",
            workshop = "Stegplatte / Maklerplatte", breakdown = "hohl + Kammer + die Platte",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lichtkanal", type = DER, plural = "Pl: Lichtkanäle",
            ru = "световой короб-канал / линейный световой модуль", stage = STAGE_4, tag = PRODUCT, difficulty = MEISTER,
            exDe = "Der Lichtkanal läuft über die gesamte Breite des Supermarktes.",
            exRu = "Световой канал тянется по всей ширине супермаркета.",
            workshop = "Leuchtband / Lichtleiste", breakdown = "Licht + der Kanal",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Zeitschaltuhr", type = DIE, plural = "Pl: -en",
            ru = "таймер включения подсветки", stage = STAGE_4, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Die Zeitschaltuhr schaltet die Werbeanlage um 22 Uhr automatisch ab.",
            exRu = "Таймер автоматически отключает световую рекламу в 22 часа.",
            workshop = "Astro-Uhr / Schaltuhr", breakdown = "Zeit + schalten + die Uhr",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Dämmerungsschalter", type = DER, plural = "Pl: -",
            ru = "сумеречное реле (датчик освещённости)", stage = STAGE_4, tag = PRODUCT, difficulty = MEISTER,
            exDe = "Sobald es dunkel wird, schaltet der Dämmerungsschalter den Pylon ein.",
            exRu = "Как только темнеет, сумеречное реле включает подсветку пилона.",
            workshop = "Lichtsensor / Fotosensor", breakdown = "Dämmerung + -s- + der Schalter",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Wago-Klemme", type = DIE, plural = "Pl: -n",
            ru = "клемма Wago (быстрозажимная)", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Verbinde die 24-Volt-Zuleitungen sicher in der Abzweigdose mit Wago-Klemmen.",
            exRu = "Соедини питающие провода 24 В надёжно в распредкоробке с помощью клемм Wago.",
            workshop = "Hebelklemme / Verbindungsklemme", breakdown = "Wago + die Klemme",
            schematic = "wago_klemme", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schrumpfschlauch", type = DER, plural = "Pl: Schrumpfschläuche",
            ru = "термоусадочная трубка (термоусадка)", stage = STAGE_4, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Über jede Lötstelle ziehen wir wasserdichten Schrumpfschlauch mit Innenkleber.",
            exRu = "На каждое место пайки мы надеваем влагозащитную термоусадку с клеевым слоем.",
            workshop = "Klebeschrumpfschlauch", breakdown = "schrumpfen + der Schlauch",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Aderendhülse", type = DIE, plural = "Pl: -n",
            ru = "наконечник НШВИ (гильза для многожильного провода)", stage = STAGE_4, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Bei Schraubklemmen müssen wir auf flexible Litzen immer Aderendhülsen crimpen.",
            exRu = "Для винтовых клемм на гибкие жилы нужно обязательно обжимать наконечники НШВИ.",
            workshop = "Endhülse", breakdown = "Ader + Ende + die Hülse",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Crimpzange", type = DIE, plural = "Pl: -n",
            ru = "обжимные клещи (кримпер)", stage = STAGE_4, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Mit der Crimpzange pressen wir die Stoßverbinder fest auf das LED-Kabel.",
            exRu = "Кримпером мы плотно обжимаем соединительные гильзы на проводе LED.",
            workshop = "Presszange", breakdown = "crimpen + die Zange",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Abisolierzange", type = DIE, plural = "Pl: -n",
            ru = "стриппер / клещи для снятия изоляции", stage = STAGE_4, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Mit der Abisolierzange entfernst du den Mantel, ohne die Kupferlitze zu beschädigen.",
            exRu = "Стриппером ты снимаешь изоляцию, не повреждая медные жилы.",
            workshop = "Jokari / Stripper", breakdown = "abisolieren + die Zange",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Zuleitung", type = DIE, plural = "Pl: -en",
            ru = "питающий кабель / ввод электропитания", stage = STAGE_4, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Die bauseitige 230-Volt-Zuleitung liegt schon hinter dem mittleren Buchstaben.",
            exRu = "Выведенный заказчиком кабель 230 В уже находится за средней буквой.",
            workshop = "Stromzuleitung / Einspeisung", breakdown = "zu- + die Leitung (-ung → die)",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schutzart", type = DIE, plural = "Pl: -en",
            ru = "степень влагозащиты (IP65 / IP67)", stage = STAGE_4, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Für Außenanlagen schreiben wir mindestens Schutzart IP67 bei Netzteilen vor.",
            exRu = "Для наружных вывесок мы требуем минимум степень защиты IP67 для блоков питания.",
            workshop = "IP-Schutzklasse", breakdown = "Schutz + die Art",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lichtfarbe", type = DIE, plural = "Pl: -n",
            ru = "цветовая температура света (Кельвин)", stage = STAGE_4, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Der Kunde wünscht eine warmweiße Lichtfarbe mit 3000 Kelvin statt Kaltweiß.",
            exRu = "Клиент хочет тёплый белый оттенок света 3000 Кельвин вместо холодного белого.",
            workshop = "Kelvin (3000K / 6500K)", breakdown = "Licht + die Farbe",
            schematic = "led_modul", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Öse", type = DIE, plural = "Pl: -n",
            ru = "люверс (металлическое кольцо в баннере)", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Die Ösen sitzen alle 50 Zentimeter verstärkt im geschweißten Saum.",
            exRu = "Люверсы установлены каждые 50 сантиметров в проваренном усиленном крае.",
            workshop = "Banneröse", breakdown = "die Öse (-e → die)",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Saum", type = DER, plural = "Pl: Säume",
            ru = "подгиб / проварка края баннера", stage = STAGE_4, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Ein umlaufend verschweißter Saum verhindert, dass das Banner im Wind ausreißt.",
            exRu = "Проваренный по периметру подгиб не даёт баннеру порваться на ветру.",
            workshop = "Randverstärkung / Hohlsaum", breakdown = "der Saum (Pl: Säume)",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Klebstoff", type = DER, plural = "Pl: -e",
            ru = "клей (акриловый / конструкционный)", stage = STAGE_4, tag = MATERIAL, difficulty = BASIS,
            exDe = "Zum Verkleben von Acrylglas nutzen wir glasklaren Zweikomponenten-Klebstoff.",
            exRu = "Для склейки акрила мы используем прозрачный двухкомпонентный клей.",
            workshop = "Acrifix / Montagekleber", breakdown = "kleben + der Stoff",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lüsterklemme", type = DIE, plural = "Pl: -n",
            ru = "винтовая клеммная колодка", stage = STAGE_4, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "In alten Leuchtkästen tauschen wir brüchige Lüsterklemmen gegen Wago-Klemmen aus.",
            exRu = "В старых лайтбоксах мы меняем хрупкие винтовые колодки на клеммы Wago.",
            workshop = "Schraubklemme", breakdown = "Lüster + die Klemme",
            schematic = "wago_klemme", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (12) ====================
        SeedHelpers.verb(
            german = "fräsen", perfekt = "hat gefräst",
            ru = "фрезеровать (на ЧПУ / CNC)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Wir fräsen die Buchstaben aus 10 mm Acrylglas auf der CNC-Fräse.",
            exRu = "Мы фрезеруем буквы из 10-мм акрила на ЧПУ-фрезере.",
            workshop = "ausfräsen / CNC-Fräsen", breakdown = "die Fräse + -en",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "sägen", perfekt = "hat gesägt",
            ru = "пилить (профиль, панель, пластик)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Wir sägen die Aluminiumprofile für den Leuchtkasten auf 45 Grad Gehrung.",
            exRu = "Мы пилим алюминиевые профили для лайтбокса под углом 45 градусов.",
            workshop = "auf Gehrung sägen", breakdown = "die Säge + -en",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "bohren", perfekt = "hat gebohrt",
            ru = "сверлить (отверстия под крепёж и кабель)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Bohr bitte die Befestigungslöcher genau nach der Bohrschablone.",
            exRu = "Просверли, пожалуйста, крепёжные отверстия точно по шаблону.",
            workshop = "durchbohren", breakdown = "der Bohrer + -en",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "biegen", perfekt = "hat gebogen",
            ru = "гнуть (борт объёмной буквы, алюминий, акрил)", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Für die Profilbuchstaben biegen wir die Aluzarge an der Biegemaschine.",
            exRu = "Для объёмных букв мы гнём алюминиевый борт на гибочном станке.",
            workshop = "Zarge biegen", breakdown = "biegen (сильный глагол: bog – gebogen)",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "entgraten", perfekt = "hat entgratet",
            ru = "снимать заусенцы / обрабатывать кромку", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Nach dem Fräsen musst du jede Alukante sauber entgraten.",
            exRu = "После фрезеровки нужно аккуратно снять заусенцы с каждого края алюминия.",
            workshop = "Kanten brechen", breakdown = "ent- (неотделяемая) + der Grat",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "schleifen", perfekt = "hat geschliffen",
            ru = "шлифовать / зачищать поверхность", stage = STAGE_4, difficulty = BASIS,
            exDe = "Vor dem Lackieren schleifen wir die Schweißnähte am Rahmen glatt.",
            exRu = "Перед покраской мы гладко шлифуем сварные швы на раме.",
            workshop = "anschleifen / planschleifen", breakdown = "schleifen (сильный: schliff – geschliffen)",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "kleben", perfekt = "hat geklebt",
            ru = "клеить (акрил, модули, ленту)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Wir kleben die LED-Module mit doppeltem Klebeband und Silikon fest.",
            exRu = "Мы приклеиваем LED-модули на двусторонний скотч и силикон.",
            workshop = "einkleben / festkleben", breakdown = "kleben (базовый глагол)",
            schematic = "led_modul", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "löten", perfekt = "hat gelötet",
            ru = "паять (провода, LED-ленты)", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Ich löte die Zuleitung an die LED-Kette und isoliere sie mit Schrumpfschlauch.",
            exRu = "Я припаиваю питающий кабель к LED-цепочке и изолирую термоусадкой.",
            workshop = "anlöten / verlöten", breakdown = "das Lot + -en",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "verkabeln", perfekt = "hat verkabelt",
            ru = "разводить провода / выполнять электромонтаж", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Alle sieben Buchstaben sind schon parallel verkabelt und getestet.",
            exRu = "Все семь букв уже параллельно расключены и проверены.",
            workshop = "verdrahten", breakdown = "ver- (неотделяемая) + das Kabel",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "ösen", perfekt = "hat geöst",
            ru = "устанавливать люверсы (на баннер)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Das Mesh-Banner muss alle 50 cm rundum geöst werden.",
            exRu = "Баннерную сетку нужно пролюверсовать по периметру каждые 50 см.",
            workshop = "Ösen einschlagen", breakdown = "die Öse + -n",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "schweißen", perfekt = "hat geschweißt",
            ru = "сваривать (алюминиевую раму или край баннера)", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Die Unterkonstruktion aus Aluminium wird in der Schlosserei geschweißt.",
            exRu = "Несущая рама из алюминия сваривается в слесарном цеху.",
            workshop = "zusammenschweißen", breakdown = "schweißen (слабый глагол)",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "lackieren", perfekt = "hat lackiert",
            ru = "красить / покрывать эмалью по RAL", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Das Gehäuse wird in Anthrazitgrau RAL 7016 seidenmatt lackiert.",
            exRu = "Корпус красится в антрацитово-серый RAL 7016 полуматовый.",
            workshop = "nachlackieren", breakdown = "der Lack + -ieren (без ge- в Perfekt)",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),

        // ==================== NEW VERBS (15) ====================
        SeedHelpers.verb(
            german = "säumen", perfekt = "hat gesäumt",
            ru = "подгибать и усиливать край баннера", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Vor dem Ösen säumen wir das PVC-Banner rundum vier Zentimeter breit.",
            exRu = "Перед установкой люверсов мы подгибаем край ПВХ-баннера на 4 см по периметру.",
            workshop = "umsäumen / Saum machen", breakdown = "der Saum + -en",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "verschweißen", perfekt = "hat verschweißt",
            ru = "сваривать наглухо (горячим воздухом край баннера / металл)", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Wir verschweißen den Hohlsaum am Banner mit dem Heißluftschweißgerät.",
            exRu = "Мы свариваем карман на баннере аппаратом горячего воздуха.",
            workshop = "heiß verschweißen", breakdown = "ver- (неотделяемая) + schweißen",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "abkanten", perfekt = "hat abgekantet",
            ru = "гнуть лист на листогибе (делать отбортовку)", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Wir kanten die 2 mm Aluminiumplatte zu einer stabilen Werbekassette ab.",
            exRu = "Мы сгибаем алюминиевый лист 2 мм в жёсткую рекламную кассету.",
            workshop = "umkanten", breakdown = "ab- (отделяемая) + die Kante",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "nieten", perfekt = "hat genietet",
            ru = "клепать / соединять заклёпками", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Die Winkel für die Wandmontage nieten wir fest an das Zargenprofil.",
            exRu = "Уголки для настенного монтажа мы приклёпываем к бортовому профилю.",
            workshop = "annieten / vernieten", breakdown = "die Niete + -n",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "senken", perfekt = "hat gesenkt",
            ru = "зенковать (делать фаску под потайную шляпку винта)", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Senk alle Bohrlöcher leicht an, damit die Senkkopfschrauben nicht überstehen.",
            exRu = "Слегка раззенкуй все отверстия, чтобы потайные винты не выступали.",
            workshop = "ansenken", breakdown = "senken (слабый глагол)",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "anzeichnen", perfekt = "hat angezeichnet",
            ru = "размечать (отмечать линии реза или сверления)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Zeichne zuerst alle Bohrpunkte mit Bleistift und Winkel genau an.",
            exRu = "Сначала точно разметь все точки сверления карандашом и угольником.",
            workshop = "anreißen / markieren", breakdown = "an- (отделяемая) + zeichnen",
            schematic = "zollstock", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "körnen", perfekt = "hat gekörnt",
            ru = "кернить / накернивать точку перед сверлением металла", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Vor dem Bohren in Edelstahl musst du jeden Punkt sauber körnen, sonst verläuft der Bohrer.",
            exRu = "Перед сверлением нержавейки нужно чётко накернить каждую точку, иначе сверло уйдёт.",
            workshop = "ankörnen", breakdown = "der Körner + -n",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "grundieren", perfekt = "hat grundiert",
            ru = "грунтовать (металл, фасад, край перед покраской/оклейкой)", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Die blanken Aluminiumprofile müssen wir vor dem Lackieren sauber grundieren.",
            exRu = "Чистые алюминиевые профили перед покраской нужно хорошо загрунтовать.",
            workshop = "vorstreichen / primern", breakdown = "Grund + -ieren (без ge- в Perfekt)",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "pulverbeschichten", perfekt = "hat pulverbeschichtet",
            ru = "покрывать порошковой краской (в печи)", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Alle Aluminiumrahmen lassen wir wetterfest in RAL 9005 pulverbeschichten.",
            exRu = "Все алюминиевые рамы мы отдаём на порошковую покраску в цвет RAL 9005.",
            workshop = "pulvern", breakdown = "Pulver + be- (неотделяемая) + schichten",
            schematic = "workshop_cnc", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "abkleben", perfekt = "hat abgeklebt",
            ru = "обклеивать малярным скотчем (защищать от краски/силикона)", stage = STAGE_4, difficulty = BASIS,
            exDe = "Klebe die Acrylfront mit Kreppband sauber ab, bevor wir den Rahmen spritzen.",
            exRu = "Аккуратно заклей акриловую лицевую часть малярным скотчем перед покраской рамы.",
            workshop = "mit Krepp abdecken", breakdown = "ab- (отделяемая) + kleben",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "versiegeln", perfekt = "hat versiegelt",
            ru = "герметизировать / запечатывать стык или кромку", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Wir versiegeln die LED-Kontakte mit transparentem Silikon gegen Feuchtigkeit.",
            exRu = "Мы запечатываем контакты светодиодов прозрачным силиконом от влаги.",
            workshop = "abdichten / Kanten versiegeln", breakdown = "ver- (неотделяемая) + das Siegel",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "abisolieren", perfekt = "hat abisoliert",
            ru = "зачищать провод (снимать изоляцию)", stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Isoliere das Kabel etwa 10 mm ab, bevor du es in die Wago-Klemme steckst.",
            exRu = "Зачисти провод примерно на 10 мм, прежде чем вставить его в клемму Wago.",
            workshop = "Mantel abziehen", breakdown = "ab- (отделяемая) + isolieren (без ge-!)",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "crimpen", perfekt = "hat gecrimpt",
            ru = "обжимать наконечники / клеммы кримпером", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Wir crimpen die wasserdichten Stoßverbinder sauber auf alle Zuleitungen.",
            exRu = "Мы аккуратно обжимаем влагозащитные гильзы на всех питающих проводах.",
            workshop = "verpressen", breakdown = "crimpen (англ. заимств.)",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "erden", perfekt = "hat geerdet",
            ru = "заземлять металлический корпус вывески", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Jedes metallische Leuchtkastengehäuse muss vorschriftsmäßig geerdet werden.",
            exRu = "Каждый металлический корпус светового короба должен быть заземлён по нормам.",
            workshop = "Schutzleiter (PE) anschließen", breakdown = "die Erde + -n",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "durchmessen", perfekt = "hat durchgemessen",
            ru = "прозванивать / измерять цепь мультиметром", stage = STAGE_4, difficulty = MEISTER,
            exDe = "Bevor der Kasten an die Fassade kommt, messen wir jede Leitung einmal durch.",
            exRu = "Перед монтажом короба на фасад мы один раз прозваниваем каждую линию.",
            workshop = "Durchgang prüfen", breakdown = "durch- (отделяемая) + messen",
            schematic = "multimeter", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (5) ====================
        SeedHelpers.adj(
            german = "wasserdicht", ru = "водонепроницаемый / влагозащищённый",
            stage = STAGE_4, difficulty = BASIS,
            exDe = "Im Außenbereich verbauen wir ausschließlich wasserdichte IP67-LED-Module.",
            exRu = "На улице мы устанавливаем исключительно водонепроницаемые LED-модули IP67.",
            workshop = "IP67 / wettergeschützt", breakdown = "Wasser + dicht",
            schematic = "adj_electric", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "lichtdurchlässig", ru = "светопропускающий / транслюцентный",
            stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Für die Front des Leuchtkastens nehmen wir 3 mm lichtdurchlässiges Opal-Acryl.",
            exRu = "Для лицевой панели лайтбокса мы берём 3-мм светопропускающий молочный акрил.",
            workshop = "transluzent / Opal", breakdown = "Licht + durch + lässig",
            schematic = "adj_surface", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "rostfrei", ru = "нержавеющий (сталь A2 / A4)",
            stage = STAGE_4, difficulty = BASIS,
            exDe = "Für die Fassadenmontage sind rostfreie Schrauben aus Edelstahl A4 Pflicht.",
            exRu = "Для фасадного монтажа обязательны нержавеющие винты из стали A4.",
            workshop = "Edelstahl / V2A / V4A", breakdown = "Rost + frei",
            schematic = "adj_weather", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "scharfkantig", ru = "с острыми кромками (нужно снять фаску)",
            stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Vorsicht, die frisch geschnittene Alu-Platte ist noch sehr scharfkantig!",
            exRu = "Осторожно, свежеотрезанная алюминиевая пластина ещё очень острая по краям!",
            workshop = "nicht entgratet", breakdown = "scharf + Kante + -ig",
            schematic = "adj_defect", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "spannungslos", ru = "обесточенный / без напряжения",
            stage = STAGE_4, difficulty = MEISTER,
            exDe = "Arbeite am Netzteil erst, wenn du geprüft hast, dass die Leitung spannungslos ist.",
            exRu = "Работай с блоком питания только убедившись, что линия обесточена.",
            workshop = "stromlos / freigeschaltet", breakdown = "Spannung + -s- + los",
            schematic = "adj_electric", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (2) ====================
        SeedHelpers.phrase(
            german = "auf Gehrung sägen", ru = "пилить под ус (под углом 45° для стыковки рамы)",
            stage = STAGE_4, difficulty = WERKSTATT,
            exDe = "Die vier Rahmenteile des Leuchtkastens sägen wir exakt auf Gehrung.",
            exRu = "Четыре элемента рамы лайтбокса мы пилим точно под ус (45 градусов).",
            workshop = "45-Grad-Gehrungsschnitt", breakdown = "auf Gehrung + sägen",
            schematic = "phrase_workshop", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "die Anlage steht unter Spannung", ru = "конструкция находится под напряжением",
            stage = STAGE_4, difficulty = MEISTER,
            exDe = "Achtung, fass das Kabel nicht an — die Anlage steht noch unter Spannung!",
            exRu = "Осторожно, не трогай кабель — конструкция всё ещё под напряжением!",
            workshop = "unter Strom stehen", breakdown = "unter Spannung stehen",
            schematic = "phrase_workshop", nowMillis = nowMillis
        )
    )
}
