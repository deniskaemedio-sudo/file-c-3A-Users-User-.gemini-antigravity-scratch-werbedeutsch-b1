package com.example.data.local

/**
 * Modular extension data for [DeepWordAnalysisProvider]:
 * - Full curated conjugation/grammar specs for all 35 newly added Werbetechnik verbs
 * - Curated Russian->German gender traps for newly added nouns
 * - Rich adjective profiles (antonyms, typical workshop noun collocations, usage notes)
 * - Rich workshop phrase profiles (literal meaning, shop-floor usage context)
 */
internal object DeepExtraSpecs {

    val extraCuratedVerbs: Map<String, DeepWordAnalysisProvider.CuratedVerbSpec> = mapOf(
        // Stage 1
        "kalkulieren" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "kalkulieren",
            "ich kalkuliere", "du kalkulierst", "er kalkuliert", "kalkulierte", "hat kalkuliert",
            "Kalkuliere das Projekt sauber!", "Kalkulieren Sie bitte Material und Montage!",
            "+ Akk (Kosten / Angebot kalkulieren)",
            "Alle Material- und Montagekosten werden sauber kalkuliert.",
            "Все расходы на материал и монтаж точно калькулируются.",
            listOf("die Kalkulation (калькуляция)", "berechnen (рассчитывать)", "das Angebot (КП)"),
            listOf(
                WordCollocation("den Preis knapp kalkulieren", "рассчитать цену впритык"),
                WordCollocation("zwei Monteure einkalkulieren", "заложить в расчёт двух монтажников")
            ),
            "Глагол на -ieren → Perfekt без ge-: hat kalkuliert."
        ),
        "beschriften" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "be-", "schriften",
            "ich beschrifte", "du beschriftest", "er beschriftet", "beschriftete", "hat beschriftet",
            "Beschrifte das Schild sauber!", "Beschriften Sie bitte das Schaufenster!",
            "+ Akk (ein Fahrzeug / Schild beschriften)",
            "Der neue Transporter wird morgen komplett beschriftet.",
            "Новый фургон завтра полностью брендируют надписями.",
            listOf("die Beschriftung (нанесение надписей)", "die Fahrzeugbeschriftung (оклейка авто)", "die Schrift (шрифт)"),
            listOf(
                WordCollocation("ein Schaufenster beschriften", "нанести надписи на витрину"),
                WordCollocation("einen Lieferwagen beschriften", "забрендировать фургон")
            ),
            "Неотделяемая be- → Perfekt без ge-: hat beschriftet. Основной глагол всей профессии Werbetechnik!"
        ),

        // Stage 3
        "kaschieren" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "kaschieren",
            "ich kaschiere", "du kaschierst", "er kaschiert", "kaschierte", "hat kaschiert",
            "Kaschiere den Druck auf Dibond!", "Kaschieren Sie die Folie blasenfrei!",
            "+ Akk + auf + Akk (Folie auf eine Platte kaschieren)",
            "Der laminierte Druck wird auf 3 mm Dibond kaschiert.",
            "Ламинированный принт накатывается на Dibond 3 мм.",
            listOf("die Kaschierung (накатка / каширование)", "aufkaschieren (накатать сверху)", "der Laminator (ламинатор)"),
            listOf(
                WordCollocation("auf Alu-Verbund kaschieren", "накатать на композитную панель"),
                WordCollocation("durch den Laminator kaschieren", "накатать через ламинатор")
            ),
            "Глагол на -ieren → Perfekt без ge-: hat kaschiert. В цеху часто говорят aufkaschieren."
        ),

        // Stage 4
        "säumen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "säumen",
            "ich säume", "du säumst", "er säumt", "säumte", "hat gesäumt",
            "Säume das Banner rundum!", "Säumen Sie bitte alle vier Kanten!",
            "+ Akk (ein Banner / eine Plane säumen)",
            "Das PVC-Banner wird rundum gesäumt und alle 50 cm geöst.",
            "ПВХ-баннер подгибается по периметру и люверсуется каждые 50 см.",
            listOf("der Saum (подгиб края)", "der Hohlsaum (карман под трубу)", "umsäumen (обшить/подвернуть край)"),
            listOf(
                WordCollocation("ein Banner rundum säumen", "сделать подгиб баннера по периметру"),
                WordCollocation("einen Hohlsaum schweißen", "проварить карман под трубу")
            ),
            "Простой слабый глагол → Perfekt с ge-: hat gesäumt."
        ),
        "verschweißen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ver-", "schweißen",
            "ich verschweiße", "du verschweißt", "er verschweißt", "verschweißte", "hat verschweißt",
            "Verschweiße den Saum sauber!", "Verschweißen Sie bitte die Ecken dicht!",
            "+ Akk (den Saum / die Profile verschweißen)",
            "Die Ränder der Plane werden heiß verschweißt.",
            "Края баннера свариваются горячим воздухом.",
            listOf("schweißen (сваривать)", "die Schweißnaht (сварной шов)", "das Heißluftschweißgerät (сварочный фен)"),
            listOf(
                WordCollocation("den Bannersaum verschweißen", "проварить край баннера"),
                WordCollocation("Aluminiumprofile verschweißen", "сварить алюминиевые профили")
            ),
            "Неотделяемая ver- → Perfekt БЕЗ ge-: hat verschweißt."
        ),
        "abkanten" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "kanten",
            "ich kante ab", "du kantest ab", "er kantet ab", "kantete ab", "hat abgekantet",
            "Kante das Blech um 90 Grad ab!", "Kanten Sie die Kassette bitte ab!",
            "+ Akk (Blech / Alu-Platte abkanten)",
            "Die 2 mm Aluminiumplatte wird an der Kantbank abgekantet.",
            "Алюминиевый лист 2 мм гнётся на листогибе.",
            listOf("die Kantbank (листогиб)", "die Abkantung (отбортовка)", "die Kante (кромка)"),
            listOf(
                WordCollocation("eine Werbekassette abkanten", "согнуть рекламную кассету"),
                WordCollocation("um 90 Grad abkanten", "загнуть на 90 градусов")
            ),
            "Отделяемая ab- + основа на -t → du kantest ab, er kantet ab, Perfekt: hat abgekantet."
        ),
        "nieten" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "nieten",
            "ich niete", "du nietest", "er nietet", "nietete", "hat genietet",
            "Niete die Rückwand fest!", "Nieten Sie bitte die Haltewinkel an!",
            "+ Akk (Blech / Rückwand nieten)",
            "Die Rückwand wird mit Edelstahl-Blindnieten genietet.",
            "Задняя стенка приклёпывается нержавеющими вытяжными заклёпками.",
            listOf("die Blindniete (вытяжная заклёпка)", "die Nietzange (заклёпочник)", "annieten (приклепать)"),
            listOf(
                WordCollocation("mit der Nietzange nieten", "клепать заклёпочником"),
                WordCollocation("Aluwinkel annieten", "приклепать алюминиевые уголки")
            ),
            "Основа на -t → соединительная -e-: du nietest, er nietet, hat genietet."
        ),
        "senken" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "senken",
            "ich senke", "du senkst", "er senkt", "senkte", "hat gesenkt",
            "Senke das Bohrloch leicht an!", "Senken Sie die Schraubenlöcher sauber!",
            "+ Akk (Bohrlöcher senken)",
            "Alle Löcher im Rahmen werden für Senkkopfschrauben gesenkt.",
            "Все отверстия в раме зенкуются под винты с потайной головкой.",
            listOf("der Senker (зенкер)", "die Senkkopfschraube (винт с потайной головкой)", "ansenken (раззенковать)"),
            listOf(
                WordCollocation("Bohrlöcher sauber senken", "аккуратно раззенковать отверстия"),
                WordCollocation("mit dem Kegelsenker arbeiten", "работать коническим зенкером")
            ),
            "Не путайте слабый senken (зенковать / опускать: hat gesenkt) и сильный sinken (тонуть / падать: ist gesunken)!"
        ),
        "anzeichnen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "an-", "zeichnen",
            "ich zeichne an", "du zeichnest an", "er zeichnet an", "zeichnete an", "hat angezeichnet",
            "Zeichne die Bohrpunkte an!", "Zeichnen Sie die Schnittlinie genau an!",
            "+ Akk (Bohrpunkte / Schnittlinie anzeichnen)",
            "Alle Befestigungspunkte werden zuerst mit Bleistift angezeichnet.",
            "Все точки крепления сначала размечаются карандашом.",
            listOf("die Zeichnung (чертёж)", "anreißen (размечать чертилкой по металлу)"),
            listOf(
                WordCollocation("die Bohrlöcher anzeichnen", "разметить отверстия под сверление"),
                WordCollocation("mit Winkel und Bleistift anzeichnen", "разметить угольником и карандашом")
            ),
            "Отделяемая an- + основа на -chn → добавляется -e-: du zeichnest an, er zeichnet an, hat angezeichnet."
        ),
        "körnen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "körnen",
            "ich körne", "du körnst", "er körnt", "körnte", "hat gekörnt",
            "Körne die Punkte im Metall!", "Körnen Sie bitte vor dem Bohren!",
            "+ Akk (Bohrpunkte / Metall körnen)",
            "Jeder Bohrpunkt im Aluminium wird vorab gekörnt.",
            "Каждая точка сверления в алюминии заранее накернивается.",
            listOf("der Körner (кернер)", "ankörnen (накернить)"),
            listOf(
                WordCollocation("Edelstahl vor dem Bohren körnen", "накернить нержавейку перед сверлением"),
                WordCollocation("genau auf dem Kreuz körnen", "накернить точно на перекрестии разметки")
            ),
            "Простой слабый глагол → Perfekt: hat gekörnt. В цеху часто с приставкой ankörnen."
        ),
        "grundieren" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "grundieren",
            "ich grundiere", "du grundierst", "er grundiert", "grundierte", "hat grundiert",
            "Grundiere das Aluprofil zuerst!", "Grundieren Sie die Fläche vor dem Lackieren!",
            "+ Akk (Metall / Rahmen grundieren)",
            "Blankes Aluminium muss vor dem Lackieren grundiert werden.",
            "Голый алюминий перед покраской должен быть загрунтован.",
            listOf("die Grundierung (грунтовка)", "der Untergrund (основание)"),
            listOf(
                WordCollocation("Aluminium sauber grundieren", "качественно загрунтовать алюминий"),
                WordCollocation("mit Haftgrund grundieren", "загрунтовать адгезионным грунтом")
            ),
            "Глагол на -ieren → Perfekt без ge-: hat grundiert."
        ),
        "pulverbeschichten" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "be-", "schichten",
            "ich pulverbeschichte", "du pulverbeschichtest", "er pulverbeschichtet", "pulverbeschichtete", "hat pulverbeschichtet",
            "Lass den Rahmen pulverbeschichten!", "Lassen Sie die Zargen in RAL 7016 pulverbeschichten!",
            "+ Akk (Rahmen / Gehäuse pulverbeschichten)",
            "Alle Stahl- und Aluteile werden in RAL 9005 pulverbeschichtet.",
            "Все стальные и алюминиевые детали покрываются порошковой краской RAL 9005.",
            listOf("die Pulverbeschichtung (порошковая покраска)", "pulvern (красить порошком, разг.)"),
            listOf(
                WordCollocation("in RAL 7016 pulverbeschichten lassen", "отдать в порошковую покраску в RAL 7016"),
                WordCollocation("wetterfest pulverbeschichtet", "с атмосферостойкой порошковой покраской")
            ),
            "Сложный техглагол с неотделяемой be- внутри → Perfekt БЕЗ ge-: hat pulverbeschichtet!"
        ),
        "abkleben" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "kleben",
            "ich klebe ab", "du klebst ab", "er klebt ab", "klebte ab", "hat abgeklebt",
            "Klebe die Kante mit Krepp ab!", "Kleben Sie bitte die Acrylscheibe ab!",
            "+ Akk (Kanten / Fenster mit Kreppband abkleben)",
            "Vor dem Silikonieren wird die Fuge sauber abgeklebt.",
            "Перед нанесением силикона шов аккуратно обклеивается малярным скотчем.",
            listOf("das Kreppband (малярный скотч)", "verkleben (наносить плёнку)"),
            listOf(
                WordCollocation("mit Malerkrepp abkleben", "обклеить малярным скотчем"),
                WordCollocation("die Silikonfuge abkleben", "обклеить шов под силикон")
            ),
            "Отделяемая ab- → ich klebe ab, Perfekt: hat abgeklebt."
        ),
        "versiegeln" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ver-", "siegeln",
            "ich versiegle", "du versiegelst", "er versiegelt", "versiegelte", "hat versiegelt",
            "Versiegle die Kante gut!", "Versiegeln Sie bitte alle offenen Schnittkanten!",
            "+ Akk (Kanten / Fugen versiegeln)",
            "Die Kanten der Lochfolie werden rundum versiegelt.",
            "Края перфоплёнки герметизируются по всему периметру.",
            listOf("die Kantenversiegelung (герметизация краёв)", "abdichten (герметизировать)"),
            listOf(
                WordCollocation("die Folienkante versiegeln", "загерметизировать край плёнки"),
                WordCollocation("Lötstellen wasserdicht versiegeln", "герметично запечатать места пайки")
            ),
            "Неотделяемая ver- → Perfekt БЕЗ ge-: hat versiegelt."
        ),
        "abisolieren" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "isolieren",
            "ich isoliere ab", "du isolierst ab", "er isoliert ab", "isolierte ab", "hat abisoliert",
            "Isoliere die Ader 10 mm ab!", "Isolieren Sie bitte das Kabel sauber ab!",
            "+ Akk (ein Kabel / eine Leitung abisolieren)",
            "Alle Zuleitungen werden 10 mm abisoliert und vercrimpt.",
            "Все питающие провода зачищаются на 10 мм и обжимаются.",
            listOf("die Abisolierzange (стриппер)", "die Isolierung (изоляция)"),
            listOf(
                WordCollocation("ein Kabel abisolieren", "зачистить кабель"),
                WordCollocation("mit der Abisolierzange abisolieren", "снять изоляцию стриппером")
            ),
            "Важно! Отделяемая ab- + глагол на -ieren → Perfekt БЕЗ ge-: hat abisoliert (не abgeisoliert!)."
        ),
        "crimpen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "crimpen",
            "ich crimpe", "du crimpst", "er crimpt", "crimpte", "hat gecrimpt",
            "Crimpe die Hülse fest!", "Crimpen Sie bitte alle Aderendhülsen!",
            "+ Akk (Aderendhülsen / Verbinder crimpen)",
            "Jede flexible Litze wird sauber mit einer Hülse gecrimpt.",
            "Каждая гибкая жила аккуратно обжимается наконечником.",
            listOf("die Crimpzange (кримпер)", "die Aderendhülse (наконечник НШВИ)", "verpressen (обжимать)"),
            listOf(
                WordCollocation("Aderendhülsen crimpen", "обжать наконечники НШВИ"),
                WordCollocation("Stoßverbinder wasserdicht crimpen", "обжать влагозащитные гильзы")
            ),
            "Англицизм в электромонтаже, спрягается как слабый глагол: hat gecrimpt."
        ),
        "erden" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "erden",
            "ich erde", "du erdest", "er erdet", "erdete", "hat geerdet",
            "Erde das Metallgehäuse!", "Erden Sie unbedingt den Alurahmen!",
            "+ Akk (das Gehäuse / die Anlage erden)",
            "Das Aluminiumgehäuse muss vorschriftsmäßig geerdet werden.",
            "Алюминиевый корпус должен быть заземлён по правилам.",
            listOf("die Erdung (заземление)", "der Schutzleiter / PE (провод заземления)"),
            listOf(
                WordCollocation("das Leuchtkastengehäuse erden", "заземлить корпус лайтбокса"),
                WordCollocation("über PE-Leiter erden", "заземлить через защитный проводник PE")
            ),
            "Основа на -d → du erdest, er erdet, Perfekt: hat geerdet. Обязательно по нормам VDE!"
        ),
        "durchmessen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "durch-", "messen",
            "ich messe durch", "du misst durch", "er misst durch", "maß durch", "hat durchgemessen",
            "Miss die Leitung kurz durch!", "Messen Sie bitte das Netzteil durch!",
            "+ Akk (eine Leitung / ein Netzteil durchmessen)",
            "Vor dem Hochziehen werden alle LED-Stränge durchgemessen.",
            "Перед подъёмом на высоту прозваниваются все ветки светодиодов.",
            listOf("das Multimeter (мультиметр)", "die Durchgangsprüfung (прозвонка цепи)", "ausmessen (замерять)"),
            listOf(
                WordCollocation("die 24V-Leitung durchmessen", "прозвонить линию 24 В"),
                WordCollocation("mit dem Multimeter durchmessen", "проверить мультиметром")
            ),
            "Отделяемая durch- + сильный messen (e → i): du misst durch, Perfekt: hat durchgemessen."
        ),

        // Stage 5
        "ausrakeln" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "rakeln",
            "ich rakle aus", "du rakelst aus", "er rakelt aus", "rakelte aus", "hat ausgerakelt",
            "Rakel das Wasser komplett aus!", "Rakeln Sie bitte von innen nach außen aus!",
            "+ Akk (Wasser / Luftblasen ausrakeln)",
            "Bei der Nassverklebung wird die Flüssigkeit vollständig ausgerakelt.",
            "При мокрой оклейке жидкость полностью выгоняется ракелем.",
            listOf("rakeln (прикатывать)", "nachrakeln (доприкатать)", "die Rakel (ракель)"),
            listOf(
                WordCollocation("Wasser blasenfrei ausrakeln", "выгнать воду без пузырей"),
                WordCollocation("Luftblasen sauber ausrakeln", "аккуратно выгнать пузыри воздуха")
            ),
            "Отделяемая aus- + rakeln → Perfekt: hat ausgerakelt."
        ),
        "umlegen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "um-", "legen",
            "ich lege um", "du legst um", "er legt um", "legte um", "hat umgelegt",
            "Leg die Folie um die Kante um!", "Legen Sie den Überstand sauber um!",
            "+ Akk + um + Akk (Folie um die Kante umlegen)",
            "Alle Türkanten werden 5 mm sauber umgelegt und getempert.",
            "Все кромки дверей аккуратно подворачиваются на 5 мм и прогреваются.",
            listOf("einlegen (укладывать/заправлять)", "anlegen (задавать в макете)"),
            listOf(
                WordCollocation("die Folie um die Türkante umlegen", "подвернуть плёнку за край двери"),
                WordCollocation("Kanten sauber umlegen", "аккуратно подвернуть края")
            ),
            "Отделяемая um- → ich lege um, Perfekt: hat umgelegt."
        ),
        "nachrakeln" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "nach-", "rakeln",
            "ich rakle nach", "du rakelst nach", "er rakelt nach", "rakelte nach", "hat nachgerakelt",
            "Rakel alle Kanten noch einmal nach!", "Rakeln Sie die Buchstaben nach dem Abziehen nach!",
            "+ Akk (Kanten / Buchstaben nachrakeln)",
            "Nach dem Tempern werden alle Sicken noch einmal nachgerakelt.",
            "После прогрева все выштамповки ещё раз прикатываются ракелем.",
            listOf("rakeln (прикатывать)", "ausrakeln (выгонять воду)"),
            listOf(
                WordCollocation("Kanten fest nachrakeln", "плотно доприкатать края"),
                WordCollocation("Buchstaben mit Filzrakel nachrakeln", "пройтись по буквам фетровым ракелем")
            ),
            "Отделяемая nach- (повторное действие) → hat nachgerakelt."
        ),
        "entspannen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "spannen",
            "ich entspanne", "du entspannst", "er entspannt", "entspannte", "hat entspannt",
            "Entspanne die Folie vor dem Schnitt!", "Entspannen Sie die Kante leicht mit Wärme!",
            "+ Akk (die Folie entspannen)",
            "Überdehnte Folie wird mit dem Fön kurz entspannt.",
            "Перетянутая плёнка слегка «отпускается» теплом фена.",
            listOf("die Spannung (натяжение)", "verspannen (натягивать баннер)"),
            listOf(
                WordCollocation("die Folie an der Kante entspannen", "снять натяжение плёнки на краю"),
                WordCollocation("spannungsfrei verkleben", "клеить без натяжения")
            ),
            "Неотделяемая ent- → Perfekt без ge-: hat entspannt. В оклейке означает «снять остаточное напряжение плёнки»!"
        ),
        "einschneiden" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ein-", "schneiden",
            "ich schneide ein", "du schneidest ein", "er schneidet ein", "schnitt ein", "hat eingeschnitten",
            "Schneide die Ecke vorsichtig ein!", "Schneiden Sie erst nach dem Abkühlen ein!",
            "+ Akk (Folie / Spalt einschneiden)",
            "Die Folie im Türspalt wird nach dem Abkühlen exakt eingeschnitten.",
            "Плёнка в дверном зазоре прорезается точно после остывания.",
            listOf("zuschneiden (подрезать в размер)", "der Entlastungsschnitt (разгрузочный надрез)"),
            listOf(
                WordCollocation("im Türspalt einschneiden", "прорезать в дверном зазоре"),
                WordCollocation("die Ecke vorsichtig einschneiden", "аккуратно надрезать угол")
            ),
            "Сильный глагол schneiden – schnitt – geschnitten + отделяемая ein- → hat eingeschnitten."
        ),
        "entfernen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "fernen",
            "ich entferne", "du entfernst", "er entfernt", "entfernte", "hat entfernt",
            "Entferne die alten Klebereste!", "Entfernen Sie die alte Folie restlos!",
            "+ Akk (alte Folie / Kleberückstände entfernen)",
            "Alle Kleberückstände werden mit Silikonentferner entfernt.",
            "Все остатки клея удаляются антисиликоном.",
            listOf("der Silikonentferner (антисиликон)", "die Entfernung (удаление / расстояние)"),
            listOf(
                WordCollocation("alte Folie mit Wärme entfernen", "снять старую плёнку с прогревом"),
                WordCollocation("Kleberückstände restlos entfernen", "полностью удалить остатки клея")
            ),
            "Неотделяемая ent- → Perfekt БЕЗ ge-: hat entfernt."
        ),
        "entstauben" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "stauben",
            "ich entstaube", "du entstaubst", "er entstaubt", "entstaubte", "hat entstaubt",
            "Entstaube die Fläche nochmal!", "Entstauben Sie das Schild vor dem Kaschieren!",
            "+ Akk (die Fläche / Platte entstauben)",
            "Die Acrylplatte wird unmittelbar vor dem Verkleben entstaubt.",
            "Акриловый лист обеспыливается прямо перед оклейкой.",
            listOf("staubfrei (без пыли)", "der Staub (пыль)"),
            listOf(
                WordCollocation("mit Mikrofasertuch entstauben", "обеспылить микрофиброй"),
                WordCollocation("die Motorhaube gründlich entstauben", "тщательно обеспылить капот")
            ),
            "Неотделяемая ent- (= удалить) + Staub → Perfekt БЕЗ ge-: hat entstaubt."
        ),

        // Stage 6
        "vorbohren" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "vor-", "bohren",
            "ich bohre vor", "du bohrst vor", "er bohrt vor", "bohrte vor", "hat vorgebohrt",
            "Bohr erst mit 4 mm vor!", "Bohren Sie das Profil bitte vor!",
            "+ Akk (ein Loch / Profil vorbohren)",
            "Bei hartem Material wird immer dünn vorgebohrt.",
            "В твёрдом материале всегда сначала засверливают тонким сверлом.",
            listOf("bohren (сверлить)", "der Bohrer (сверло)", "die Bohrschablone (шаблон сверления)"),
            listOf(
                WordCollocation("mit kleinem Bohrer vorbohren", "засверлить тонким сверлом"),
                WordCollocation("alle Befestigungslöcher vorbohren", "предварительно засверлить все отверстия")
            ),
            "Отделяемая vor- → ich bohre vor, Perfekt: hat vorgebohrt."
        ),
        "ausblasen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "blasen",
            "ich blase aus", "du bläst aus", "er bläst aus", "blies aus", "hat ausgeblasen",
            "Blas das Bohrloch gründlich aus!", "Blasen Sie bitte den Bohrstaub aus!",
            "+ Akk (das Bohrloch ausblasen)",
            "Jedes Bohrloch muss vor dem Verbundmörtel ausgeblasen werden.",
            "Каждое отверстие перед химанкером должно быть продуто.",
            listOf("der Ausbläser (насос-продувка)", "die Reinigungsbürste (ёршик для отверстий)"),
            listOf(
                WordCollocation("das Bohrloch zweimal ausblasen", "дважды продуть отверстие"),
                WordCollocation("Bohrstaub mit der Pumpe ausblasen", "выдуть буровую пыль насосом")
            ),
            "Сильный глагол с умлаутом a → ä в du/er: du bläst aus, er bläst aus, Perfekt: hat ausgeblasen!"
        ),
        "einspritzen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ein-", "spritzen",
            "ich spritze ein", "du spritzt ein", "er spritzt ein", "spritzte ein", "hat eingespritzt",
            "Spritz den Mörtel von hinten ein!", "Spritzen Sie den Verbundmörtel blasenfrei ein!",
            "+ Akk + in + Akk (Mörtel in die Hülse einspritzen)",
            "Der Injektionsmörtel wird luftblasenfrei in die Siebhülse eingespritzt.",
            "Химанкер закачивается без пузырей воздуха в сетчатую гильзу.",
            listOf("die Kartuschenpresse (пистолет для химанкера)", "der Verbundmörtel (химанкер)"),
            listOf(
                WordCollocation("Verbundmörtel ins Bohrloch einspritzen", "закачать химанкер в отверстие"),
                WordCollocation("von hinten nach vorn einspritzen", "заполнять от дна к краю")
            ),
            "Отделяемая ein- + основа на -z → du spritzt ein (без лишней s), Perfekt: hat eingespritzt."
        ),
        "aushärten" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "härten",
            "ich härte aus", "du härtest aus", "er härtet aus", "härtete aus", "ist ausgehärtet",
            "Warte, bis der Mörtel ausgehärtet ist!", "Lassen Sie den Kleber komplett aushärten!",
            "Intransitiv (изменение состояния → Perfekt с SEIN!)",
            "Nach 30 Minuten ist der Verbundmörtel vollständig ausgehärtet.",
            "Через 30 минут химанкер полностью затвердел.",
            listOf("die Aushärtezeit (время затвердевания)", "hart (твёрдый)"),
            listOf(
                WordCollocation("vollständig aushärten lassen", "дать полностью затвердеть"),
                WordCollocation("die Aushärtezeit beachten", "соблюдать время затвердевания")
            ),
            "ВНИМАНИЕ B1! Глагол изменения состояния → Perfekt со вспомогательным SEIN: Der Mörtel IST ausgehärtet!"
        ),
        "einhängen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ein-", "hängen",
            "ich hänge ein", "du hängst ein", "er hängt ein", "hängte ein", "hat eingehängt",
            "Häng den Gurt im Korb ein!", "Hängen Sie bitte das Schild sauber ein!",
            "+ Akk + in + Akk (Gurt / Schild einhängen)",
            "Der Auffanggurt wird vor der Fahrt im Korb eingehängt.",
            "Страховочная привязь пристёгивается в люльке перед подъёмом.",
            listOf("der Auffanggurt (страховочная привязь)", "die Absturzsicherung (страховка от падения)"),
            listOf(
                WordCollocation("den Karabiner sicher einhängen", "надёжно пристегнуть карабин"),
                WordCollocation("den Leuchtkasten in die Halterung einhängen", "навесить лайтбокс на кронштейн")
            ),
            "Отделяемая ein- → слабая форма (переходный глагол): ich hänge ein, hat eingehängt."
        ),
        "verspannen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ver-", "spannen",
            "ich verspanne", "du verspannst", "er verspannt", "verspannte", "hat verspannt",
            "Verspanne das Banner gleichmäßig!", "Verspannen Sie die Plane faltenfrei!",
            "+ Akk (Banner / Spanntuch verspannen)",
            "Das große Fassadenbanner wird mit Gummispannern im Rahmen verspannt.",
            "Большой фасадный баннер натягивается в раме на эспандеры.",
            listOf("das Spanntuch (натяжное полотно)", "entspannen (снимать натяжение)"),
            listOf(
                WordCollocation("ein Banner im Rahmen verspannen", "натянуть баннер в раме"),
                WordCollocation("faltenfrei verspannen", "натянуть без складок")
            ),
            "Неотделяемая ver- → Perfekt БЕЗ ge-: hat verspannt."
        ),
        "absichern" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "sichern",
            "ich sichere ab", "du sicherst ab", "er sichert ab", "sicherte ab", "hat abgesichert",
            "Sichere die Baustelle unten ab!", "Sichern Sie bitte den Gehweg mit Leitkegeln ab!",
            "+ Akk (die Baustelle / den Arbeitsbereich absichern)",
            "Der Gehweg unter dem Hubsteiger muss rundum abgesichert werden.",
            "Тротуар под автовышкой должен быть полностью огорожен и обезопасен.",
            listOf("die Absicherung (ограждение/страховка)", "absperren (перекрывать)", "die Sicherheit (безопасность)"),
            listOf(
                WordCollocation("die Baustelle mit Leitkegeln absichern", "огородить зону работ конусами"),
                WordCollocation("den Gefahrenbereich absichern", "обезопасить опасную зону")
            ),
            "Отделяемая ab- → ich sichere ab, Perfekt: hat abgesichert."
        ),

        // Stage 7
        "reklamieren" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "reklamieren",
            "ich reklamiere", "du reklamierst", "er reklamiert", "reklamierte", "hat reklamiert",
            "Reklamiere das fehlerhafte Material!", "Reklamieren Sie bitte schriftlich mit Fotos!",
            "+ Akk (einen Mangel / eine Lieferung reklamieren)",
            "Die beschädigte Acrylplatte wurde beim Lieferanten reklamiert.",
            "Повреждённый лист акрила был заявлен в рекламацию поставщику.",
            listOf("die Reklamation (рекламация)", "der Mangel (дефект)", "nachbessern (исправлять)"),
            listOf(
                WordCollocation("einen Farbfehler reklamieren", "предъявить претензию по цвету"),
                WordCollocation("eine fehlerhafte Lieferung reklamieren", "оформить рекламацию на бракованную поставку")
            ),
            "Глагол на -ieren → Perfekt БЕЗ ge-: hat reklamiert."
        ),
        "nachbessern" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "nach-", "bessern",
            "ich bessere nach", "du besserst nach", "er bessert nach", "besserte nach", "hat nachgebessert",
            "Bessere die Silikonfuge kurz nach!", "Bessern Sie bitte die Kante kostenlos nach!",
            "+ Akk (einen Mangel / eine Fuge nachbessern)",
            "Kleine Mängel werden innerhalb von 48 Stunden nachgebessert.",
            "Мелкие недочёты устраняются в течение 48 часов.",
            listOf("die Nachbesserung (доработка по гарантии)", "ausbessern (подкрашивать / подправлять)"),
            listOf(
                WordCollocation("einen Mangel vor Ort nachbessern", "устранить замечание на объекте"),
                WordCollocation("die Folienkante nachbessern", "доработать край плёнки")
            ),
            "Отделяемая nach- → ich bessere nach, Perfekt: hat nachgebessert. Юридический термин VOB/BGB!"
        ),
        "entsorgen" to DeepWordAnalysisProvider.CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "sorgen",
            "ich entsorge", "du entsorgst", "er entsorgt", "entsorgte", "hat entsorgt",
            "Entsorge den Elektroschrott getrennt!", "Entsorgen Sie bitte die alten Trafos fachgerecht!",
            "+ Akk (Altmaterial / Elektroschrott entsorgen)",
            "Demontierte Leuchtkästen werden fachgerecht entsorgt.",
            "Демонтированные лайтбоксы утилизируются по правилам.",
            listOf("die Entsorgung (утилизация)", "der Wertstoffhof (пункт приёма вторсырья)"),
            listOf(
                WordCollocation("Altanlagen fachgerecht entsorgen", "правильно утилизировать старые конструкции"),
                WordCollocation("Folienreste im Restmüll entsorgen", "выбросить обрезки плёнки в остаточный мусор")
            ),
            "Неотделяемая ent- → Perfekt БЕЗ ge-: hat entsorgt."
        )
    )

    val extraGenderTraps: Map<String, String> = mapOf(
        "bauschild" to "В русском «щит» — муж. рода, но в немецком das Schild (вывеска/табличка) → DAS Bauschild! (der Schild = боевой щит рыцаря)",
        "firmenschild" to "В русском «вывеска / табличка» — жен. рода, но в немецком DAS Schild (средний род)!",
        "nasenschild" to "В русском «консоль» — жен. рода, но корень das Schild всегда даёт DAS Nasenschild!",
        "leitsystem" to "В русском «система» — жен. рода, а в немецком DAS System → DAS Leitsystem!",
        "trägerpapier" to "В русском «подложка / бумага» — жен. рода, а в немецком DAS Papier → DAS Trägerpapier!",
        "schleppmesser" to "В русском «нож» — муж. рода, а в немецком DAS Messer → DAS Schleppmesser!",
        "entgittermesser" to "В русском «нож / скальпель» — муж. рода, а в немецком DAS Messer → DAS Entgittermesser!",
        "stahllineal" to "В русском «линейка» — жен. рода, а в немецком DAS Lineal → DAS Stahllineal!",
        "spanntuch" to "В русском «полотно» — сред., а «ткань» — жен.; в немецком DAS Tuch → DAS Spanntuch!",
        "multimeter" to "В русском «мультиметр» — муж. рода, а в немецком измерительные приборы на -meter обычно DAS Multimeter!",
        "schneideband" to "В русском «лента / нить» — жен. рода, но das Band (лента) → DAS Schneideband!",
        "infrarot-thermometer" to "В русском «термометр / пирометр» — муж. рода, а в немецком DAS Thermometer!",
        "anbauteil" to "В русском «деталь / элемент» — жен./муж., но das Teil (узел/деталь) → DAS Anbauteil!",
        "absperrband" to "В русском «лента» — жен. рода, но das Band → DAS Absperrband!",
        "zarge" to "В русском «борт буквы» — муж. рода, а в немецком DIE Zarge (-e → женский род)!",
        "sicke" to "В русском «паз / канал» — муж. рода, в немецком DIE Sicke (-e → женский род)!",
        "wasserwaage" to "В русском «уровень» — муж. рода, а в немецком DIE Wasserwaage (от die Waage → женский род)!",
        "mutter" to "Внимание на множественное число: die Muttern = гайки (а die Mütter = матери)!",
        "rechnung" to "В русском «счёт» — муж. рода, но суффикс -ung всегда даёт DIE Rechnung!",
        "senker" to "Инструмент на -er → DER Senker (мужской род), хотя в русском «зенковка» — ж.р.!",
        "schutzlaminat" to "В русском «ламинат» — муж. рода, а в немецком DAS Laminat → DAS Schutzlaminat!",
        "aluprofil" to "В русском «профиль» — муж. рода, а в немецком DAS Profil → DAS Aluprofil!",
        "silikon" to "В русском «силикон» — муж. рода, а в немецком материалы/вещества часто среднего рода: DAS Silikon!",
        "isopropanol" to "В русском «спирт / изопропанол» — муж. рода, а в немецком химическое вещество DAS Isopropanol!",
        "baugerüst" to "В русском «леса» (мн.ч.), а в немецком единственное число среднего рода DAS Baugerüst!",
        "ersatzteil" to "В русском «запчасть» — жен. рода, но das Teil → DAS Ersatzteil!",
        "druckdaten" to "В немецком DIE Druckdaten — только множественное число (Pluraletantum)!",
        "beachflag" to "В русском «флаг / виндер» — муж. рода, а в немецком DIE Beachflag (по роду die Flagge)!",
        "psa" to "В русском «СИЗ» (мн.ч. / ср.р.), а в немецком DIE PSA (от die Persönliche Schutzausrüstung)!",
        "wärmedämmverbundsystem" to "В русском «система утепления» — жен. рода, но корень das System → DAS Wärmedämmverbundsystem!"
    )

    val curatedAdjectives: Map<String, AdjectiveAnalysisProfile> = mapOf(
        "wetterfest" to AdjectiveAnalysisProfile(
            antonymDe = "nicht wetterfest / nur für Innenräume",
            antonymRu = "не для улицы / только для помещений",
            collocations = listOf(
                WordCollocation("eine wetterfeste Werbeanlage", "атмосферостойкая вывеска"),
                WordCollocation("wetterfeste Selbstklebefolie", "всепогодная самоклеящаяся плёнка"),
                WordCollocation("wetterfester Kundenstopper", "уличный всепогодный штендер")
            ),
            usageTipRu = "Ключевое слово при подборе материалов для улицы (Außenbereich)."
        ),
        "windfest" to AdjectiveAnalysisProfile(
            antonymDe = "windanfällig",
            antonymRu = "уязвимый к ветру",
            collocations = listOf(
                WordCollocation("ein windfestes Bauschild", "ветроустойчивый строительный щит"),
                WordCollocation("windfest verankern", "закрепить устойчиво к ветру")
            ),
            usageTipRu = "Используется для щитов, баннеров и пилонов на открытых площадках."
        ),
        "lichtecht" to AdjectiveAnalysisProfile(
            antonymDe = "verblichen / lichtempfindlich",
            antonymRu = "выцветший / выгорающий на солнце",
            collocations = listOf(
                WordCollocation("lichtechte Farben", "светостойкие краски"),
                WordCollocation("lichtechter Digitaldruck", "светостойкая цифровая печать")
            ),
            usageTipRu = "Часто идёт в паре с UV-beständig (УФ-стойкий)."
        ),
        "tragfähig" to AdjectiveAnalysisProfile(
            antonymDe = "nicht tragfähig / bröckelig",
            antonymRu = "ненесущий / осыпающийся",
            collocations = listOf(
                WordCollocation("ein tragfähiger Untergrund", "прочное несущее основание"),
                WordCollocation("tragfähiges Mauerwerk", "несущая кирпичная кладка")
            ),
            usageTipRu = "Обязательный термин при проверке фасада и WDVS перед монтажом тяжёлых вывесок."
        ),
        "spiegelverkehrt" to AdjectiveAnalysisProfile(
            antonymDe = "seitenrichtig",
            antonymRu = "в прямом (не зеркальном) виде",
            collocations = listOf(
                WordCollocation("spiegelverkehrt plotten", "резать на плоттере зеркально"),
                WordCollocation("spiegelverkehrt hinter Glas drucken", "печатать зеркально для наклейки за стекло")
            ),
            usageTipRu = "Антоним «seitenrichtig» (прямое изображение) — запомните эту пару для работы с витринами!"
        ),
        "verpixelt" to AdjectiveAnalysisProfile(
            antonymDe = "gestochen scharf / vektorisiert",
            antonymRu = "идеально чёткий / в векторе",
            collocations = listOf(
                WordCollocation("ein verpixeltes Logo", "пиксельный логотип"),
                WordCollocation("im Großformat verpixelt wirken", "выглядеть пиксельно в большом формате")
            ),
            usageTipRu = "Самое частое объяснение клиенту, почему JPG с сайта не подходит для печати 3×2 метра."
        ),
        "deckend" to AdjectiveAnalysisProfile(
            antonymDe = "transparent / durchscheinend",
            antonymRu = "прозрачный / просвечивающий",
            collocations = listOf(
                WordCollocation("stark deckende Folie", "плотная укрывистая плёнка"),
                WordCollocation("deckend weiß drucken", "печатать плотным белым")
            ),
            usageTipRu = "Для перекрытия старого цвета или тёмного фона нужна именно deckende Folie (Blockout)."
        ),
        "transparent" to AdjectiveAnalysisProfile(
            antonymDe = "opak / blickdicht",
            antonymRu = "непрозрачный / светонепроницаемый",
            collocations = listOf(
                WordCollocation("transparente Selbstklebefolie", "прозрачная самоклеящаяся плёнка"),
                WordCollocation("transparentes Acrylglas", "прозрачный акрил")
            ),
            usageTipRu = "Не путайте transparent (полностью прозрачный) и transluzent / lichtdurchlässig (рассеивающий свет, как молочный акрил)."
        ),
        "opak" to AdjectiveAnalysisProfile(
            antonymDe = "transparent / lichtdurchlässig",
            antonymRu = "прозрачный / светопропускающий",
            collocations = listOf(
                WordCollocation("opake Rückwand", "светонепроницаемая задняя стенка"),
                WordCollocation("opake Blockout-Folie", "непрозрачная плёнка Blockout")
            ),
            usageTipRu = "В светотехнике противопоставляется transluzent (светорассеивающий) и transparent."
        ),
        "matt" to AdjectiveAnalysisProfile(
            antonymDe = "glänzend",
            antonymRu = "глянцевый",
            collocations = listOf(
                WordCollocation("mattes Schutzlaminat", "матовый защитный ламинат"),
                WordCollocation("matt lackiertes Gehäuse", "матово окрашенный корпус")
            ),
            usageTipRu = "Для витрин и помещений клиенты почти всегда выбирают matt, чтобы не было бликов от ламп."
        ),
        "glänzend" to AdjectiveAnalysisProfile(
            antonymDe = "matt",
            antonymRu = "матовый",
            collocations = listOf(
                WordCollocation("glänzende Autofolie", "глянцевая автоплёнка"),
                WordCollocation("glänzendes Laminat", "глянцевый ламинат")
            ),
            usageTipRu = "Глянец делает цвета более сочными и легче моется на коммерческом транспорте."
        ),
        "seidenmatt" to AdjectiveAnalysisProfile(
            antonymDe = "hochglänzend",
            antonymRu = "высокоглянцевый",
            collocations = listOf(
                WordCollocation("RAL 7016 seidenmatt", "RAL 7016 полуматовый"),
                WordCollocation("seidenmatte Folie", "полуматовая (сатиновая) плёнка")
            ),
            usageTipRu = "Самый популярный стандарт покраски алюминиевых рам и корпусов лайтбоксов в Германии."
        ),
        "selbstklebend" to AdjectiveAnalysisProfile(
            antonymDe = "nicht klebend / magnetisch",
            antonymRu = "неклейкий / магнитный",
            collocations = listOf(
                WordCollocation("selbstklebende Folie", "самоклеящаяся плёнка"),
                WordCollocation("selbstklebende LED-Module", "LED-модули на клейкой основе")
            ),
            usageTipRu = "В прайсах и заказах часто сокращают до SK (SK-Folie)."
        ),
        "rückstandsfrei" to AdjectiveAnalysisProfile(
            antonymDe = "permanent klebend",
            antonymRu = "с постоянным (перманентным) клеем",
            collocations = listOf(
                WordCollocation("rückstandsfrei ablösbar", "снимаемый без следов клея"),
                WordCollocation("rückstandsfrei entfernen", "удалить без остатков")
            ),
            usageTipRu = "Очень важно для арендованных витрин, лизинговых авто и временных выставок."
        ),
        "wasserdicht" to AdjectiveAnalysisProfile(
            antonymDe = "undicht / nur für innen",
            antonymRu = "негерметичный / только для помещений",
            collocations = listOf(
                WordCollocation("ein wasserdichtes IP67-Netzteil", "водонепроницаемый блок питания IP67"),
                WordCollocation("wasserdichte Kabelverbindung", "герметичное соединение проводов")
            ),
            usageTipRu = "Для наружной световой рекламы проверяйте маркировку IP65 / IP67."
        ),
        "lichtdurchlässig" to AdjectiveAnalysisProfile(
            antonymDe = "opak / lichtundurchlässig",
            antonymRu = "непрозрачный для света",
            collocations = listOf(
                WordCollocation("lichtdurchlässiges Opal-Acryl", "светопропускающий молочный акрил"),
                WordCollocation("lichtdurchlässige Transluzentfolie", "транслюцентная светорассеивающая плёнка")
            ),
            usageTipRu = "Идеальное слово для описания лицевой части светового короба и объёмных букв."
        ),
        "rostfrei" to AdjectiveAnalysisProfile(
            antonymDe = "rostend / korrosionsanfällig",
            antonymRu = "ржавеющий / подверженный коррозии",
            collocations = listOf(
                WordCollocation("rostfreie Edelstahlschrauben", "нержавеющие винты из стали A4"),
                WordCollocation("rostfreie Blindnieten", "нержавеющие вытяжные заклёпки")
            ),
            usageTipRu = "На фасаде обычные оцинкованные винты дают ржавые подтёки — используйте только rostfrei (V2A/V4A)."
        ),
        "scharfkantig" to AdjectiveAnalysisProfile(
            antonymDe = "entgratet / abgerundet",
            antonymRu = "со снятой фаской / скруглённый",
            collocations = listOf(
                WordCollocation("eine scharfkantige Alu-Platte", "алюминиевая плита с острыми краями"),
                WordCollocation("scharfkantige Schnittkanten", "острые кромки после раскроя")
            ),
            usageTipRu = "Предупреждение по технике безопасности в цеху: надевайте Arbeitshandschuhe и снимайте фаску (entgraten)."
        ),
        "spannungslos" to AdjectiveAnalysisProfile(
            antonymDe = "unter Spannung",
            antonymRu = "под напряжением",
            collocations = listOf(
                WordCollocation("eine spannungslose Leitung", "обесточенная линия"),
                WordCollocation("Spannungsfreiheit prüfen", "проверить отсутствие напряжения")
            ),
            usageTipRu = "Правило электробезопасности перед работой с 230 В: проверить тестером, что линия spannungslos!"
        ),
        "blasenfrei" to AdjectiveAnalysisProfile(
            antonymDe = "mit Luftblasen",
            antonymRu = "с воздушными пузырями",
            collocations = listOf(
                WordCollocation("blasenfrei verkleben", "наклеить без пузырей"),
                WordCollocation("blasenfrei aufkaschieren", "накатать без пузырей")
            ),
            usageTipRu = "Главный критерий качества оклейки витрин, щитов и автомобилей."
        ),
        "faltenfrei" to AdjectiveAnalysisProfile(
            antonymDe = "faltig / zerknittert",
            antonymRu = "со складками / мятый",
            collocations = listOf(
                WordCollocation("ein Banner faltenfrei verspannen", "натянуть баннер без складок"),
                WordCollocation("die Folie faltenfrei umlegen", "подвернуть плёнку без заломов")
            ),
            usageTipRu = "Используется и в оклейке (Folierung), и при натяжке баннеров/Spanntuch."
        ),
        "fettfrei" to AdjectiveAnalysisProfile(
            antonymDe = "fettig / silikonhaltig",
            antonymRu = "жирный / со следами силикона",
            collocations = listOf(
                WordCollocation("ein fettfreier Untergrund", "обезжиренная поверхность"),
                WordCollocation("absolut fettfrei reinigen", "очистить полностью до обезжиривания")
            ),
            usageTipRu = "Обязательная тройка перед оклейкой: trocken, staubfrei und fettfrei!"
        ),
        "staubfrei" to AdjectiveAnalysisProfile(
            antonymDe = "staubig / verschmutzt",
            antonymRu = "пыльный / загрязнённый",
            collocations = listOf(
                WordCollocation("eine staubfreie Folierhalle", "бокс для оклейки без пыли"),
                WordCollocation("das Bohrloch staubfrei ausblasen", "продуть отверстие до чистоты от пыли")
            ),
            usageTipRu = "Важно и в оклейке (пылинка под плёнкой), и при химанкере (пыль в отверстии)."
        ),
        "spröde" to AdjectiveAnalysisProfile(
            antonymDe = "dehnbar / geschmeidig",
            antonymRu = "эластичный / гибкий",
            collocations = listOf(
                WordCollocation("eine alte spröde Folie", "старая пересохшая хрупкая плёнка"),
                WordCollocation("spröde Dichtungen", "пересохшие треснувшие уплотнители")
            ),
            usageTipRu = "Так объясняют клиенту, почему снятие старой 10-летней плёнки займёт больше времени."
        ),
        "dehnbar" to AdjectiveAnalysisProfile(
            antonymDe = "spröde / starr",
            antonymRu = "хрупкий / жёсткий",
            collocations = listOf(
                WordCollocation("sehr dehnbare Cast-Folie", "очень эластичная литая плёнка"),
                WordCollocation("warm gut dehnbar", "хорошо тянется при нагреве")
            ),
            usageTipRu = "Суффикс -bar означает «поддающийся действию» (dehnen = растягивать → dehnbar)."
        ),
        "waagerecht" to AdjectiveAnalysisProfile(
            antonymDe = "senkrecht / schief",
            antonymRu = "вертикальный / кривой",
            collocations = listOf(
                WordCollocation("waagerecht ausrichten", "выровнять строго горизонтально"),
                WordCollocation("ein waagerechter Schnitt", "горизонтальный рез")
            ),
            usageTipRu = "Запомните пару: waagerecht (горизонтально, как чаши весов — Waage) ↔ senkrecht (вертикально, как отвес)."
        ),
        "senkrecht" to AdjectiveAnalysisProfile(
            antonymDe = "waagerecht",
            antonymRu = "горизонтальный",
            collocations = listOf(
                WordCollocation("senkrecht aufstellen", "выставить строго вертикально"),
                WordCollocation("ein senkrechter Pylon", "вертикально стоящий пилон")
            ),
            usageTipRu = "Синоним в монтаже: im Lot (по отвесу)."
        ),
        "schief" to AdjectiveAnalysisProfile(
            antonymDe = "gerade / im Wasser",
            antonymRu = "ровный / по уровню",
            collocations = listOf(
                WordCollocation("das Schild hängt schief", "вывеска висит криво"),
                WordCollocation("schief gebohrt", "просверлено криво")
            ),
            usageTipRu = "Очень частое слово на монтаже в связке с напарником: «Links noch hoch, sonst hängt es schief!»"
        ),
        "bündig" to AdjectiveAnalysisProfile(
            antonymDe = "überstehend / versetzt",
            antonymRu = "выступающий / со смещением",
            collocations = listOf(
                WordCollocation("bündig abschließen", "стыковаться заподлицо"),
                WordCollocation("bündig versenkte Schrauben", "винты, утопленные заподлицо")
            ),
            usageTipRu = "Высший класс аккуратности в цеху и на монтаже."
        ),
        "dicht" to AdjectiveAnalysisProfile(
            antonymDe = "undicht",
            antonymRu = "протекающий / негерметичный",
            collocations = listOf(
                WordCollocation("eine dichte Silikonfuge", "герметичный силиконовый шов"),
                WordCollocation("die Kabeldurchführung ist dicht", "ввод кабеля герметичен")
            ),
            usageTipRu = "Запомните сразу пару dicht ↔ undicht + глагол abdichten (герметизировать)."
        ),
        "undicht" to AdjectiveAnalysisProfile(
            antonymDe = "dicht / wasserdicht",
            antonymRu = "герметичный / водонепроницаемый",
            collocations = listOf(
                WordCollocation("ein undichtes Gehäuse", "протекающий корпус"),
                WordCollocation("eine undichte Stelle abdichten", "загерметизировать место протечки")
            ),
            usageTipRu = "Главная причина выхода из строя LED-блоков питания и коррозии контактов."
        ),
        "rutschfest" to AdjectiveAnalysisProfile(
            antonymDe = "glatt / rutschig",
            antonymRu = "скользкий",
            collocations = listOf(
                WordCollocation("rutschfestes Fußbodenlaminat (R10)", "противоскользящий напольный ламинат R10"),
                WordCollocation("rutschfeste Stufen", "нескользящие ступени")
            ),
            usageTipRu = "В Германии для напольных наклеек в магазинах обязательно сертифицированное покрытие R9/R10."
        ),
        "defekt" to AdjectiveAnalysisProfile(
            antonymDe = "funktionsfähig / intakt",
            antonymRu = "исправный / рабочий",
            collocations = listOf(
                WordCollocation("ein defektes Netzteil", "неисправный блок питания"),
                WordCollocation("defekte LED-Module austauschen", "заменить неисправные LED-модули")
            ),
            usageTipRu = "Профессиональная замена разговорному «kaputt» при общении с клиентом и в акте."
        ),
        "flackernd" to AdjectiveAnalysisProfile(
            antonymDe = "gleichmäßig leuchtend",
            antonymRu = "ровно светящийся",
            collocations = listOf(
                WordCollocation("flackernde LEDs", "мигающие светодиоды"),
                WordCollocation("ein flackernder Leuchtkasten", "мерцающий лайтбокс")
            ),
            usageTipRu = "Типичный симптом умирающего блока питания или Wackelkontakt."
        ),
        "verblichen" to AdjectiveAnalysisProfile(
            antonymDe = "farbintensiv / lichtecht",
            antonymRu = "яркий / светостойкий",
            collocations = listOf(
                WordCollocation("eine stark verblichene Folie", "сильно выгоревшая плёнка"),
                WordCollocation("verblichene rote Schrift", "выцветшая красная надпись")
            ),
            usageTipRu = "Красный пигмент на солнце выгорает быстрее всех без УФ-ламината."
        ),
        "mängelfrei" to AdjectiveAnalysisProfile(
            antonymDe = "mangelhaft / fehlerhaft",
            antonymRu = "с дефектами / бракованный",
            collocations = listOf(
                WordCollocation("mängelfrei übergeben", "передать без замечаний"),
                WordCollocation("mängelfreie Abnahme", "приёмка без замечаний")
            ),
            usageTipRu = "Ключевое слово для графы в Abnahmeprotokoll при сдаче заказа."
        )
    )

    val curatedPhrases: Map<String, PhraseAnalysisProfile> = mapOf(
        "auf maß zuschneiden" to PhraseAnalysisProfile(
            literalMeaningRu = "подрезать точно под размер (auf Maß = по мерке)",
            whenUsedRu = "В цеху на форматно-раскроечной пиле, ЧПУ или монтажном столе после снятия размеров объекта.",
            registerNoteRu = "Стандартная цеховая связка · глагол zuschneiden отделяемый (wir schneiden ... auf Maß zu)."
        ),
        "vor ort ausmessen" to PhraseAnalysisProfile(
            literalMeaningRu = "замерять прямо на месте (vor Ort = непосредственно на объекте)",
            whenUsedRu = "При согласовании выезда к клиенту: заказчик прислал примерные размеры, но мастер обязан перемерить сам.",
            registerNoteRu = "Деловой и цеховой стандарт B1."
        ),
        "auf 1:1 anlegen" to PhraseAnalysisProfile(
            literalMeaningRu = "создавать макет в натуральную величину (1 к 1)",
            whenUsedRu = "В отделе графики при подготовке табличек, наклеек и шаблонов сверления 1:1.",
            registerNoteRu = "Для очень больших фасадов и баннеров используют альтернативу: im Maßstab 1:10 anlegen."
        ),
        "zur druckfreigabe schicken" to PhraseAnalysisProfile(
            literalMeaningRu = "отправить на разрешение к печати",
            whenUsedRu = "Финальный шаг дизайнера перед запуском заказа в печать/производство, чтобы клиент подтвердил текст и размеры.",
            registerNoteRu = "Официальная переписка с клиентом и общение между графикой и офисом."
        ),
        "auf format schneiden" to PhraseAnalysisProfile(
            literalMeaningRu = "резать в итоговый (чистовой) формат",
            whenUsedRu = "После широкоформатной печати и ламинации, когда по меткам обрезают поля и вылеты (Beschnitt).",
            registerNoteRu = "Ежедневная команда в печатном цеху."
        ),
        "ausgasen lassen" to PhraseAnalysisProfile(
            literalMeaningRu = "дать выйти газам (растворителю)",
            whenUsedRu = "После сольвентной печати: плёнку нельзя сразу ламинировать, иначе появятся пузыри и она отклеится.",
            registerNoteRu = "Профессиональный термин печатников (синоним: 24 Std. ablüften lassen)."
        ),
        "auf gehrung sägen" to PhraseAnalysisProfile(
            literalMeaningRu = "пилить «на ус» (под 45 градусов для стыковки угла рамы)",
            whenUsedRu = "При изготовлении алюминиевых рам лайтбоксов, багетов и клик-профилей.",
            registerNoteRu = "Классическая столярно-слесарная связка немецкого цеха."
        ),
        "die anlage steht unter spannung" to PhraseAnalysisProfile(
            literalMeaningRu = "установка стоит под напряжением (под током)",
            whenUsedRu = "Критическое предупреждение по технике безопасности при подключении или ремонте световых вывесок.",
            registerNoteRu = "Обязательная фраза электробезопасности на монтаже."
        ),
        "in die sicke einlegen" to PhraseAnalysisProfile(
            literalMeaningRu = "уложить (плёнку) в выштамповку кузова",
            whenUsedRu = "При оклейке фургонов и авто (Car Wrapping): плёнку не растягивают поверх углубления, а аккуратно вкладывают без напряжения.",
            registerNoteRu = "Главное правило оклейщиков, чтобы плёнка не поднялась (Hochkommen) через неделю."
        ),
        "auf stoß kleben" to PhraseAnalysisProfile(
            literalMeaningRu = "клеить «в стык» (край в край, без захода друг на друга)",
            whenUsedRu = "При оклейке матовой плёнкой (Milchglasfolie) на стекле или фотообоями, где нахлёст был бы виден тёмной полосой.",
            registerNoteRu = "Антоним: auf Überlappung kleben (внахлёст)."
        ),
        "auf überlappung kleben" to PhraseAnalysisProfile(
            literalMeaningRu = "клеить с нахлёстом (1–2 см одной полосы на другую)",
            whenUsedRu = "При наружной оклейке витрин и больших щитов составными полотнами, чтобы при усадке плёнки не появилась щель.",
            registerNoteRu = "Антоним: auf Stoß kleben."
        ),
        "nass verkleben" to PhraseAnalysisProfile(
            literalMeaningRu = "клеить на мокрую (на воду с каплей концентрата)",
            whenUsedRu = "При нанесении больших площадей матовой или прозрачной плёнки на стекло, чтобы иметь возможность подвинуть полотно.",
            registerNoteRu = "Антоним: trocken verkleben (на сухую)."
        ),
        "im wasser sein" to PhraseAnalysisProfile(
            literalMeaningRu = "дословно «быть в воде» (от пузырька в Wasserwaage — строительном уровне)",
            whenUsedRu = "Ежедневная цеховая и монтажная фраза: означает «висит идеально горизонтально по уровню».",
            registerNoteRu = "Живой немецкий идиом строителей и монтажников!"
        ),
        "auf kante setzen" to PhraseAnalysisProfile(
            literalMeaningRu = "поставить ровно на кромку / вровень по краю",
            whenUsedRu = "При разметке шаблона, стыковке панелей или навеске вывески точно по линии окна/фасада.",
            registerNoteRu = "Живая командная фраза на монтаже."
        ),
        "ohne mängel abnehmen" to PhraseAnalysisProfile(
            literalMeaningRu = "принять работу без дефектов и замечаний",
            whenUsedRu = "При финальной сдаче вывески заказчику и подписании Abnahmeprotokoll.",
            registerNoteRu = "Официальная формулировка для акта сдачи-приёмки."
        ),
        "auf garantie tauschen" to PhraseAnalysisProfile(
            literalMeaningRu = "заменить по гарантии (бесплатно для клиента)",
            whenUsedRu = "При сервисном выезде, если блок питания или LED-модуль вышел из строя в гарантийный срок.",
            registerNoteRu = "Частая фраза сервисных монтажников при общении с заказчиком."
        )
    )
}
