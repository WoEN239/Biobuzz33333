package org.firstinspires.ftc.teamcode.modules.driveTrain

import com.acmerobotics.dashboard.config.Config

@Config
object ConfigDriveTrain {
    @JvmField var xOffset: Double = 20.0
    @JvmField var yOffset: Double = 90.0
    @JvmField var xMaxSpeed: Double = 1200.0
    @JvmField var yMaxSpeed: Double = 1200.0
    @JvmField var yawMaxSpeed: Double = 400.0
    @JvmField var pX = 0.0
    @JvmField var pY = 0.0
    @JvmField var pYaw = 0.0
    @JvmField var iX = 0.0
    @JvmField var iY = 0.0
    @JvmField var iYaw = 0.0
    @JvmField var dX = 0.0
    @JvmField var dY = 0.0
    @JvmField var dYaw = 0.0
}