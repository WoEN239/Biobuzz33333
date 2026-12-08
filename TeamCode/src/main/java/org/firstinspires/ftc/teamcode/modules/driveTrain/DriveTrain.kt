package org.firstinspires.ftc.teamcode.modules.driveTrain

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit
import org.firstinspires.ftc.teamcode.hardware.motor.interfaces.Motor
import org.firstinspires.ftc.teamcode.util.pid.PIDCoefficients
import org.firstinspires.ftc.teamcode.util.pid.PIDRegulator
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class DriveTrain(private val leftFront: Motor, private val rightFront: Motor,
                 private val leftBack: Motor, private val rightBack: Motor,
                 private val pinpoint: GoBildaPinpointDriver) {
    fun fieldCentricToRobotCentric(powerYField: Double, powerXField: Double, yawDeg: Double): DoubleArray {
        val yawRad = Math.toRadians(yawDeg)
        val powerXRobot: Double = powerXField * cos(yawRad) - powerYField * sin(yawRad)
        val powerYRobot: Double = powerXField * sin(yawRad) + powerYField * cos(yawRad)
        return doubleArrayOf(powerXRobot, powerYRobot)
    }

    fun fieldToRobotPowers(powerXField: Double, powerYField: Double, yawDeg: Double): DoubleArray? {
        val yawRad = Math.toRadians(yawDeg)
        val powerXRobot = powerXField * cos(yawRad) - powerYField * sin(yawRad)
        val powerYRobot = powerXField * sin(yawRad) + powerYField * cos(yawRad)
        return doubleArrayOf(powerXRobot, powerYRobot)
    }

    fun moveToPosition(x: Double, y: Double, yaw: Double): Boolean {
        val xRobot = pinpoint.position.getX(DistanceUnit.CM)
        val yRobot = pinpoint.position.getY(DistanceUnit.CM)
        val yawRobot = pinpoint.position.getHeading(AngleUnit.DEGREES)
        val pidX = PIDRegulator(PIDCoefficients(ConfigDriveTrain.pX, ConfigDriveTrain.iX,
            ConfigDriveTrain.dX))
        val pidY = PIDRegulator(PIDCoefficients(ConfigDriveTrain.pY, ConfigDriveTrain.iY,
            ConfigDriveTrain.dY))
        val pidYaw = PIDRegulator(PIDCoefficients(ConfigDriveTrain.pYaw, ConfigDriveTrain.iYaw,
            ConfigDriveTrain.dYaw))
        var xErr: Double = xRobot - x
        var yErr: Double = yRobot - y
        val errVector: DoubleArray = rotateVector(xErr, yErr, -yawRobot)
        xErr = errVector[0]
        yErr = errVector[1]
        val xSpd: Double = pidX.getPID(xErr)
        val ySpd: Double = pidY.getPID(yErr)
        val yawSpd: Double = pidYaw.getPID(getShortestPathToAngle(yawRobot, yaw))

        if (abs(pinpoint.position.getX(DistanceUnit.CM) - x) < 6 && abs(
                pinpoint.position.getY(DistanceUnit.CM) - y
            ) < 6 && abs(pinpoint.position.getHeading(AngleUnit.DEGREES) - yaw) < 2
        ) {
            moveToDirection(0.0, 0.0, 0.0)
            return false
        }
        return moveToDirection(xSpd, ySpd, yawSpd)
    }

    fun rotateVector(x: Double, y: Double, rot: Double): DoubleArray {
        val cos = cos(rot * 0.0174532925199432957692369076848861271344287188854)
        val sin = sin(rot * 0.0174532925199432957692369076848861271344287188854)
        return doubleArrayOf(cos * x - sin * y, cos * y + sin * x)
    }

    fun normalizeAngle(angle: Double): Double {
        var angle = angle
        while (angle > 180) angle -= 360.0
        while (angle < -180) angle += 360.0
        return angle
    }

    fun getShortestPathToAngle(currentAngle: Double, targetAngle: Double): Double {
        val difference = targetAngle - currentAngle
        return normalizeAngle(difference)
    }

    fun setTargetSpeedFromDirection(forward: Double, horizontal: Double, heading: Double) {
        val forwardSpeed = forward * ConfigDriveTrain.xMaxSpeed
        val horizontalSpeed = horizontal * ConfigDriveTrain.yMaxSpeed
        val turnSpeed = heading * ConfigDriveTrain.yawMaxSpeed
        val forwardCurrentSpeed = pinpoint.getVelX(DistanceUnit.CM)
        val horizontalCurrentSpeed = pinpoint.getVelY(DistanceUnit.CM)
        val yawCurrentSpeed = pinpoint.getHeadingVelocity(UnnormalizedAngleUnit.DEGREES)
        val pidX = PIDRegulator(PIDCoefficients(ConfigDriveTrain.pX, ConfigDriveTrain.iX,
            ConfigDriveTrain.dX))
        val pidY = PIDRegulator(PIDCoefficients(ConfigDriveTrain.pY, ConfigDriveTrain.iY,
            ConfigDriveTrain.dY))
        val pidYaw = PIDRegulator(PIDCoefficients(ConfigDriveTrain.pYaw, ConfigDriveTrain.iYaw,
            ConfigDriveTrain.dYaw))
        moveToDirection(pidX.getPID(forwardCurrentSpeed, forwardSpeed),
            pidY.getPID(horizontalCurrentSpeed, horizontalSpeed),
            pidYaw.getPID(yawCurrentSpeed, turnSpeed))
    }

    fun moveToDirection(forward: Double, horizontal: Double, heading: Double): Boolean {
        var fl = forward + horizontal + heading
        var fr = forward - horizontal - heading
        var bl = forward - horizontal + heading
        var br = forward + horizontal - heading
        val maxPower: Double = max(
            max(abs(fl), abs(bl)),
            max(abs(br), abs(fr)))
        if (maxPower > 1.0) {
            fl /= maxPower
            fr /= maxPower
            bl /= maxPower
            br /= maxPower
        }
        leftFront.setPower(fl)
        rightFront.setPower(fr)
        leftBack.setPower(bl)
        rightBack.setPower(br)
        return true
    }

}