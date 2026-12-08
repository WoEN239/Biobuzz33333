package org.firstinspires.ftc.teamcode.opMode.TeleOp

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.modules.Robot
import org.firstinspires.ftc.teamcode.modules.flow.ConfigFlow
import org.firstinspires.ftc.teamcode.modules.gun.ConfigGun
import org.firstinspires.ftc.teamcode.modules.gun.shooter.ConfigFlywheel
import org.firstinspires.ftc.teamcode.modules.intake.ConfigIntake
import kotlin.math.abs
import kotlin.math.hypot

@TeleOp(name = "TeleOpBlue", group = "TeleOp")
class TeleOpBlue : LinearOpMode() {
    private lateinit var robot: Robot
    private var xFieldRobot: Double = 0.0
    private var yFieldRobot: Double = 0.0
    private var yawFieldRobot: Double = 0.0
    private var speedFlywheel: Double = 0.0
    private var dx: Double = 0.0
    private var dy: Double = 0.0
    private var runtime: ElapsedTime = ElapsedTime()

    override fun runOpMode() {
        telemetry = MultipleTelemetry(telemetry, FtcDashboard.getInstance().telemetry)
        robot = Robot(hardwareMap)
        robot.driveTrain.pinpoint.resetPosAndIMU()
        runtime.reset()
        waitForStart()
        while(opModeIsActive()) {
            update()

            if (xFieldRobot > 0) {
                dx = xFieldRobot - ConfigGun.xHiveBack
                dy = yFieldRobot - ConfigGun.yHiveBack
            } else {
                dx = xFieldRobot - ConfigGun.xHiveFront
                dy = yFieldRobot - ConfigGun.yHiveFront
            }
            val distance: Double = hypot(dy, dx)

            val (forward, horizontal) = robot.driveTrain.driveTrain.fieldToRobotPowers(gamepad1.left_stick_y.toDouble(), -gamepad1.left_stick_x.toDouble(), yawFieldRobot + 90) ?: doubleArrayOf(0.0, 0.0)
            val turnGamepad: Double = gamepad1.right_stick_x.toDouble()
            robot.driveTrain.driveTrain.fieldToRobotPowers(forward * abs(forward), horizontal * abs(horizontal), -turnGamepad * abs(turnGamepad))
            robot.gun.flywheel.setTargetTPS(ConfigFlywheel.targetTPS)
            robot.driveTrain.driveTrain.moveToDirection(forward, horizontal, -gamepad1.right_stick_x.toDouble())
//            robot.Gun().gunControl.aimToHive(dx, dy, yawFieldRobot)
//            robot.Gun().gunControl.setSpeedFromDistanceFar(distance)
            if (gamepad1.left_bumper) {
                robot.transfer.intakeMotor.setPower(-1.0)
                robot.transfer.flowMotor.setPower(ConfigFlow.power)
                robot.transfer.door.setPosition(ConfigFlow.closeDoor)
            }
            else if (gamepad1.right_bumper) {
                if ((runtime.seconds() / 1.5).toInt() % 2 == 0) {
                    robot.transfer.intakeMotor.setPower(-1.0)
                    robot.transfer.flowMotor.setPower(ConfigFlow.power)
                    robot.transfer.door.setPosition(ConfigFlow.openDoor)
                } else {
                    robot.transfer.intakeMotor.setPower(-1.0)
                    robot.transfer.flowMotor.setPower(0.0)
                    robot.transfer.door.setPosition(ConfigFlow.openDoor)
                }
            } else if (gamepad1.right_trigger > 0.01) {
                robot.transfer.intakeMotor.setPower(1.0)
                robot.transfer.flowMotor.setPower(-ConfigFlow.power)
            } else {
                robot.transfer.door.setPosition(ConfigFlow.closeDoor)
                robot.transfer.intakeMotor.setPower(0.0)
                robot.transfer.flowMotor.setPower(0.0)
            }
        }
    }

    private fun update() {
        robot.driveTrain.pinpoint.update()
        xFieldRobot = robot.driveTrain.pinpoint.position.getX(DistanceUnit.MM)
        yFieldRobot = robot.driveTrain.pinpoint.position.getY(DistanceUnit.MM)
        yawFieldRobot = robot.driveTrain.pinpoint.position.getHeading(AngleUnit.DEGREES)
        speedFlywheel = robot.gun.flywheel.getCurrentTPS()
        robot.gun.flywheel.update()
        telemetry.addData("x; ", xFieldRobot)
        telemetry.addData("y: ", yFieldRobot)
        telemetry.addData("yaw: ", yawFieldRobot)
        telemetry.addData("flywheelSpeed: ", speedFlywheel)
        telemetry.addData("amper", robot.gun.flywheelMotor.getCurrent(CurrentUnit.AMPS))
        telemetry.update()
    }
}