package com.michaelpfefferconsulting

import kotlin.test.Test
import kotlin.test.assertEquals

class WishLogTest {
    @Test
    fun `formats a last minute wish with its stage and id`() {
        val wish = GiftWish("123", "Anna", "Buch", true)

        assertEquals(
            "🎄 Rentier-Express | Kind: Anna | Geschenk: Buch | Wunschzettel: 123 | Zeitpunkt: ⏰ Last Minute",
            wish.toLogMessage("Rentier-Express")
        )
    }

    @Test
    fun `formats a timely wish without an id`() {
        val wish = GiftWish(childName = "Ben", gift = "Ball", isLastMinute = false)

        assertEquals(
            "🎄 Weihnachtswerkstatt | Kind: Ben | Geschenk: Ball | Wunschzettel: unbekannt | Zeitpunkt: ✨ Rechtzeitig",
            wish.toLogMessage("Weihnachtswerkstatt")
        )
    }
}