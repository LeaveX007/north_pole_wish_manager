package com.michaelpfefferconsulting

fun Wish.toLogMessage(stage: String): String =
    "🎄 $stage | Kind: $childName | Geschenk: $gift | " +
        "Zeitpunkt: ${if (isLastMinute) "⏰ Last Minute" else "✨ Rechtzeitig"}"