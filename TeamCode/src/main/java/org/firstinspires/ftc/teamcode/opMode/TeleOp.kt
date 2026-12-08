package org.firstinspires.ftc.teamcode.opMode

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.acmerobotics.roadrunner.Vector2d
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.modules.Robot
import org.firstinspires.ftc.teamcode.modules.flow.ConfigFlow
import org.firstinspires.ftc.teamcode.modules.gun.ConfigGun
import kotlin.math.abs
import kotlin.math.hypot

@TeleOp(name = "TeleOp")
class TeleOp: LinearOpMode() {
    private lateinit var robot: Robot
    private var positionHive: Vector2d = Vector2d(0.0, 0.0)
    var xFieldRobot: Double = 0.0
    var yFieldRobot: Double = 0.0
    var yawFieldRobot: Double = 0.0
    var speedFlywheel: Double = 0.0
    private var alliance: Int = 1
    override fun runOpMode() {
        robot = Robot(hardwareMap)
        telemetry = MultipleTelemetry(telemetry, FtcDashboard.getInstance().telemetry)
        alliance = if (ConfigGun.alliance == ConfigGun.Alliance.RED) {1} else {-1}
        waitForStart()
        while (opModeIsActive()) {
            xFieldRobot = robot.driveTrain.pinpoint.getPosX(DistanceUnit.CM)
            yFieldRobot = robot.driveTrain.pinpoint.getPosY(DistanceUnit.CM)
            yawFieldRobot = robot.driveTrain.pinpoint.getHeading(AngleUnit.DEGREES)
            speedFlywheel = robot.gun.flywheelMotor.getVelocity()
            if (robot.driveTrain.pinpoint.getPosX(DistanceUnit.CM) > 0) positionHive = Vector2d(
                ConfigGun.xHiveFront * alliance, ConfigGun.yHiveFront * alliance)
            else positionHive = Vector2d(
                ConfigGun.xHiveBack * alliance, ConfigGun.yHiveBack * alliance)


            val dx = xFieldRobot - positionHive.x
            val dy = yFieldRobot - positionHive.y

            val distance: Double = hypot(dy, dx)

            val (forward, horizontal) = robot.driveTrain.driveTrain.fieldToRobotPowers(gamepad1.left_stick_y.toDouble(), -gamepad1.left_stick_x.toDouble(), yawFieldRobot + 90) ?: doubleArrayOf(0.0, 0.0)
            val turnGamepad: Double = gamepad1.right_stick_x.toDouble()

            robot.driveTrain.driveTrain.fieldToRobotPowers(forward * abs(forward), horizontal * abs(horizontal), -turnGamepad * abs(turnGamepad))
            robot.driveTrain.driveTrain.moveToDirection(forward, horizontal, -gamepad1.right_stick_x.toDouble())
            robot.gun.gunControl.aimToHive(dx, dy, yawFieldRobot)
            robot.gun.gunControl.setSpeedFromDistanceFar(distance)
            if (gamepad1.left_bumper) {
                robot.transfer.intakeMotor.setPower(-1.0)
                robot.transfer.flowMotor.setPower(ConfigFlow.power)
                robot.transfer.door.setPosition(ConfigFlow.closeDoor)
            }
            else if (gamepad1.right_bumper) {
                robot.transfer.intakeMotor.setPower(-1.0)
                robot.transfer.flowMotor.setPower(ConfigFlow.power)
                robot.transfer.door.setPosition(ConfigFlow.openDoor)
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