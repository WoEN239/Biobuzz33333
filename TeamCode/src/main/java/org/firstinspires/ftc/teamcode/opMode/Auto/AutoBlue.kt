package org.firstinspires.ftc.teamcode.opMode.Auto

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.modules.Robot

@Autonomous(name = "AutoBlue", group = "Auto")
class AutoBlue: LinearOpMode() {
    val runtime = ElapsedTime()
    override fun runOpMode() {
        var robot: Robot = Robot(hardwareMap)
        robot.driveTrain.pinpoint.setPosX(0.0, DistanceUnit.MM)
        robot.driveTrain.pinpoint.setPosY(0.0, DistanceUnit.MM)
        robot.driveTrain.pinpoint.setHeading(0.0, AngleUnit.DEGREES)
        waitForStart()
        runtime.reset()
        while (runtime.milliseconds() < 1200) {
            robot.driveTrain.driveTrain.moveToDirection(-0.2, 0.0, 0.0)
        }
        robot.driveTrain.driveTrain.moveToDirection(0.0, 0.0, 0.0)

    }
}