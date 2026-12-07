package com.noahbres.meepmeep.sample

import com.acmerobotics.roadrunner.Pose2d
import com.noahbres.meepmeep.MeepMeep
import com.noahbres.meepmeep.roadrunner.DefaultBotBuilder

/**
 * Starter sample: opens one MeepMeep window with a bot driving a square.
 *
 * Run with `./gradlew runSample`, optionally `./gradlew runSample --args="600"` to set the
 * initial window size in pixels. Drag the window edges to resize it. To tile several windows,
 * run the task from multiple terminals (each window is its own process).
 */
fun main(args: Array<String>) {
    // No size given: use MeepMeep's default window size
    val meepMeep = args.firstOrNull()?.toIntOrNull()?.let { MeepMeep(it) } ?: MeepMeep()

    val bot = DefaultBotBuilder(meepMeep)
        // maxVel, maxAccel, maxAngVel, maxAngAccel, track width
        .setConstraints(60.0, 60.0, Math.toRadians(180.0), Math.toRadians(180.0), 15.0)
        .build()

    bot.runAction(
        bot.drive.actionBuilder(Pose2d(0.0, 0.0, 0.0))
            .lineToX(30.0)
            .turn(Math.toRadians(90.0))
            .lineToY(30.0)
            .turn(Math.toRadians(90.0))
            .lineToX(0.0)
            .turn(Math.toRadians(90.0))
            .lineToY(0.0)
            .turn(Math.toRadians(90.0))
            .build()
    )

    meepMeep.setBackground(MeepMeep.Background.FIELD_BIOBUZZ_OFFICIAL)
        .setBackgroundAlpha(0.95f)
        .addEntity(bot)
        .start()
}
