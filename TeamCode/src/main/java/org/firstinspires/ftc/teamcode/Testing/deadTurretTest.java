package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.TurretController;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.List;

@TeleOp
@Configurable
public class deadTurretTest extends LinearOpMode {
    boolean calibrated = true;


    @Override
    public void runOpMode() throws InterruptedException {
        TurretController turret = new TurretController(hardwareMap);
        TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();

        Follower follower = Constants.create(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {

            //turret.calibrateEncoder();


            //turret.setServo(gamepad1.a ? 1 : 0);

            if (gamepad1.b) {
                turret.runMotors(800, 0);
            } else {
                turret.runMotors(0, 0);
            }

            if (gamepad1.a) {
                calibrated = false;
            }

            if (!calibrated) {
                if (turret.calibrationRoutine()) {
                    calibrated = true;

                    turret.setBotPose(new Pose(0, 0, 0));

                    turret.aimToPose(new Pose(16, 0));
                }
            } else {
                turret.turretToAngle(Math.PI);
            }

            panels.addData("last servo value", turret.turretServoLastValue());
            panels.addData("targetTicks", turret.targetTicks());
            panels.addData("encoder", turret.getEncoder());
            panels.update();
        }
    }
}
