package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Subsystems.TurretController;

public class deadTurretTest extends LinearOpMode {
    TurretController turret;
    @Override
    public void runOpMode() throws InterruptedException {
        turret = new TurretController(hardwareMap);

        waitForStart();
        turret.setServo(0);

        while (opModeIsActive()) {
            turret.calibrateEncoder();
            telemetry.addData("ticks", turret.getEncoder());
            telemetry.addData("zero", turret.getZeroTicks());
            telemetry.addData("hall", turret.getHall());

        }
    }
}
