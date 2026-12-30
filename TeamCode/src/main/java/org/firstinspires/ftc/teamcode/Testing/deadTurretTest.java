package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.TurretController;

import java.util.List;

@TeleOp
public class deadTurretTest extends LinearOpMode {
    TurretController turret;

    private List<LynxModule> allHubs;

    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();
    boolean calibrated = true;


    @Override
    public void runOpMode() throws InterruptedException {
        turret = new TurretController(hardwareMap);

        allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        waitForStart();
        turret.setServo(0);

        while (opModeIsActive()) {
            for (LynxModule hub : allHubs) {
                hub.clearBulkCache();
            }

            //turret.calibrateEncoder();


            //turret.setServo(gamepad1.a ? 1 : 0);

            if (gamepad1.b) {
                turret.runMotors(800, 0);
            } else {
                turret.runMotors(0, 0);
            }

            telemetry.addData("ticks", turret.getEncoder());
            telemetry.addData("zero", turret.getZeroTicks());
            telemetry.addData("hall", turret.getHall());

            if (gamepad1.a) {
                calibrated = false;
            }

            if (!calibrated) {
                if (turret.calibrationRoutine()) {
                    calibrated = true;

                    turret.setServo(0);
                }
            }
            if (gamepad1.b) {
                turret.turretToAngle(0);
            }

            panels.addData("ticks", turret.getEncoder());
            panels.addData("zero", turret.getZeroTicks());
            panels.addData("hall", turret.getHall());
            panels.addData("gamepad1.a", gamepad1.a);

            panels.update();
            telemetry.update();
        }
    }
}
