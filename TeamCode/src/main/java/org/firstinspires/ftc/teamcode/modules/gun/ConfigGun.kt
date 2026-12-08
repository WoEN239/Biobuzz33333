package org.firstinspires.ftc.teamcode.modules.gun

import com.acmerobotics.dashboard.config.Config


@Config
object ConfigGun {
    enum class Alliance {
        RED, BLUE
    }
    @JvmField var alliance: Alliance = Alliance.RED
    @JvmField var minDistanceClose = 12.0
    @JvmField var maxDistanceClose = 50.0
    @JvmField var minDistanceFar = 100.0
    @JvmField var maxDistanceFar = 133.0
    @JvmField var xHiveBack = -7.0
    @JvmField var yHiveBack = -12.0
    @JvmField var xHiveFront = 7.0
    @JvmField var yHiveFront = -12.0

}