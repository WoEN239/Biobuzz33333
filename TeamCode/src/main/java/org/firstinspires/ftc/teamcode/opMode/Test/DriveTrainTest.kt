package org.firstinspires.ftc.teamcode.opMode.Test

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.acmerobotics.roadrunner.Vector2d
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.modules.Robot
import org.firstinspires.ftc.teamcode.modules.flow.ConfigFlow
import org.firstinspires.ftc.teamcode.modules.gun.ConfigGun
import kotlin.math.abs
import kotlin.math.hypot

@TeleOp(name = "TeleOp")
class DriveTrainTest: LinearOpMode() {
    private lateinit var robot: Robot

    override fun runOpMode() {
        robot = Robot(hardwareMap)
        telemetry = MultipleTelemetry(telemetry, FtcDashboard.getInstance().telemetry)
        waitForStart()
        while (opModeIsActive()) {
            val xFieldRobot: Double = robot.driveTrain.pinpoint.getPosX(DistanceUnit.CM)
            val yFieldRobot: Double = robot.driveTrain.pinpoint.getPosY(DistanceUnit.CM)
            val yawFieldRobot: Double = robot.driveTrain.pinpoint.getHeading(AngleUnit.DEGREES)

            val (forward, horizontal) = robot.driveTrain.driveTrain.fieldToRobotPowers(
                gamepad1.left_stick_y.toDouble(),
                -gamepad1.left_stick_x.toDouble(),
                yawFieldRobot + 90
            ) ?: doubleArrayOf(0.0, 0.0)
            val turnGamepad: Double = gamepad1.right_stick_x.toDouble()

            robot.driveTrain.driveTrain.fieldToRobotPowers(
                forward * abs(forward),
                horizontal * abs(horizontal),
                -turnGamepad * abs(turnGamepad)
            )
            robot.driveTrain.driveTrain.setTargetSpeedFromDirection(
                forward,
                horizontal,
                -gamepad1.right_stick_x.toDouble()
            )
        }
    }
}