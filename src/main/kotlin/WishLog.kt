package com.michaelpfefferconsulting

fun Wish.toLogMessage(stage: String): String =
    "🎄 $stage | Kind: $childName | Geschenk: $gift | Wunschzettel: $eventId | " +
        "Zeitpunkt: ${if (isLastMinute) "⏰ Last Minute" else "✨ Rechtzeitig"}"