package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.TurretController;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
@Configurable
public class turretSpinTest extends LinearOpMode {
    public static double speed = 0;
    public static double predictTime = 0;

    @Override
    public void runOpMode() throws InterruptedException {
        TurretController turret = new TurretController(hardwareMap);
        TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();



        Follower follower = Constants.create(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            DrivePowers powers = new DrivePowers(0, 0, speed);

            ManualDrive.driveOrHold(follower, powers);

            Pose pose = follower.pose();

            turret.turretToAngle((follower.velocity().omega * (-0.0130386*Math.abs(follower.velocity().omega)-0.0684463))-pose.heading());

            panels.addData("heading", (((turret.getEncoder()/24576.0) % 1) * Math.PI * 2)+pose.heading());
            panels.addData("rotational velocity", follower.velocity().omega);

            panels.addData("last servo value", turret.turretServoLastValue());
            panels.addData("targetTicks", turret.targetTicks());
            panels.addData("encoder", turret.getEncoder());
            panels.update();
            follower.update();
        }
    }
}
