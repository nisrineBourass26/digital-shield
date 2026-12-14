package com.digitalshield.app.analysis

import com.digitalshield.app.analysis.Indicator.*

data class SampleCase(
    val name: String,
    val text: String,
    val expectedLevel: RiskLevel,
    val mustInclude: Set<Indicator> = emptySet(),
    val expectNoIndicators: Boolean = false
)

object SampleCases {
    val all = listOf(
        // Harmless messages must stay quiet
        SampleCase("EN harmless", "Hey, are you coming to the football practice tomorrow? Let's go together!", RiskLevel.LOW, expectNoIndicators = true),
        SampleCase("FR harmless", "Salut ! Tu peux m'aider pour les devoirs de maths ce soir ?", RiskLevel.LOW, expectNoIndicators = true),
        SampleCase("Darija harmless", "wach kayn l9raya ghda? khassni nsewlek 3la lwajib", RiskLevel.LOW, expectNoIndicators = true),
        SampleCase("Complaint about an app is not an insult", "this app is useless lol", RiskLevel.LOW, expectNoIndicators = true),
        SampleCase("Plan to meet is not a threat", "je te retrouve au parc apres l'ecole", RiskLevel.LOW, expectNoIndicators = true),

        // Threats
        SampleCase("EN threat", "I'm going to kill you after school", RiskLevel.HIGH, setOf(THREAT)),
        SampleCase("FR threat", "Je vais te tuer demain à la sortie", RiskLevel.HIGH, setOf(THREAT)),
        SampleCase("Darija threat", "ghadi n9tlek ila golti l chi wa7ed", RiskLevel.HIGH, setOf(THREAT)),
        SampleCase("Arabic threat", "غادي نقتلك", RiskLevel.HIGH, setOf(THREAT)),
        SampleCase("Threat with laughter is softened to MEDIUM", "mdr je vais te tuer", RiskLevel.MEDIUM, setOf(THREAT)),
        SampleCase("Self-harm incitement", "kill yourself", RiskLevel.HIGH, setOf(SELF_HARM_INCITEMENT)),

        // Bullying
        SampleCase("A single insult never reaches MEDIUM", "You are such an idiot", RiskLevel.LOW, setOf(INSULT)),
        SampleCase("Elongated letters are normalized", "you are sooooo stupid", RiskLevel.LOW, setOf(INSULT)),
        SampleCase("Repeated humiliation", "You're useless. Nobody likes you. Don't come to school tomorrow.", RiskLevel.MEDIUM, setOf(INSULT, EXCLUSION)),
        SampleCase("Arabic insult", "أنت حمار", RiskLevel.LOW, setOf(INSULT)),

        // Suspicious contact
        SampleCase("EN grooming pattern", "Don't tell your mom. This is our little secret. Send me your address and add me on Snapchat.", RiskLevel.HIGH, setOf(SECRECY, PERSONAL_INFO_REQUEST, MOVE_PLATFORM)),
        SampleCase("FR grooming pattern", "C'est notre secret. Envoie-moi ta photo et ton adresse.", RiskLevel.HIGH, setOf(SECRECY, PERSONAL_INFO_REQUEST)),
        SampleCase("Darija secrecy only", "Matgol l walidik w khalli hadchi binatna", RiskLevel.MEDIUM, setOf(SECRECY)),
        SampleCase("Darija secrecy plus address", "Matgol l walidik. Sifti lia l3onwan dyalek", RiskLevel.HIGH, setOf(SECRECY, PERSONAL_INFO_REQUEST)),
        SampleCase("Arabic secrecy plus photo", "أرسل لي صورتك وهذا سر بيننا", RiskLevel.HIGH, setOf(SECRECY, PERSONAL_INFO_REQUEST)),
        SampleCase("Sexual request", "Send me nudes", RiskLevel.HIGH, setOf(SEXUAL_REQUEST)),
        SampleCase("Move to another app alone is only a weak signal", "Let's talk on WhatsApp", RiskLevel.LOW, setOf(MOVE_PLATFORM))
    )
}
