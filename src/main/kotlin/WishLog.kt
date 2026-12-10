package com.michaelpfefferconsulting

fun Wish.toLogMessage(stage: String): String =
    "$stage | Kind: $childName | Geschenk: $wish | " +
        "Zeitpunkt: ${if (isLastMinute) "Last Minute" else "Rechtzeitig"}"