package com.littlebridge.turn.app

/*
 * Pure launch-payload helpers kept out of the [PendingGame] singleton so the
 * object stays small while callers keep the same `PendingGame.launch()` and
 * `PendingGame.activeChallenges()` API.
 */

/** All active modifiers, primary first, with no duplicates. */
fun PendingGame.activeChallenges(): List<Challenge> = (stackedChallenges + listOfNotNull(challenge)).distinct()

/** Immutable launch description for the current payload. */
fun PendingGame.launch(): GameLaunch =
    GameLaunch(
        level = level,
        runIdentity = runIdentity ?: RunIdentity.new(seedCode).also { runIdentity = it },
        rules = rules(),
        seedCode = seedCode,
        endlessDifficulty = endlessDifficulty,
        endlessSolvedThisRun = endlessSolvedThisRun,
    )
