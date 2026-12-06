package com.michaelpfefferconsulting

fun GiftWish.toLogMessage(stage: String): String =
    "🎄 $stage | Kind: $childName | Geschenk: $gift | Wunschzettel: ${eventId ?: "unbekannt"} | " +
        "Zeitpunkt: ${if (isLastMinute) "⏰ Last Minute" else "✨ Rechtzeitig"}"