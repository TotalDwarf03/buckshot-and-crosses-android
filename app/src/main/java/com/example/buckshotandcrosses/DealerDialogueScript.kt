package com.example.buckshotandcrosses

enum class DealerDialogueKey {
    BLANK,
    LIVE,
    EJECT,
    MISTAKE,
    SKIP,
    PLAYER_TURN,
    RESET,
    DEALER_WIN,
    PLAYER_WIN,
    GAME_LOSE,
    GAME_WIN,
}

private val dealerDialogue = mapOf(
    DealerDialogueKey.BLANK to listOf(
        "Blank shell!",
        "No luck this time.",
        "Oops, nothing there.",
    ),
    DealerDialogueKey.LIVE to listOf(
        "Should've checked the chamber.",
        "I would've shot that one.",
        "Better luck next time.",
    ),
    DealerDialogueKey.EJECT to listOf(
        "Wise choice.",
        "Good call.",
        "Lucky you.",
    ),
    DealerDialogueKey.MISTAKE to listOf(
        "Hmm, I thou-, never mind.",
        "Interesting...",
        "All part of my plan.",
    ),
    DealerDialogueKey.SKIP to listOf(
        "...kzzzt... can't... -th-... krrrzt...",
        "...is... ...ng ...n?...",
        "...",
        "...- - -...",
    ),
    DealerDialogueKey.PLAYER_TURN to listOf(
        "Your move.",
        "Make your choice.",
        "Your turn.",
        "Time to act.",
    ),
    DealerDialogueKey.RESET to listOf(
        "Looks like a stalemate.",
        "Back to square one.",
        "It's not over yet.",
    ),
    DealerDialogueKey.DEALER_WIN to listOf(
        "Ooh! That must've hurt.",
        "Careful now...",
        "I think you need a new strategy.",
        "I thought you were better than that.",
    ),
    DealerDialogueKey.PLAYER_WIN to listOf(
        "I thought you had it in you.",
        "Not bad...",
        "It'll take more than that to beat me.",
        "You got lucky this time.",
    ),
    DealerDialogueKey.GAME_LOSE to listOf(
        "No more chances for you.",
        "End of the road.",
        "Not good enough.",
    ),
    DealerDialogueKey.GAME_WIN to listOf(
        "I can't believe it!",
        "You did it!",
        "I underestimated you.",
        "I guess I was wrong.",
    ),
)

fun chooseRandomDialogue(key: DealerDialogueKey): String {
    val options = dealerDialogue.getValue(key)
    return options.random()
}
