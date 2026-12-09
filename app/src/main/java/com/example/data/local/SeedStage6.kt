package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_6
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
 * Stage 6: Монтаж и охрана труда (Montage & Sicherheit).
 */
internal object SeedStage6 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (7) ====================
        SeedHelpers.noun(
            german = "Verbundmörtel", type = DER, plural = "Pl: -",
            ru = "химический анкер (двухкомпонентный состав)", stage = STAGE_6, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Für die schweren Profilbuchstaben an der Ziegelwand nutzen wir Verbundmörtel.",
            exRu = "Для тяжёлых объёмных букв на кирпичной стене мы используем химанкер.",
            workshop = "Injektionsmörtel / Klebedübel", breakdown = "Verbund + der Mörtel",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Hubsteiger", type = DER, plural = "Pl: -",
            ru = "автовышка / подъёмник", stage = STAGE_6, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Für die Montage in acht Metern Höhe haben wir einen Hubsteiger gemietet.",
            exRu = "Для монтажа на высоте 8 метров мы арендовали подъёмник.",
            workshop = "Steiger / Arbeitsbühne", breakdown = "Hub + der Steiger",
            schematic = "mounting_led", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Absturzsicherung", type = DIE, plural = "Pl: -en",
            ru = "страховка от падения (СИЗ для высоты)", stage = STAGE_6, tag = PRODUCT, difficulty = BASIS,
            exDe = "Auf der Arbeitsbühne ist die Absturzsicherung gesetzlich vorgeschrieben.",
            exRu = "На подъёмнике страховочная привязь обязательна по правилам охраны труда.",
            workshop = "PSA gegen Absturz / Auffanggurt", breakdown = "Absturz + die Sicherung (-ung → die)",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Bohrschablone", type = DIE, plural = "Pl: -n",
            ru = "монтажный трафарет для сверления 1:1", stage = STAGE_6, tag = TOOL, difficulty = BASIS,
            exDe = "Wir kleben die 1:1-Bohrschablone mit Kreppband exakt an die Fassade.",
            exRu = "Мы приклеиваем шаблон для сверления 1:1 малярным скотчем точно на фасад.",
            workshop = "Montageschablone / Papierplot 1:1", breakdown = "bohren + die Schablone",
            schematic = "profilbuchstaben_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Abstandshalter", type = DER, plural = "Pl: -",
            ru = "дистанционный держатель (для вывески/букв)", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Das Acrylglasschild montieren wir mit vier Edelstahl-Abstandshaltern.",
            exRu = "Акриловую табличку мы крепим на четыре дистанционных держателя из нержавейки.",
            workshop = "Distanzhalter / Steckhalter", breakdown = "Abstand + -s- + der Halter",
            schematic = "schraube_duebel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Akkuschrauber", type = DER, plural = "Pl: -",
            ru = "аккумуляторный шуруповёрт", stage = STAGE_6, tag = TOOL, difficulty = BASIS,
            exDe = "Reich mir bitte den Akkuschrauber mit dem Torx-25-Bit.",
            exRu = "Подай мне, пожалуйста, шуруповёрт с битой Torx-25.",
            workshop = "Schrauber / Makita", breakdown = "Akku + der Schrauber (-er → der)",
            schematic = "bohrhammer", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Rollgerüst", type = DAS, plural = "Pl: -e",
            ru = "передвижная вышка-тура / леса на колёсах", stage = STAGE_6, tag = EQUIPMENT, difficulty = WERKSTATT,
            exDe = "Für 4 Meter Arbeitshöhe im Einkaufszentrum bauen wir das Rollgerüst auf.",
            exRu = "Для рабочей высоты 4 метра в торговом центре мы собираем вышку-туру.",
            workshop = "Fahrgerüst / Alugerüst", breakdown = "rollen + das Gerüst",
            schematic = "mounting_led", nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (26) ====================
        SeedHelpers.noun(
            german = "Wasserwaage", type = DIE, plural = "Pl: -n",
            ru = "строительный уровень", stage = STAGE_6, tag = TOOL, difficulty = BASIS,
            exDe = "Halt die Wasserwaage an den Rahmen — die rechte Seite muss noch 3 mm hoch.",
            exRu = "Приложи уровень к раме — правую сторону нужно ещё поднять на 3 мм.",
            workshop = "Libelle / Stabila", breakdown = "Wasser + die Waage (в рус. муж., в нем. die!)",
            schematic = "wasserwaage", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Stehleiter", type = DIE, plural = "Pl: -n",
            ru = "стремянка", stage = STAGE_6, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Stell die Stehleiter immer auf ebenem Boden auf und sichere die Spreizsicherung.",
            exRu = "Ставь стремянку всегда на ровном полу и фиксируй страховочную перемычку.",
            workshop = "Bockleiter / Trittleiter", breakdown = "stehen + die Leiter (в нем. die!)",
            schematic = "mounting_led", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Mutter", type = DIE, plural = "Pl: -n",
            ru = "гайка", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Zieh die Edelstahl-Mutter auf der Gewindestange nicht zu fest an.",
            exRu = "Не перетягивай гайку из нержавейки на резьбовой шпильке.",
            workshop = "Sechskantmutter / Stopmutter", breakdown = "die Mutter (Pl: Muttern = гайки!)",
            schematic = "schraube_duebel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Gewindestange", type = DIE, plural = "Pl: -n",
            ru = "резьбовая шпилька", stage = STAGE_6, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Wir schneiden M10-Gewindestangen aus Edelstahl A4 für die Fassadenverankerung zu.",
            exRu = "Мы нарезаем резьбовые шпильки M10 из нержавейки A4 для крепления на фасад.",
            workshop = "Ankerstange / Gewindebolzen", breakdown = "Gewinde + die Stange",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Dübel", type = DER, plural = "Pl: -",
            ru = "дюбель", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Welchen Dübel brauchen wir für die hohle Ziegelwand?",
            exRu = "Какой дюбель нам нужен для пустотелой кирпичной стены?",
            workshop = "Allzweckdübel / Fischer-Dübel", breakdown = "der Dübel",
            schematic = "schraube_duebel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schwerlastdübel", type = DER, plural = "Pl: -",
            ru = "силовой анкер / тяжёлый анкерный болт", stage = STAGE_6, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Den schweren Ausleger an der Betonwand verankern wir mit vier Schwerlastdübeln.",
            exRu = "Тяжёлую консоль на бетонной стене мы крепим четырьмя силовыми анкерами.",
            workshop = "Bolzenanker / Schwerlastanker", breakdown = "schwer + Last + der Dübel",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Siebhülse", type = DIE, plural = "Pl: -n",
            ru = "сетчатая гильза (для химанкера в пустотелый кирпич)", stage = STAGE_6, tag = MATERIAL, difficulty = MEISTER,
            exDe = "In Lochziegeln stecken wir zuerst die Siebhülse ins Bohrloch und spritzen dann Mörtel ein.",
            exRu = "В пустотелом кирпиче мы сначала вставляем сетчатую гильзу, а затем закачиваем химанкер.",
            workshop = "Ankerhülse", breakdown = "Sieb + die Hülse",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Unterlegscheibe", type = DIE, plural = "Pl: -n",
            ru = "шайба", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Leg zwischen Alurahmen und Mutter immer eine große Unterlegscheibe.",
            exRu = "Между алюминиевой рамой и гайкой всегда подкладывай широкую шайбу.",
            workshop = "Karosseriescheibe / Beilagscheibe", breakdown = "unterlegen + die Scheibe",
            schematic = "schraube_duebel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schraube", type = DIE, plural = "Pl: -n",
            ru = "винт / шуруп / саморез", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Hast du noch 6x60 Edelstahl-Schrauben mit Torx-Antrieb im Koffer?",
            exRu = "У тебя есть ещё нержавеющие саморезы 6x60 под Torx в чемодане?",
            workshop = "Spax / Blechschraube", breakdown = "die Schraube (-e → die)",
            schematic = "schraube_duebel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Bohrhammer", type = DER, plural = "Pl: Bohrhämmer",
            ru = "перфоратор (SDS-Plus)", stage = STAGE_6, tag = TOOL, difficulty = BASIS,
            exDe = "Für die Betonfassade reicht kein Akkuschrauber — wir brauchen den SDS-Bohrhammer.",
            exRu = "Для бетонного фасада шуруповёрта мало — нужен перфоратор SDS.",
            workshop = "Hilti / Schlagbohrer", breakdown = "bohren + der Hammer",
            schematic = "bohrhammer", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Steinbohrer", type = DER, plural = "Pl: -",
            ru = "бур по бетону / сверло по камню", stage = STAGE_6, tag = TOOL, difficulty = BASIS,
            exDe = "Spann bitte den langen 12er Steinbohrer ein — wir müssen durch die Dämmung.",
            exRu = "Поставь, пожалуйста, длинный бур на 12 по бетону — нам нужно пройти утеплитель.",
            workshop = "SDS-Bohrer / Betonbohrer", breakdown = "Stein + der Bohrer (-er → der)",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kartuschenpresse", type = DIE, plural = "Pl: -n",
            ru = "пистолет для герметика / химанкера", stage = STAGE_6, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Für den zähen Zweikomponenten-Mörtel brauchen wir eine stabile Kartuschenpresse.",
            exRu = "Для густого двухкомпонентного химанкера нужен усиленный пистолет.",
            workshop = "Auspresspistole / Silikonpistole", breakdown = "Kartusche + -n- + die Presse",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ausbläser", type = DER, plural = "Pl: -",
            ru = "насос-продувка для очистки отверстий от пыли", stage = STAGE_6, tag = TOOL, difficulty = MEISTER,
            exDe = "Vor dem Einspritzen des Verbundmörtels reinigen wir das Bohrloch mit Bürste und Ausbläser.",
            exRu = "Перед закачкой химанкера мы чистим отверстие щёткой и продуваем насосом.",
            workshop = "Ausblaspumpe", breakdown = "ausblasen + -er (→ der)",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Reinigungsbürste", type = DIE, plural = "Pl: -n",
            ru = "ёршик для прочистки отверстий под химанкер", stage = STAGE_6, tag = TOOL, difficulty = MEISTER,
            exDe = "Das Bohrloch zweimal mit der Reinigungsbürste ausbürsten und zweimal ausblasen!",
            exRu = "Дважды прочисти отверстие ёршиком и дважды продуй!",
            workshop = "Bohrlochbürste", breakdown = "Reinigung + -s- + die Bürste",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schutzhelm", type = DER, plural = "Pl: -e",
            ru = "строительная каска", stage = STAGE_6, tag = PRODUCT, difficulty = BASIS,
            exDe = "Auf Großbaustellen besteht absolute Pflicht für Schutzhelm und Warnweste.",
            exRu = "На крупных стройках каска и сигнальный жилет строго обязательны.",
            workshop = "Bauhelm", breakdown = "Schutz + der Helm",
            schematic = "schutzhelm", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Warnweste", type = DIE, plural = "Pl: -n",
            ru = "сигнальный светоотражающий жилет", stage = STAGE_6, tag = PRODUCT, difficulty = BASIS,
            exDe = "Zieh bitte die Warnweste an, bevor wir an der Straße entladen.",
            exRu = "Надень, пожалуйста, сигнальный жилет, прежде чем мы начнём разгрузку у дороги.",
            workshop = "Sicherheitsweste", breakdown = "warnen + die Weste",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Auffanggurt", type = DER, plural = "Pl: -e",
            ru = "страховочная привязь (для работы на высоте)", stage = STAGE_6, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Der Auffanggurt wird immer am offiziellen Anschlagpunkt im Korb eingehängt.",
            exRu = "Страховочная привязь всегда пристёгивается к штатной точке крепления в люльке.",
            workshop = "Sicherheitsgurt / Geschirr", breakdown = "auffangen + der Gurt",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schutzbrille", type = DIE, plural = "Pl: -n",
            ru = "защитные очки", stage = STAGE_6, tag = PRODUCT, difficulty = BASIS,
            exDe = "Beim Überkopfbohren in Beton ist die Schutzbrille gegen Bohrstaub extrem wichtig.",
            exRu = "При сверлении бетона над головой защитные очки от пыли крайне важны.",
            workshop = "Sicherheitsbrille", breakdown = "Schutz + die Brille",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Sicherheitsschuhe", type = DIE, plural = "Pl.",
            ru = "рабочие ботинки с защитным подноском (S3)", stage = STAGE_6, tag = PRODUCT, difficulty = BASIS,
            exDe = "Ohne S3-Sicherheitsschuhe lässt uns der Bauleiter gar nicht auf die Baustelle.",
            exRu = "Без защитных ботинок класса S3 прораб вообще не пустит нас на стройку.",
            workshop = "Arbeitsschuhe S3 (nur Pl.)", breakdown = "Sicherheit + -s- + die Schuhe (только Pl.!)",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Arbeitshandschuhe", type = DIE, plural = "Pl.",
            ru = "рабочие защитные перчатки (от порезов)", stage = STAGE_6, tag = PRODUCT, difficulty = BASIS,
            exDe = "Trag beim Tragen der großen Alu-Verbundplatten immer schnittfeste Arbeitshandschuhe.",
            exRu = "При переноске больших композитных панелей всегда надевай перчатки с защитой от порезов.",
            workshop = "Montagehandschuhe (nur Pl.)", breakdown = "Arbeit + -s- + die Handschuhe (только Pl.!)",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "PSA", type = DIE, plural = "Sg",
            ru = "СИЗ (средства индивидуальной защиты)", stage = STAGE_6, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Jeder Monteur prüft morgens seine komplette PSA, bevor wir losfahren.",
            exRu = "Каждый монтажник утром проверяет свой комплект СИЗ перед выездом.",
            workshop = "Persönliche Schutzausrüstung", breakdown = "die PSA (от die Ausrüstung → die!)",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Absperrband", type = DAS, plural = "Pl: Absperrbänder",
            ru = "оградительная сигнальная лента", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Spann das rot-weiße Absperrband um die Leitkegel unter dem Arbeitsbereich.",
            exRu = "Натяни красно-белую сигнальную ленту вокруг конусов под рабочей зоной.",
            workshop = "Flatterband", breakdown = "absperren + das Band (→ das!)",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Leitkegel", type = DER, plural = "Pl: -",
            ru = "дорожный сигнальный конус", stage = STAGE_6, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Wir stellen vier Leitkegel auf, damit keine Fußgänger unter dem Steiger laufen.",
            exRu = "Мы ставим четыре конуса, чтобы пешеходы не ходили под подъёмником.",
            workshop = "Pylone / Hütchen", breakdown = "leiten + der Kegel",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Silikon", type = DAS, plural = "Pl: -e",
            ru = "силиконовый герметик (нейтральный, фасадный)", stage = STAGE_6, tag = MATERIAL, difficulty = BASIS,
            exDe = "Dichte den oberen Wandanschluss sauber mit UV-beständigem, neutralem Silikon ab.",
            exRu = "Загерметизируй верхний стык со стеной УФ-стойким нейтральным силиконом.",
            workshop = "Neutral-Silikon / Fassadensilikon", breakdown = "das Silikon (материал → das)",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kabeldurchführung", type = DIE, plural = "Pl: -en",
            ru = "кабельный ввод / проходка кабеля через фасад", stage = STAGE_6, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Die Kabeldurchführung muss leicht schräg nach außen gebohrt und abgedichtet werden.",
            exRu = "Ввод кабеля нужно сверлить с лёгким уклоном наружу и герметизировать.",
            workshop = "Wanddurchführung / Kabelverschraubung", breakdown = "Kabel + durch + die Führung (-ung → die)",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Baugerüst", type = DAS, plural = "Pl: -e",
            ru = "строительные леса", stage = STAGE_6, tag = EQUIPMENT, difficulty = BASIS,
            exDe = "Das Baugerüst steht noch bis Freitag — wir können es für die Montage mitnutzen.",
            exRu = "Строительные леса стоят ещё до пятницы — мы можем использовать их для монтажа.",
            workshop = "Fassadengerüst", breakdown = "Bau + das Gerüst",
            schematic = "mounting_led", nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (8) ====================
        SeedHelpers.verb(
            german = "montieren", perfekt = "hat montiert",
            ru = "монтировать / устанавливать на объекте", stage = STAGE_6, difficulty = BASIS,
            exDe = "Am Freitag montieren wir den Pylon und die beleuchteten Buchstaben.",
            exRu = "В пятницу мы монтируем стелу и светящиеся буквы.",
            workshop = "anbringen / aufbauen", breakdown = "Montage + -ieren (без ge- в Perfekt)",
            schematic = "mounting_led", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "befestigen", perfekt = "hat befestigt",
            ru = "крепить / фиксировать конструкцию", stage = STAGE_6, difficulty = BASIS,
            exDe = "Wie befestigen wir das Schild an der gedämmten WDVS-Fassade?",
            exRu = "Как мы крепим вывеску к утеплённому фасаду?",
            workshop = "festmachen / verankern", breakdown = "be- (неотделяемая) + fest",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "ausrichten", perfekt = "hat ausgerichtet",
            ru = "выравнивать по уровню / центрировать", stage = STAGE_6, difficulty = BASIS,
            exDe = "Richte den Leuchtkasten mit der Wasserwaage exakt waagerecht aus.",
            exRu = "Выровняй лайтбокс строго горизонтально по уровню.",
            workshop = "ins Wasser bringen / nivellieren", breakdown = "aus- (отделяемая) + richten",
            schematic = "wasserwaage", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "dübeln", perfekt = "hat gedübelt",
            ru = "крепить на дюбели / дюбелировать", stage = STAGE_6, difficulty = BASIS,
            exDe = "In die Betonwand dübeln wir die Halterung mit 10er Schwerlastdübeln.",
            exRu = "В бетонную стену мы крепим кронштейн на силовые дюбели-десятки.",
            workshop = "andübeln / eindübeln", breakdown = "der Dübel + -n",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "verschrauben", perfekt = "hat verschraubt",
            ru = "свинчивать / прикручивать болтами или саморезами", stage = STAGE_6, difficulty = BASIS,
            exDe = "Wir verschrauben die Rückwand fest mit den Edelstahl-Abstandshaltern.",
            exRu = "Мы надёжно прикручиваем заднюю стенку к дистанционным держателям из нержавейки.",
            workshop = "festschrauben / anschrauben", breakdown = "ver- (неотделяемая) + die Schraube",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "anschließen", perfekt = "hat angeschlossen",
            ru = "подключать к электросети / блоку питания", stage = STAGE_6, difficulty = BASIS,
            exDe = "Der Elektriker schließt das 24V-Netzteil direkt an die Zeitschaltuhr an.",
            exRu = "Электрик подключает блок питания 24V напрямую к таймеру.",
            workshop = "anklemmen / unter Strom setzen", breakdown = "an- (отделяемая) + schließen",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "absperren", perfekt = "hat abgesperrt",
            ru = "огораживать зону монтажа (сигнальной лентой)", stage = STAGE_6, difficulty = BASIS,
            exDe = "Bevor der Hubsteiger hochfährt, müssen wir den Gehweg unten absperren.",
            exRu = "Прежде чем подъёмник поедет вверх, мы должны огородить тротуар внизу.",
            workshop = "Arbeitsbereich sichern", breakdown = "ab- (отделяемая) + sperren",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "abdichten", perfekt = "hat abgedichtet",
            ru = "герметизировать (отверстия, швы, ввод кабеля)", stage = STAGE_6, difficulty = WERKSTATT,
            exDe = "Dichte jede Kabeldurchführung in der Fassade mit neutralem Silikon ab.",
            exRu = "Загерметизируй каждый ввод кабеля в фасаде нейтральным силиконом.",
            workshop = "mit Silikon verfugen", breakdown = "ab- (отделяемая) + dicht",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),

        // ==================== NEW VERBS (7) ====================
        SeedHelpers.verb(
            german = "vorbohren", perfekt = "hat vorgebohrt",
            ru = "предварительно засверливать тонким сверлом", stage = STAGE_6, difficulty = BASIS,
            exDe = "Bohr die Aluleiste zuerst mit einem 4er Bohrer vor, damit nichts verrutscht.",
            exRu = "Сначала засверли алюминиевую рейку сверлом на 4, чтобы ничего не съехало.",
            workshop = "anbohren", breakdown = "vor- (отделяемая) + bohren",
            schematic = "bohrhammer", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "ausblasen", perfekt = "hat ausgeblasen",
            ru = "продувать отверстие от буровой пыли перед химанкером", stage = STAGE_6, difficulty = MEISTER,
            exDe = "Du musst jedes Bohrloch gründlich ausblasen, sonst hält der Verbundmörtel nicht.",
            exRu = "Нужно тщательно продуть каждое отверстие, иначе химанкер не будет держать.",
            workshop = "Bohrloch ausblasen", breakdown = "aus- (отделяемая) + blasen",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "einspritzen", perfekt = "hat eingespritzt",
            ru = "закачивать / впрыскивать химанкер или силикон в отверстие", stage = STAGE_6, difficulty = WERKSTATT,
            exDe = "Spritz den Verbundmörtel langsam von hinten nach vorn in die Siebhülse ein.",
            exRu = "Медленно закачивай химанкер от дна отверстия к краю в сетчатую гильзу.",
            workshop = "Mörtel injizieren", breakdown = "ein- (отделяемая) + spritzen",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "aushärten", perfekt = "ist ausgehärtet",
            ru = "затвердевать / набирать прочность (о химанкере, клее, силиконе)", stage = STAGE_6, difficulty = MEISTER,
            exDe = "Bei 10 Grad Außentemperatur ist der Verbundmörtel erst nach 45 Minuten ausgehärtet.",
            exRu = "При температуре 10°C на улице химанкер полностью затвердевает только через 45 минут.",
            workshop = "abbinden / durchhärten", breakdown = "aus- (отделяемая) + härten (Perfekt с ist!)",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "einhängen", perfekt = "hat eingehängt",
            ru = "пристёгивать карабин / навешивать конструкцию на кронштейны", stage = STAGE_6, difficulty = BASIS,
            exDe = "Häng zuerst deinen Auffanggurt im Steiger ein, bevor wir hochfahren.",
            exRu = "Сначала пристегни свою страховочную привязь в люльке, прежде чем мы поедем вверх.",
            workshop = "einklinken / anhängen", breakdown = "ein- (отделяемая) + hängen",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "verspannen", perfekt = "hat verspannt",
            ru = "натягивать (баннер на раму с помощью эспандеров / стяжек)", stage = STAGE_6, difficulty = WERKSTATT,
            exDe = "Wir verspannen das große Fassadenbanner faltenfrei mit Gummispannern im Rahmen.",
            exRu = "Мы натягиваем большой фасадный баннер без складок на раму с помощью эспандеров.",
            workshop = "einspannen / abspannen", breakdown = "ver- (неотделяемая) + spannen",
            schematic = "banner", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "absichern", perfekt = "hat abgesichert",
            ru = "обеспечивать безопасность / ограждать стройплощадку", stage = STAGE_6, difficulty = BASIS,
            exDe = "Wir müssen die Baustelle an der Fußgängerzone rundum mit Leitkegeln absichern.",
            exRu = "Мы должны полностью обезопасить зону работ в пешеходной зоне сигнальными конусами.",
            workshop = "Baustelle sichern", breakdown = "ab- (отделяемая) + sichern",
            schematic = "safety_psa", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (7) ====================
        SeedHelpers.adj(
            german = "waagerecht", ru = "горизонтальный / строго по уровню",
            stage = STAGE_6, difficulty = BASIS,
            exDe = "Der Leuchtkasten hängt laut Wasserwaage exakt waagerecht.",
            exRu = "Лайтбокс по уровню висит строго горизонтально.",
            workshop = "horizontal / im Wasser", breakdown = "Waage + recht (антоним: senkrecht)",
            schematic = "adj_alignment", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "senkrecht", ru = "вертикальный / строго по отвесу",
            stage = STAGE_6, difficulty = BASIS,
            exDe = "Prüf bitte mit der Wasserwaage, ob der Werbepylon genau senkrecht steht.",
            exRu = "Проверь, пожалуйста, уровнем, стоит ли пилон строго вертикально.",
            workshop = "vertikal / im Lot", breakdown = "senken + recht (антоним: waagerecht)",
            schematic = "adj_alignment", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "schief", ru = "кривой / перекошенный (не по уровню)",
            stage = STAGE_6, difficulty = BASIS,
            exDe = "Stopp! Das Schild hängt links einen Zentimeter zu tief — es ist noch schief.",
            exRu = "Стоп! Вывеска слева висит на сантиметр ниже — она ещё кривая.",
            workshop = "nicht im Wasser / krumm", breakdown = "schief (антоним: gerade / waagerecht)",
            schematic = "adj_alignment", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "bündig", ru = "заподлицо / вровень с краем",
            stage = STAGE_6, difficulty = WERKSTATT,
            exDe = "Die Frontplatte schließt absolut bündig mit dem Aluminiumrahmen ab.",
            exRu = "Лицевая панель стыкуется с алюминиевой рамой строго заподлицо.",
            workshop = "eben / ohne Überstand", breakdown = "Bund + -ig",
            schematic = "adj_alignment", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "dicht", ru = "герметичный / плотный (не пропускает воду)",
            stage = STAGE_6, difficulty = BASIS,
            exDe = "Alle Kabeldurchführungen sind mit Silikon verfugt und absolut dicht.",
            exRu = "Все кабельные вводы промазаны силиконом и абсолютно герметичны.",
            workshop = "abgedichtet (антоним: undicht)", breakdown = "dicht",
            schematic = "adj_weather", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "undicht", ru = "негерметичный / протекающий",
            stage = STAGE_6, difficulty = BASIS,
            exDe = "Die obere Dichtung am Kasten war undicht, deshalb stand Wasser in den Buchstaben.",
            exRu = "Верхний уплотнитель короба протекал, поэтому внутри букв стояла вода.",
            workshop = "leck / wasserdurchlässig", breakdown = "un- + dicht (антоним: dicht)",
            schematic = "adj_defect", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "rutschfest", ru = "противоскользящий (пол, ступени, напольная графика)",
            stage = STAGE_6, difficulty = WERKSTATT,
            exDe = "Für Fußbodenaufkleber im Laden brauchen wir ein rutschfestes R10-Laminat.",
            exRu = "Для напольных наклеек в магазине нужен противоскользящий ламинат R10.",
            workshop = "R9/R10 zertifiziert", breakdown = "rutschen + fest",
            schematic = "adj_weather", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (2) ====================
        SeedHelpers.phrase(
            german = "im Wasser sein", ru = "быть строго по уровню (горизонтально)",
            stage = STAGE_6, difficulty = BASIS,
            exDe = "Zwei Millimeter rechts noch hoch — perfekt, jetzt ist der Kasten genau im Wasser!",
            exRu = "Справа ещё на два миллиметра вверх — отлично, теперь короб ровно по уровню!",
            workshop = "exakt waagerecht hängen", breakdown = "im Wasser sein (цеховой идиом от Wasserwaage)",
            schematic = "phrase_mount", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "auf Kante setzen", ru = "выставлять вровень по краю / ребру",
            stage = STAGE_6, difficulty = WERKSTATT,
            exDe = "Setz die Bohrschablone genau auf Kante mit dem Fensterrahmen an.",
            exRu = "Приложи шаблон для сверления точно по краю оконной рамы.",
            workshop = "bündig anlegen", breakdown = "auf Kante + setzen",
            schematic = "phrase_mount", nowMillis = nowMillis
        )
    )
}
