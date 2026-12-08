package org.firstinspires.ftc.teamcode.opMode

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.modules.Robot
import org.firstinspires.ftc.teamcode.modules.driveTrain.ConfigDriveTrain
import org.firstinspires.ftc.teamcode.modules.gun.ConfigGun

@TeleOp(name = "Boot")
class Boot: LinearOpMode() {
    private lateinit var robot: Robot
    override fun runOpMode() {
        robot = Robot(hardwareMap)
        telemetry = MultipleTelemetry(telemetry, FtcDashboard.getInstance().telemetry)
        robot.driveTrain.pinpoint.setOffsets(ConfigDriveTrain.xOffset, ConfigDriveTrain.yOffset,
            DistanceUnit.MM)
        waitForStart()
        while (opModeIsActive()) {
            if (gamepad1.dpad_right) {
                if (ConfigGun.alliance == ConfigGun.Alliance.RED) ConfigGun.alliance = ConfigGun.Alliance.BLUE
                else ConfigGun.alliance = ConfigGun.Alliance.RED
                sleep(100)
            }
            if (gamepad1.dpad_left) {
                telemetry.addData("State: ", "In progress")
                telemetry.addData("Alliance: ", ConfigGun.alliance)
                robot.driveTrain.pinpoint.resetPosAndIMU()
                robot.driveTrain.pinpoint.setPosX(0.0, DistanceUnit.CM)
                robot.driveTrain.pinpoint.setPosY(0.0, DistanceUnit.CM)
            } else {
                telemetry.addData("State: ", "Reset")
                telemetry.addData("Alliance: ", ConfigGun.alliance)
            }
            telemetry.update()
        }
    }
}