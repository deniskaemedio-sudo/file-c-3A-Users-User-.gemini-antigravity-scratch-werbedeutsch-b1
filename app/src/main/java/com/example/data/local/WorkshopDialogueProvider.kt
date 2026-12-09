package com.example.data.local

import com.example.data.ai.AiDialogScenario
import com.example.data.ai.WordDialogueLine
import com.example.data.ai.WordMiniDialogue
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordEntity
import com.example.data.model.WordType

/**
 * Provides instant, authentic German B1/B2 real-world workshop mini-dialogues (4 turns each)
 * for every Werbetechnik word — works 100% offline with zero wait time.
 * Covers flagship terms with hand-crafted shop-floor exchanges and builds grammatically accurate
 * (Nominativ / Akkusativ / Dativ) stage-specific dialogues for all other terms and custom cards.
 */
object WorkshopDialogueProvider {

    fun getBuiltInDialogue(word: WordEntity): WordMiniDialogue {
        val key = word.germanWord.trim().lowercase()
        findCuratedDialogue(key, word)?.let { return it }
        return buildContextualDialogue(word)
    }

    fun recommendedScenarioForStage(stage: ProcessStage): AiDialogScenario = when (stage) {
        ProcessStage.STAGE_1 -> AiDialogScenario.AUFMASS
        ProcessStage.STAGE_2 -> AiDialogScenario.GRAFIK
        ProcessStage.STAGE_3, ProcessStage.STAGE_4 -> AiDialogScenario.WERKSTATT
        ProcessStage.STAGE_5 -> AiDialogScenario.FOLIERUNG
        ProcessStage.STAGE_6 -> AiDialogScenario.MONTAGE
        ProcessStage.STAGE_7 -> AiDialogScenario.ABNAHME
    }

    private fun findCuratedDialogue(lowerWord: String, word: WordEntity): WordMiniDialogue? {
        return when {
            lowerWord.contains("lasermessgerät") || lowerWord.contains("entfernungsmesser") -> WordMiniDialogue(
                situationRu = "На замере фасада перед монтажом",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Hast du das Lasermessgerät dabei? Wir müssen die genaue Fassadenbreite aufnehmen.",
                        textRu = "Ты взял с собой лазерный дальномер? Нам нужно точно снять ширину фасада."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 1,
                        textDe = "Klar, liegt in meiner Tasche. Soll ich von Kante zu Kante messen?",
                        textRu = "Конечно, лежит у меня в сумке. Мерить от края до края?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Ja, genau — und miss mit dem Lasermessgerät auch die Montagehöhe bis zum Dach.",
                        textRu = "Да, точно — и замерь лазерным дальномером высоту монтажа до крыши."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 1,
                        textDe = "Sind 4,85 Meter Breite und 3,40 Meter Höhe. Ich trage das direkt ins Aufmaß ein.",
                        textRu = "Получается 4,85 метра ширина и 3,40 высота. Сразу заношу в лист замера."
                    )
                )
            )

            lowerWord.contains("leuchtkasten") -> WordMiniDialogue(
                situationRu = "Сборка и проверка светового короба в цеху",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Ist der Leuchtkasten für die Bäckerei schon fertig verkabelt?",
                        textRu = "Световой короб для пекарни уже полностью подключён по электрике?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Ja, die LED-Module sitzen fest. Ich mache gleich den Lichttest vor dem Verschließen.",
                        textRu = "Да, LED-модули закреплены. Сейчас сделаю тест подсветки перед закрытием."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Super, achte darauf, dass der Leuchtkasten gleichmäßig und ohne Schatten leuchtet.",
                        textRu = "Отлично, проследи, чтобы световой короб светился равномерно и без теней."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Sieht top aus — gleich schraube ich die Acrylscheibe drauf und packe ihn für morgen ein.",
                        textRu = "Выглядит отлично — сейчас прикручу акриловое стекло и упакую его на завтра."
                    )
                )
            )

            lowerWord.contains("profilbuchstabe") || lowerWord.contains("leuchtbuchstabe") -> WordMiniDialogue(
                situationRu = "Подготовка объёмных букв к монтажу",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Haben wir die Bohrschablone für die Profilbuchstaben schon im Transporter?",
                        textRu = "Мы уже положили шаблон сверления для объёмных букв в фургон?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Ja, die liegt aufgerollt neben den Kisten. Prüft jeden einzelnen Profilbuchstaben vor der Abfahrt.",
                        textRu = "Да, он свёрнут рядом с коробками. Проверьте каждую объёмную букву перед выездом."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Machen wir! Die Abstandshalter und das Netzteil sind auch komplett dabei.",
                        textRu = "Сделаем! Дистанционные держатели и блок питания тоже полностью на месте."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Perfekt, dann könnt ihr um acht auf der Baustelle loslegen.",
                        textRu = "Отлично, тогда в восемь можете начинать на объекте."
                    )
                )
            )

            lowerWord.contains("rakel") && !lowerWord.contains("rakeln") -> WordMiniDialogue(
                situationRu = "Оклейка витрины в зале оклейки",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 0,
                        textDe = "Reichst du mir mal kurz die Rakel mit der Filzkante rüber?",
                        textRu = "Подашь мне на секунду ракель с войлочной кромкой?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Hier, nimm die blaue — der Filz ist ganz frisch und macht keine Kratzer.",
                        textRu = "Вот, возьми синий — войлок совсем свежий и не оставляет царапин."
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 0,
                        textDe = "Danke! Bei dieser glänzenden Folie sieht man sonst sofort jede Spur von der Rakel.",
                        textRu = "Спасибо! На этой глянцевой плёнке иначе сразу видно каждый след от ракеля."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Stimmt. Ich halte dir unten die Bahn stramm, damit keine Blasen entstehen.",
                        textRu = "Точно. Я придержу тебе снизу полосу внатяжку, чтобы не было пузырей."
                    )
                )
            )

            lowerWord.contains("entgittern") || lowerWord.contains("entgitter") -> WordMiniDialogue(
                situationRu = "Выборка плёнки после плоттера",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Der Plotter ist durch — kannst du die kleinen Buchstaben schon mal entgittern?",
                        textRu = "Плоттер закончил — можешь уже начать выбирать мелкие буквы?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Mitarbeiter",
                        speakerIndex = 1,
                        textDe = "Klar, ich hole mir das Entgittermesser. Sind da viele feine Punzen drin?",
                        textRu = "Конечно, возьму нож для выборки. Там много мелких внутренних элементов?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Ja, besonders beim kleinen „e“ und „a“. Lass dir Zeit, damit nichts mit hochkommt.",
                        textRu = "Да, особенно в маленьких «e» и «a». Не торопись, чтобы ничего лишнего не оторвалось."
                    ),
                    WordDialogueLine(
                        speakerDe = "Mitarbeiter",
                        speakerIndex = 1,
                        textDe = "Kein Problem, in zwanzig Minuten ist alles sauber entgittert und bereit fürs Tape.",
                        textRu = "Без проблем, через двадцать минут всё будет чисто выбрано и готово под монтажку."
                    )
                )
            )

            lowerWord.contains("alu-verbund") || lowerWord.contains("dibond") -> WordMiniDialogue(
                situationRu = "Раскрой листа на фрезере / пиле",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Welche Stärke nehmen wir für das Firmenschild — drei Millimeter Alu-Verbundplatte?",
                        textRu = "Какую толщину берём для вывески фирмы — трёхмиллиметровую алюминиевую композитную панель?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Ja, drei Millimeter weiß matt reicht völlig für die Wandmontage.",
                        textRu = "Да, три миллиметра белой матовой вполне хватит для монтажа на стену."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Gut, dann schneide die Alu-Verbundplatte auf zwei Meter mal achtzig und entgrate die Kanten.",
                        textRu = "Хорошо, тогда отрежь композитную панель два метра на восемьдесят и сними фаску по краям."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Mache ich sofort. Danach ziehe ich die Schutzfolie ab und kaschiere den Druck drauf.",
                        textRu = "Сделаю сейчас. Потом сниму защитную плёнку и накачу сверху печать."
                    )
                )
            )

            lowerWord.contains("heißluft") || lowerWord.contains("heissluft") -> WordMiniDialogue(
                situationRu = "Прогрев плёнки в выштамповке авто",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 0,
                        textDe = "Gib mir mal bitte den Heißluftföhn, die Sicke an der Schiebetür spannt noch leicht.",
                        textRu = "Дай мне, пожалуйста, строительный фен, выштамповка на сдвижной двери ещё чуть тянет."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Hier bitte. Auf wie viel Grad soll ich ihn fürs Tempern einstellen?",
                        textRu = "Вот, держи. На сколько градусов выставить его для прогрева (темперирования)?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 0,
                        textDe = "Stell ihn auf etwa 90 Grad an der Oberfläche, aber halte das Thermometer daneben.",
                        textRu = "Выставь примерно на 90 градусов на поверхности, но держи рядом пирометр."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Alles klar, dann bleibt die Folie in der Sicke dauerhaft liegen und löst sich nicht.",
                        textRu = "Понял, тогда плёнка в углублении ляжет намертво и не отойдёт."
                    )
                )
            )

            lowerWord.contains("hubarbeitsbühne") || lowerWord.contains("steiger") -> WordMiniDialogue(
                situationRu = "Работа на высоте у фасада здания",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Steht die Hubarbeitsbühne gerade und ist der Bereich unten abgesperrt?",
                        textRu = "Автовышка стоит ровно и зона внизу огорожена?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Partner",
                        speakerIndex = 1,
                        textDe = "Ja, Hütchen und Absperrband sind draußen. Hast du deinen Gurt eingehakt?",
                        textRu = "Да, конусы и оградительная лента стоят. Ты пристегнул страховочный пояс?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Bin gesichert. Fahr uns mit der Hubarbeitsbühne langsam auf fünf Meter hoch.",
                        textRu = "Пристёгнут. Поднимай нас на вышке медленно на пять метров."
                    ),
                    WordDialogueLine(
                        speakerDe = "Partner",
                        speakerIndex = 1,
                        textDe = "Geht los — sag Bescheid, sobald wir genau auf Höhe der Bohrlöcher sind.",
                        textRu = "Поехали — скажи, как только будем ровно на уровне отверстий под сверление."
                    )
                )
            )

            lowerWord.contains("korrekturabzug") || lowerWord.contains("druckfreigabe") -> WordMiniDialogue(
                situationRu = "Согласование макета с заказчиком",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Grafiker",
                        speakerIndex = 0,
                        textDe = "Hat der Kunde den Korrekturabzug für das Schaufenster schon freigegeben?",
                        textRu = "Клиент уже утвердил макет на согласование для витрины?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Projektleiter",
                        speakerIndex = 1,
                        textDe = "Noch nicht ganz — er wollte die Telefonnummer etwas größer haben.",
                        textRu = "Ещё не совсем — он попросил сделать номер телефона немного крупнее."
                    ),
                    WordDialogueLine(
                        speakerDe = "Grafiker",
                        speakerIndex = 0,
                        textDe = "Kein Problem, ich ändere das schnell und schicke ihm den neuen Korrekturabzug per Mail.",
                        textRu = "Без проблем, быстро поправлю и отправлю ему новый макет на согласование по почте."
                    ),
                    WordDialogueLine(
                        speakerDe = "Projektleiter",
                        speakerIndex = 1,
                        textDe = "Super! Ohne schriftliche Freigabe starten wir auf keinen Fall den Druck.",
                        textRu = "Отлично! Без письменного согласования мы ни в коем случае не запускаем печать."
                    )
                )
            )

            lowerWord.contains("abnahmeprotokoll") || lowerWord.contains("abnahme") -> WordMiniDialogue(
                situationRu = "Сдача готовой вывески заказчику",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "So, die Leuchtanlage ist montiert und leuchtet. Wollen wir kurz gemeinsam schauen?",
                        textRu = "Итак, световая конструкция смонтирована и светится. Посмотрим вместе?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kunde",
                        speakerIndex = 1,
                        textDe = "Ja, sehr gerne! Die Farben und die Ausleuchtung sehen wirklich klasse aus.",
                        textRu = "Да, с удовольствием! Цвета и подсветка выглядят просто отлично."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Freut mich! Wenn alles passt, bräuchte ich nur noch Ihre Unterschrift auf dem Abnahmeprotokoll.",
                        textRu = "Рад слышать! Если всё подходит, мне нужна только ваша подпись в акте приёмки."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kunde",
                        speakerIndex = 1,
                        textDe = "Gebe ich Ihnen sofort. Vielen Dank für die saubere Arbeit!",
                        textRu = "Подпишу прямо сейчас. Большое спасибо за аккуратную работу!"
                    )
                )
            )

            lowerWord.contains("schneideplotter") || lowerWord == "plotter" -> WordMiniDialogue(
                situationRu = "Настройка резки на плоттере",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Ist der Schneideplotter gerade frei? Ich muss noch zehn Meter weiße Folie schneiden.",
                        textRu = "Режущий плоттер сейчас свободен? Мне нужно ещё нарезать десять метров белой плёнки."
                    ),
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 1,
                        textDe = "In fünf Minuten ist er fertig. Denk aber an den Testschnitt wegen des Messerdrucks.",
                        textRu = "Через пять минут освободится. Но не забудь сделать тестовый рез, чтобы проверить давление ножа."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Guter Hinweis — ich habe die gegossene Folie, da brauche ich etwas weniger Druck.",
                        textRu = "Хорошее напоминание — у меня литая плёнка, для неё нужно чуть меньше давление."
                    ),
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 1,
                        textDe = "Genau, sonst schneidet der Schneideplotter bis ins Trägerpapier durch.",
                        textRu = "Точно, иначе плоттер прорежет насквозь до подложки."
                    )
                )
            )

            lowerWord.contains("netzteil") -> WordMiniDialogue(
                situationRu = "Подбор и подключение блока питания LED",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Welches Netzteil nehmen wir für die zwölf Volt LED-Module draußen an der Fassade?",
                        textRu = "Какой блок питания берём для двенадцативольтовых LED-модулей снаружи на фасаде?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Unbedingt eins mit Schutzart IP67 und mindestens zwanzig Prozent Leistungsreserve.",
                        textRu = "Обязательно со степенью защиты IP67 и минимум с двадцатью процентами запаса по мощности."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Alles klar, dann packe ich das 100-Watt-Netzteil und wasserdichte Verbinder ein.",
                        textRu = "Понял, тогда кладу 100-ваттный блок питания и влагозащищённые клеммы."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Super, montiere das Netzteil so, dass man später im Servicefall leicht drankommt.",
                        textRu = "Отлично, смонтируй блок питания так, чтобы потом при обслуживании к нему было легко добраться."
                    )
                )
            )

            lowerWord.contains("laminator") || lowerWord.contains("laminieren") -> WordMiniDialogue(
                situationRu = "Ламинация свежего отпечатка",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 0,
                        textDe = "Können wir den Digitaldruck für den Transporter schon laminieren?",
                        textRu = "Мы уже можем ламинировать цифровую печать для фургона?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Warte lieber noch bis morgen früh — die Druckfarben müssen erst richtig ausgasen.",
                        textRu = "Подожди лучше до завтрашнего утра — краски сначала должны как следует просохнуть (выветриться)."
                    ),
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 0,
                        textDe = "Stimmt, sonst wirft das Laminat später Blasen. Ich nehme dann morgen das matte UV-Laminat.",
                        textRu = "Верно, иначе ламинат потом пойдёт пузырями. Тогда завтра возьму матовый UV-ламинат."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Genau richtig, das schützt den Druck perfekt vor Sonne und Waschanlage.",
                        textRu = "Совершенно верно, это отлично защитит печать от солнца и автомойки."
                    )
                )
            )

            word.parsedType.hasArticle && lowerWord.contains("blase") -> WordMiniDialogue(
                situationRu = "Проверка качества оклейки стекла",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Schau mal oben links — da ist noch eine kleine Blase unter der Folie.",
                        textRu = "Посмотри сверху слева — там под плёнкой остался маленький воздушный пузырёк."
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 1,
                        textDe = "Danke fürs Adlerauge! Ich steche die Blase ganz fein mit der Nadel an und rakle die Luft raus.",
                        textRu = "Спасибо за зоркий глаз! Я аккуратно проколю пузырь иглой и выгоню воздух ракелем."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Perfekt, jetzt sieht man überhaupt nichts mehr — die Fläche ist komplett glatt.",
                        textRu = "Идеально, теперь вообще ничего не видно — поверхность полностью гладкая."
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 1,
                        textDe = "Super, dann können wir die Scheibe noch kurz abwischen und dem Kunden zeigen.",
                        textRu = "Супер, тогда ещё быстро протрём стекло и покажем клиенту."
                    )
                )
            )

            lowerWord.contains("isopropanol") || lowerWord.contains("entfetten") -> WordMiniDialogue(
                situationRu = "Подготовка поверхности перед оклейкой",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Hast du die Seitenwand schon mit Isopropanol entfettet?",
                        textRu = "Ты уже обезжирил боковую стенку изопропанолом?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 1,
                        textDe = "Ja, zweimal abgewischt — besonders rund um die Kanten und Dichtungen.",
                        textRu = "Да, протёр дважды — особенно вокруг кромок и уплотнителей."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Sehr gut, sonst hält die Folie am Rand nicht und löst sich nach dem ersten Regen.",
                        textRu = "Очень хорошо, иначе плёнка по краю не удержится и отойдёт после первого дождя."
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 1,
                        textDe = "Alles trocken und staubfrei — ich lege jetzt die erste Bahn an.",
                        textRu = "Всё сухо и без пыли — сейчас прикладываю первую полосу."
                    )
                )
            )

            lowerWord.contains("übertragungsfolie") || lowerWord.contains("transferfolie") || lowerWord.contains("applikationstape") -> WordMiniDialogue(
                situationRu = "Накатка монтажной плёнки в цеху",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Welche Übertragungsfolie nehmen wir — Papier oder transparent?",
                        textRu = "Какую монтажную плёнку берём — бумажную или прозрачную?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 1,
                        textDe = "Für die Schaufenster-Montage lieber transparente Übertragungsfolie, dann sehen wir genau die Ausrichtung.",
                        textRu = "Для монтажа на витрину лучше прозрачную монтажку, так мы точно видим выравнивание."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 0,
                        textDe = "Alles klar, ich rakle sie schön fest an, damit alle Buchstaben sauber mitkommen.",
                        textRu = "Понял, хорошо прикатаю её ракелем, чтобы все буквы ровно перенеслись."
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 1,
                        textDe = "Top, und beim Abziehen am Fenster ziehen wir sie ganz flach im 180-Grad-Winkel ab.",
                        textRu = "Отлично, а при снятии на окне будем тянуть её максимально плоско под углом 180 градусов."
                    )
                )
            )

            lowerWord.contains("gewindestange") || lowerWord.contains("verbundmörtel") -> WordMiniDialogue(
                situationRu = "Крепление вывески на утеплённый фасад (WDVS)",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Die Fassade hat zwölf Zentimeter Dämmung — normale Dübel halten hier nicht.",
                        textRu = "У фасада двенадцать сантиметров утеплителя — обычные дюбели здесь не удержат."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Richtig, wir setzen lange Gewindestangen mit Siebhülsen und Verbundmörtel bis ins Mauerwerk.",
                        textRu = "Верно, ставим длинные резьбовые шпильки с сетчатыми гильзами и химическим анкером прямо в кладку."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Ich blase die Bohrlöcher sauber aus, damit der Verbundmörtel richtig abbindet.",
                        textRu = "Я тщательно продую отверстия, чтобы химический анкер хорошо схватился."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 1,
                        textDe = "Perfekt — zehn Minuten aushärten lassen, und dann hängen wir den Rahmen auf.",
                        textRu = "Отлично — дадим десять минут застыть, а потом навесим раму."
                    )
                )
            )

            else -> null
        }
    }

    private fun buildContextualDialogue(word: WordEntity): WordMiniDialogue {
        val term = word.germanWord.trim()
        val ru = word.russianTranslation.trim().ifBlank { term }
        val slangHintDe = if (word.workshopTerm.isNotBlank()) " (${word.workshopTerm})" else ""
        val type = word.parsedType

        val isPlural = word.isPluralOnly
        // Grammatically exact Nominativ / Akkusativ / Dativ / Genitiv forms for German nouns
        val nom = if (isPlural) {
            "die $term"
        } else {
            when (type) {
                WordType.DER -> "der $term"
                WordType.DIE -> "die $term"
                WordType.DAS -> "das $term"
                else -> term
            }
        }
        val akk = if (isPlural) {
            "die $term"
        } else {
            when (type) {
                WordType.DER -> "den $term"
                WordType.DIE -> "die $term"
                WordType.DAS -> "das $term"
                else -> term
            }
        }
        val datPluralNoun = if (term.endsWith("n") || term.endsWith("s")) term else "${term}n"
        val dat = if (isPlural) {
            "den $datPluralNoun"
        } else {
            when (type) {
                WordType.DER -> "dem $term"
                WordType.DIE -> "der $term"
                WordType.DAS -> "dem $term"
                else -> term
            }
        }
        val genEnding = when {
            isPlural || type == WordType.DIE -> ""
            term.endsWith("us", true) -> ""
            term.endsWith("s", true) || term.endsWith("ß", true) || term.endsWith("z", true) -> "es"
            term.length <= 5 && !term.endsWith("er", true) && !term.endsWith("el", true) && !term.endsWith("en", true) -> "es"
            else -> "s"
        }
        val gen = if (isPlural) {
            "der $term"
        } else {
            when (type) {
                WordType.DER, WordType.DAS -> "des $term$genEnding"
                WordType.DIE -> "der $term"
                else -> term
            }
        }
        val verbSein = if (isPlural) "sind" else "ist"
        val verbSeinCap = if (isPlural) "Sind" else "Ist"
        val verbLiegen = if (isPlural) "liegen" else "liegt"
        val verbPassen = if (isPlural) "passen" else "passt"
        val verbPassenCap = if (isPlural) "Passen" else "Passt"
        val verbAussehen = if (isPlural) "aussehen" else "aussieht"

        // Verb dialogues
        if (type == WordType.VERB) {
            return buildVerbDialogue(word, term, ru)
        }

        // Adjective / state dialogues
        if (type == WordType.ADJECTIVE) {
            val partner = when (word.parsedStage) {
                ProcessStage.STAGE_2 -> "Grafiker"
                ProcessStage.STAGE_5 -> "Folierer"
                ProcessStage.STAGE_6 -> "Partner"
                else -> "Kollege"
            }
            val exDe = word.exampleDe.takeIf { it.isNotBlank() } ?: "Achte darauf, dass alles $term ist."
            val exRu = word.exampleRu.takeIf { it.isNotBlank() } ?: "Проследи, чтобы всё было «$ru»."
            return WordMiniDialogue(
                situationRu = "Контроль качества на этапе «${word.parsedStage.shortChipRu}»",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Schau mal kurz drüber — ist das Ergebnis wirklich $term?",
                        textRu = "Глянь быстро — результат действительно «$ru»?"
                    ),
                    WordDialogueLine(
                        speakerDe = partner,
                        speakerIndex = 1,
                        textDe = exDe,
                        textRu = exRu
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Sehr gut! Gerade bei diesem Kundenauftrag ist es wichtig, dass alles sauber und $term bleibt.",
                        textRu = "Очень хорошо! Именно в этом заказе важно, чтобы всё оставалось аккуратным и «$ru»."
                    ),
                    WordDialogueLine(
                        speakerDe = partner,
                        speakerIndex = 1,
                        textDe = "Verstanden, ich kontrolliere die Kanten gleich noch einmal vor der Übergabe.",
                        textRu = "Понял, я ещё раз проверю все края перед передачей."
                    )
                )
            )
        }

        // Phrase dialogues
        if (type == WordType.PHRASE) {
            val exDe = word.exampleDe.takeIf { it.isNotBlank() } ?: "Denk bitte daran: $term."
            val exRu = word.exampleRu.takeIf { it.isNotBlank() } ?: "Не забудь: $ru."
            return WordMiniDialogue(
                situationRu = "Живой разговор на этапе «${word.parsedStage.shortChipRu}»",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Wie gehen wir bei diesem Auftrag am besten vor, damit es keine Reklamation gibt?",
                        textRu = "Как нам лучше действовать в этом заказе, чтобы не было рекламации?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = exDe,
                        textRu = exRu
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Genau richtig — «$term» ist hier der entscheidende Punkt.",
                        textRu = "Абсолютно верно — «$ru» здесь самый важный момент."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Alles klar, ich setze das direkt so um und sag Bescheid, wenn ich durch bin.",
                        textRu = "Понял, сразу так и сделаю и скажу, когда закончу."
                    )
                )
            )
        }

        // Stage-specific realistic workshop dialogues for nouns (DER / DIE / DAS)
        return when (word.parsedStage) {
            ProcessStage.STAGE_1 -> WordMiniDialogue(
                situationRu = "На замере объекта с напарником",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Wir fahren gleich zum Kunden zum Aufmaß. Brauchen wir $akk$slangHintDe vor Ort?",
                        textRu = "Мы сейчас едем к клиенту на замер. Нам понадобится «$ru» на объекте?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 1,
                        textDe = "Auf jeden Fall! Ohne $akk können wir das Angebot später nicht sauber kalkulieren.",
                        textRu = "Обязательно! Без «$ru» мы потом не сможем точно рассчитать смету."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Gut, prüf bitte kurz, ob $nom schon im Auto $verbLiegen, und mach vor Ort auch Fotos.",
                        textRu = "Хорошо, проверь, пожалуйста, лежит ли «$ru» уже в машине, и сделай фото на объекте."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 1,
                        textDe = "Schon erledigt! Ich schreibe danach alle Daten direkt ins Aufmaßblatt.",
                        textRu = "Уже сделано! Потом сразу запишу все данные в лист замера."
                    )
                )
            )

            ProcessStage.STAGE_2 -> WordMiniDialogue(
                situationRu = "Обсуждение макета в отделе графики",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Grafiker",
                        speakerIndex = 0,
                        textDe = "Kannst du mal kurz auf die Druckdatei schauen? $verbPassenCap $nom so für die Produktion?",
                        textRu = "Можешь глянуть на файл для печати? «$ru» в таком виде подходит для производства?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 1,
                        textDe = "Warte mal — bei $dat sollten wir lieber noch einmal genau kontrollieren, bevor wir starten.",
                        textRu = "Подожди — с «$ru» лучше ещё раз всё точно проверить перед запуском."
                    ),
                    WordDialogueLine(
                        speakerDe = "Grafiker",
                        speakerIndex = 0,
                        textDe = "Guter Punkt! Ich passe $akk direkt an und speichere die neue Version fürs RIP.",
                        textRu = "Дельное замечание! Сейчас поправлю «$ru» и сохраню новую версию для RIP."
                    ),
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 1,
                        textDe = "Super, sobald die Datei im Ordner liegt, lasse ich einen kurzen Andruck laufen.",
                        textRu = "Отлично, как только файл будет в папке, запущу короткую цветопробу."
                    )
                )
            )

            ProcessStage.STAGE_3 -> WordMiniDialogue(
                situationRu = "Работа в печатном и плоттерном цеху",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 0,
                        textDe = "Für den neuen Auftrag brauchen wir gleich $akk$slangHintDe — ist alles vorbereitet?",
                        textRu = "Для нового заказа нам сейчас понадобится «$ru» — всё готово?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Ja, $nom $verbSein einsatzbereit. Soll ich vorher noch einen kurzen Test machen?",
                        textRu = "Да, «$ru» готов к работе. Сделать перед этим короткий тест?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Drucker",
                        speakerIndex = 0,
                        textDe = "Ja bitte! Bei $dat lohnt sich ein kurzer Check, damit wir kein Material verschwenden.",
                        textRu = "Да, пожалуйста! С «$ru» всегда стоит быстро проверить, чтобы не испортить материал."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Alles sauber eingestellt — der Durchlauf sieht perfekt aus!",
                        textRu = "Всё чётко настроено — прогон выглядит идеально!"
                    )
                )
            )

            ProcessStage.STAGE_4 -> WordMiniDialogue(
                situationRu = "Сборка конструкции в мастерской",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Wie weit bist du in der Werkstatt? Hast du $akk$slangHintDe schon geprüft?",
                        textRu = "Как продвигается работа в цеху? Ты уже проверил «$ru»?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Ja, $nom $verbLiegen hier auf der Werkbank und $verbPassen genau zu den Maßen aus dem Auftrag.",
                        textRu = "Да, «$ru» лежит здесь на верстаке и точно соответствует размерам из заказа."
                    ),
                    WordDialogueLine(
                        speakerDe = "Meister",
                        speakerIndex = 0,
                        textDe = "Klasse! Achte bei $dat besonders auf saubere Kanten und sicheren Halt.",
                        textRu = "Отлично! С «$ru» обрати особое внимание на чистые края и надёжную фиксацию."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Mache ich! In einer halben Stunde ist das Teil fertig für die Endkontrolle.",
                        textRu = "Сделаю! Через полчаса деталь будет готова к финальной проверке."
                    )
                )
            )

            ProcessStage.STAGE_5 -> WordMiniDialogue(
                situationRu = "В зале оклейки авто и витрин",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 0,
                        textDe = "Kannst du mir kurz helfen? Ich brauche für diese Bahn noch $akk$slangHintDe.",
                        textRu = "Поможешь на минутку? Мне для этой полосы ещё нужен «$ru»."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Klar, ich bringe dir $akk sofort rüber. Ist die Fläche schon komplett sauber?",
                        textRu = "Конечно, сейчас принесу «$ru». Поверхность уже полностью очищена?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Folierer",
                        speakerIndex = 0,
                        textDe = "Ja, alles entfettet. Mit $dat bekommen wir das Ergebnis absolut blasenfrei hin.",
                        textRu = "Да, всё обезжирено. С «$ru» мы сделаем результат абсолютно без пузырей."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kollege",
                        speakerIndex = 1,
                        textDe = "Sieht richtig sauber aus — der Kunde wird begeistert sein.",
                        textRu = "Выглядит очень аккуратно — клиент будет в восторге."
                    )
                )
            )

            ProcessStage.STAGE_6 -> WordMiniDialogue(
                situationRu = "На монтаже у фасада с напарником",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Bevor wir auf die Leiter gehen: $verbSeinCap $nom$slangHintDe sicher eingepackt und griffbereit?",
                        textRu = "Прежде чем лезть наверх: «$ru» надёжно упакован и под рукой?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Partner",
                        speakerIndex = 1,
                        textDe = "Ja, habe ich direkt hier. Sag Bescheid, wann ich dir $akk hochreichen soll.",
                        textRu = "Да, у меня прямо здесь. Скажи, когда подать тебе «$ru» наверх."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 0,
                        textDe = "Jetzt bitte — und pass bei $dat auf, dass nichts gegen die Fassade schlägt.",
                        textRu = "Давай сейчас — и будь аккуратен с «$ru», чтобы ничего не задело фасад."
                    ),
                    WordDialogueLine(
                        speakerDe = "Partner",
                        speakerIndex = 1,
                        textDe = "Sitzt bombenfest und genau im Wasser! Wir können die nächste Seite machen.",
                        textRu = "Держится намертво и ровно по уровню! Можно переходить к следующей стороне."
                    )
                )
            )

            ProcessStage.STAGE_7 -> WordMiniDialogue(
                situationRu = "Проверка качества и сдача объекта",
                lines = listOf(
                    WordDialogueLine(
                        speakerDe = "Kunde",
                        speakerIndex = 0,
                        textDe = "Entschuldigung, können wir kurz wegen $gen schauen? Ist das so normal?",
                        textRu = "Извините, можем быстро посмотреть насчёт «$ru»? Так и должно быть?"
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 1,
                        textDe = "Gute Frage — ich prüfe $akk sofort noch einmal ganz genau mit Ihnen zusammen.",
                        textRu = "Хороший вопрос — я прямо сейчас ещё раз внимательно проверю «$ru» вместе с вами."
                    ),
                    WordDialogueLine(
                        speakerDe = "Kunde",
                        speakerIndex = 0,
                        textDe = "Vielen Dank! Mir ist wichtig, dass $nom am Ende wirklich sauber $verbAussehen.",
                        textRu = "Большое спасибо! Мне важно, чтобы в итоге «$ru» выглядел действительно аккуратно."
                    ),
                    WordDialogueLine(
                        speakerDe = "Monteur",
                        speakerIndex = 1,
                        textDe = "Kein Problem, wir richten das perfekt her und halten alles im Protokoll fest.",
                        textRu = "Без проблем, всё сделаем идеально и зафиксируем в акте."
                    )
                )
            )
        }
    }

    private fun buildVerbDialogue(word: WordEntity, verb: String, ru: String): WordMiniDialogue {
        val partner = when (word.parsedStage) {
            ProcessStage.STAGE_2 -> "Grafiker"
            ProcessStage.STAGE_5 -> "Folierer"
            ProcessStage.STAGE_6 -> "Partner"
            else -> "Kollege"
        }
        val verbProfile = DeepWordAnalysisProvider.analyze(word).verbProfile
        val zuInfinitive = if (
            verbProfile?.prefixType == VerbPrefixType.SEPARABLE &&
            !verbProfile.prefixPart.isNullOrBlank()
        ) {
            val pref = verbProfile.prefixPart.trimEnd('-')
            if (verb.lowercase().startsWith(pref.lowercase())) {
                "${verb.substring(0, pref.length)}zu${verb.substring(pref.length)}"
            } else {
                "zu $verb"
            }
        } else {
            "zu $verb"
        }
        val perfectHint = if (word.grammarForm.isNotBlank()) " (${word.grammarForm})" else ""
        return WordMiniDialogue(
            situationRu = "Рабочий процесс: «${word.parsedStage.shortChipRu}»",
            lines = listOf(
                WordDialogueLine(
                    speakerDe = "Meister",
                    speakerIndex = 0,
                    textDe = "Kannst du das für den Kundenauftrag heute noch $verb?",
                    textRu = "Ты успеешь сегодня «$ru» для этого заказа клиента?"
                ),
                WordDialogueLine(
                    speakerDe = partner,
                    speakerIndex = 1,
                    textDe = "Ja, klar! Ich mache erst die Vorbereitung fertig und fange dann direkt an, das $zuInfinitive.",
                    textRu = "Да, конечно! Сначала закончу подготовку и сразу начну «$ru»."
                ),
                WordDialogueLine(
                    speakerDe = "Meister",
                    speakerIndex = 0,
                    textDe = "Super, gib mir bitte kurz Bescheid, sobald alles erledigt ist$perfectHint.",
                    textRu = "Отлично, дай мне знать, как только всё будет готово."
                ),
                WordDialogueLine(
                    speakerDe = partner,
                    speakerIndex = 1,
                    textDe = "Mach ich! Bis zur Pause sollte das sauber durch sein.",
                    textRu = "Договорились! К перерыву всё должно быть аккуратно сделано."
                )
            )
        )
    }
}
