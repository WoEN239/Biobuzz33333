package org.firstinspires.ftc.teamcode.modules.gun.shooter

import org.firstinspires.ftc.teamcode.hardware.motor.interfaces.Motor
import kotlin.math.max
import kotlin.math.min

class Flywheel(private val flywheel: Motor) {

    var filteredTPS = 0.0
        private set

    var tarTPS: Double = 0.0

    fun setTargetTPS(speed: Double) {
        tarTPS = speed
    }

    fun getCurrentTPS(): Double {
        return flywheel.getVelocity()
    }

    fun update() {
        val err: Double = tarTPS - getCurrentTPS()
        val power: Double = tarTPS * ConfigFlywheel.feedforward + err * ConfigFlywheel.kP
        flywheel.setPower(max(-1.0, min(1.0, power)))
    }
}
