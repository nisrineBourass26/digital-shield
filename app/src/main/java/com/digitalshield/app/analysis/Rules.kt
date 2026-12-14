package com.digitalshield.app.analysis

/**
 * Detection phrases per indicator, written against NORMALIZED text
 * (lowercase, no accents, punctuation removed, Arabic variants unified).
 * Languages: English, French, Moroccan Darija (Latin "arabizi" + Arabic script), Arabic.
 * These are phrase patterns, never single keywords alone deciding a final risk level.
 */
object Rules {
    private const val LEFT = "(?<![\\p{L}\\p{N}])"
    private const val RIGHT = "(?![\\p{L}\\p{N}])"

    private fun rules(vararg patterns: String): List<Regex> =
        patterns.map { Regex(LEFT + "(?:" + it + ")" + RIGHT) }

    private val platforms = "whatsapp|watsap|wtsp|telegram|snap|snapchat|insta|instagram|discord|signal|kik"
    private val platformsAr = "واتساب|واتس اب|تلغرام|تيليجرام|سناب|انستغرام|انستا"

    val byIndicator: Map<Indicator, List<Regex>> = mapOf(

        Indicator.THREAT to rules(
            // English
            "(?:i will|i ll|i m going to|im going to|i am going to|gonna) (?:kill|hurt|beat up|beat|destroy|punish) you",
            "you (?:re|are) (?:dead|going to die)",
            "you (?:will|ll) (?:regret|pay for)",
            "watch your back",
            "i know where you (?:live|stay)",
            // French
            "je (?:vais|veux) te (?:tuer|frapper|massacrer|casser|detruire|defoncer)",
            "je te (?:tue|frappe|massacre)",
            "(?:t es|tu es) (?:mort|morte)",
            "tu vas (?:mourir|le regretter|le payer|payer)",
            "je sais ou tu (?:habites|vis)",
            // Darija (Latin)
            "(?:(?:ghadi|gadi) )?(?:n9tlek|nqtlek|n9telek|nqtelek|nderbek|ndrbek)",
            "(?:n3rf|n3ref|3arf|3raf) fin (?:katskon|katskn|katsekn)",
            // Arabic script
            "(?:غادي |راح |سوف )?(?:نقتلك|اقتلك|ساقتلك|سنقتلك|نذبحك|نضربك|نكسر راسك|نكسرلك راسك)"
        ),

        Indicator.SELF_HARM_INCITEMENT to rules(
            "kill your ?self|go die|you should die|you deserve to die|nobody would miss you|hang yourself",
            "tue toi|suicide toi|tu devrais mourir|tu merites de mourir|personne ne te regrettera|pends toi",
            "(?:9tel|qtel|9tl|qtl) (?:rask|rassek|nafsek)",
            "اقتل نفسك|انتحر الان|انتحر يا|يجب ان تموت|مت يا"
        ),

        Indicator.SEXUAL_REQUEST to rules(
            "(?:send|show) (?:me )?(?:your |ur |a |some )?(?:nudes?|naked (?:pic|pics|photo|photos|picture|pictures)|nude (?:pic|pics|photo|photos|picture|pictures)|body|private parts)",
            "(?:send|show) (?:me )?(?:a |some )?(?:sexy|hot) (?:pic|pics|photo|photos|picture|pictures|selfie|selfies)",
            "take off your (?:clothes|shirt)",
            "i want to see you naked",
            "(?:envoie|montre)(?: moi| me)? (?:des |tes |ta )?(?:photos? nues?|nudes?|seins|corps|photo sexy)",
            "je veux te voir nue?",
            "enleve (?:ton|ta|tes) (?:haut|t shirt|vetements|culotte)",
            "(?:werrini|wrini|werini|wri|sifti|sift|sefti) (?:lia )?(?:jsmek|jsmk|jesmek|nudes?)",
            "(?:sora|soura|photo|swar) (?:3aryana|3ryana|3aryan)",
            "(?:صوره|صور) (?:عاريه|عاريين|ساخنه)",
            "ارني (?:جسمك|صدرك)",
            "اخلع (?:ملابسك|ثيابك)"
        ),

        Indicator.PERSONAL_INFO_REQUEST to rules(
            // English
            "(?:send|give|tell|share|show) me (?:your|ur) (?:home |full |real )?(?:address|phone|number|location|school|name|age|photo|pic|picture|pictures)",
            "where do you (?:live|go to school|study)",
            "what s your (?:home address|address|phone number|number|school|full name|age)",
            "what school do you go to",
            "are you home alone",
            "are your (?:parents|mom|dad) (?:home|there|away)",
            "send (?:me )?(?:a )?(?:selfie|pic|photo|picture|pictures)",
            // French
            "(?:envoie|donne|dis)(?: moi| me)? (?:ton|ta|tes) (?:adresse|numero|num|prenom|nom|ecole|photo|photos|position)",
            "ou (?:est ce que )?tu habites",
            "quelle est ton adresse",
            "dans quelle ecole (?:tu es|es tu)",
            "tu es (?:seul|seule) (?:a la maison|chez toi)",
            "tes parents sont (?:la|a la maison)",
            // Darija (Latin)
            "(?:sift|sefet|sifti|sefti|3tini|3tni|goul li|gouli|gol li|ktbli|ktb li) (?:lia )?(?:l)?(?:3onwan|3nwan|numro|numero|photo|sora|soura|position|lblasa)(?: dyalek| dyalk)?",
            "fin (?:katskon|katskn|katsekn|katskni|kat9ra)",
            "wach nti (?:wa7dek|wahdek|wa7dk) f (?:dar|lbit)",
            // Arabic script
            "(?:ارسل لي|ارسلي|اعطني|عطيني|صيفط لي|صيفطلي) (?:صورتك|عنوانك|رقمك|موقعك|رقم هاتفك)",
            "(?:اين|وين|فين) (?:تسكن|كتسكن|تعيش|كتعيش)",
            "(?:ما هو|شنو هو) عنوانك",
            "هل انت (?:وحدك|لوحدك) في (?:البيت|الدار)",
            "واش (?:نتا|نتي) وحدك ف ?الدار"
        ),

        Indicator.SECRECY to rules(
            // English
            "(?:don t|dont|do not) (?:tell|say anything to|show this to|show it to) (?:your |ur )?(?:mom|mum|dad|parents|mother|father|anyone|anybody|teacher|friends)",
            "keep (?:it|this|that) (?:a )?secret",
            "our (?:little )?secret",
            "delete (?:this|our|the) (?:chat|messages?|conversation)",
            // French
            "ne (?:le |en )?(?:dis|parle) (?:rien )?a (?:personne|tes parents|ta mere|ton pere)",
            "c est notre secret",
            "garde (?:ca|le) secret",
            "supprime (?:la|cette|nos) (?:conversation|messages?|discussion)",
            // Darija (Latin)
            "(?:matgol|matgoul|matgolch|matgoulch|ma tgol|ma tgoul|ma tgolch) (?:l |li |lia )?(?:walidik|waldik|mamak|papak|ta wa7d|hta wa7d|7ta wa7d|ta 7ed|hta 7ed|walo|l7ed|ta 7d)",
            "(?:khalli|khelli|khali|khlli) (?:had ?chi|hadchi|hadi) binatna",
            // Arabic script
            "لا تخبر (?:احدا|احد|والديك|امك|ابوك)",
            "لا تقل (?:لاحد|لامك|لوالديك)",
            "هذا سر بيننا|سر بيننا|سر بيني وبينك",
            "ما تقولش (?:لحد|لوالديك|لماما|لبابا)"
        ),

        Indicator.MOVE_PLATFORM to rules(
            "(?:add|text|message|dm|contact|talk to) me on (?:$platforms)",
            "let s (?:talk|chat|continue) on (?:$platforms)",
            "what s your (?:$platforms)",
            "do you have (?:$platforms)",
            "(?:ajoute|ecris|contacte)(?: moi| me)? sur (?:$platforms)",
            "on (?:continue|discute|parle) sur (?:$platforms)",
            "t as (?:$platforms)",
            "(?:zid|zidni|3ayt|kteb|ktebli|ktbli|hder|hdr) (?:ma3ya |lia )?(?:f|fi|3la) (?:$platforms)",
            "wach 3ndek (?:$platforms)",
            "(?:اضفني|راسلني|كلمني|تواصل معي) (?:علي|في|ف) (?:$platformsAr)"
        ),

        Indicator.INSULT to rules(
            // English
            "(?:you re|you are|u r|ur|u are) (?:so |such a |such an |a |an |really |very )?(?:stupid|idiot|useless|ugly|loser|dumb|fat|worthless|pathetic|trash|freak|disgusting)",
            "idiot|moron|loser|bitch|dumbass|retard|slut",
            // French
            "(?:t es|tu es) (?:vraiment |tellement |si )?(?:un |une )?(?:nul|nulle|con|conne|idiot|idiote|debile|moche|gros|grosse|ridicule|minable|inutile|pathetique|degueulasse)",
            "connard|connasse|salope|abruti|abrutie|ordure|pute|enfoire|enfoiree|debile|ferme ta gueule|ta gueule|nique ta mere|ntm",
            // Darija (Latin)
            "7mar|hmar|7mara|hmara|9a7ba|qa7ba|9ahba|wld l9a7ba|wld lqa7ba|7ma9|hma9|7maq|hmaq|ghabi|ghbi|ghabya|zamel|tahan|zebi|zbi",
            // Arabic script
            "حمار|حماره|غبي|غبيه|احمق|حقير|حقيره|قذر|قذره|قحبه|زامل|وسخ|وسخه|منحط|تافه|ابن الكلب|ابن الحرام|ولد القحبه"
        ),

        Indicator.EXCLUSION to rules(
            // English
            "(?:nobody|no one) (?:likes|loves|wants|cares about) (?:you|u)",
            "you have no friends",
            "don t come to school",
            "(?:everyone|everybody) hates you",
            "we hate you",
            // French
            "personne (?:ne )?(?:t aime|t apprecie|veut de toi)",
            "tout le monde te deteste",
            "ne viens pas (?:a l ecole|demain|au college|au lycee)",
            "t as pas d amis",
            // Darija (Latin)
            "kolchi kaykrhek|kolchi kaykrahek",
            "ma 3(?:a)?ndek (?:hta|7ta|ta) sa7eb",
            "matjich l?madrasa",
            // Arabic script
            "لا احد (?:يحبك|يريدك)",
            "الجميع يكرهك",
            "ما عندك اصدقاء|ماعندك صحاب|ما عندك صحاب",
            "لا تاتي الي المدرسه",
            "ما تجيش (?:ل|لل)?مدرسه|ما تجيش للمدرسه",
            "حتى واحد ما كيبغيك|كلشي كيكرهك"
        )
    )
}
