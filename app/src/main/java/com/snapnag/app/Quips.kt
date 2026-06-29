package com.snapnag.app

/**
 * 30 cheeky one-liners shown as an in-app acknowledgement bubble after a snap is
 * handed off. These are NOT sent to anyone — they're just for the sender's giggle.
 */
object Quips {
    val lines = listOf(
        "📸 Snapped! The evidence has left the building.",
        "Consider them officially nagged. You're welcome.",
        "Photo deployed. Resistance is futile. 🫡",
        "One picture > a thousand reminders.",
        "Delegation complete. Go put your feet up. 🦶",
        "The chore fairy has been summoned.",
        "Boom. That's a paddlin'... err, a reminder.",
        "Sent with love and zero patience. ❤️",
        "Your nagging budget for today: saved.",
        "Picture worth 1000 'I told you so's.",
        "Mission accomplished, Commander. 🫡",
        "The ball is now in their court. 🎾",
        "Visual proof has entered the chat.",
        "Snap delivered faster than they'll do it.",
        "Reminder sent. Excuses invalidated.",
        "You snapped, they'll (eventually) act.",
        "Another day, another chore outsourced. 🧹",
        "The photo speaks louder than your sighs.",
        "Filed under: Not My Problem Anymore. 🗂️",
        "Captured and catapulted. 🏰",
        "That's a spicy little reminder. 🌶️",
        "Done and dusted (the sending part, anyway).",
        "Your future self thanks you. 🙏",
        "Evidence locked. Case closed. 🔒",
        "Sent! Now we wait... and wait... 🕰️",
        "Pixels of persuasion, delivered. ✨",
        "The gentle art of pointing, perfected.",
        "Off it goes — no words, all impact. 💥",
        "Nagging, but make it aesthetic. 💅",
        "Snapped it. Now it's a 'them' problem. 😎"
    )

    fun random(): String = lines.random()
}
