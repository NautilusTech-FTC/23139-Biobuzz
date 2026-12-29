package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp
@Configurable
public class TurretRampTest extends LinearOpMode {
    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();
    public static double inc = 0.001;
    public static double devisor = 1; //The idea is to use multiples of 10 to get the velocity in a range where we can compare it with power

    @Override
    public void runOpMode() throws InterruptedException {
        CRServo turret = hardwareMap.get(CRServo.class, "turretServo");
        DcMotorEx turretEnc = hardwareMap.get(DcMotorEx.class, "FrontLeft");


        waitForStart();
        double power = 0;
        while (power < 1) {
            turret.setPower(power);

            panels.addData("power", power);
            panels.addData("vel", turretEnc.getVelocity()/devisor);
            panels.update();

            power += inc;

        }

        while (opModeIsActive()) {
            panels.addData("power", power);
            panels.addData("vel", turretEnc.getVelocity()/devisor);
            panels.update();
        }
    }
}
