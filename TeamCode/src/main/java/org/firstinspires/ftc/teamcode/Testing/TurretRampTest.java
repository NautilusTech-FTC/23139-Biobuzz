package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.CRServoImplEx;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp
@Configurable
public class TurretRampTest extends LinearOpMode {
    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();


    public static double power = 0.8;

    ElapsedTime timer = new ElapsedTime();

    int lastPos = 0;


    @Override
    public void runOpMode() throws InterruptedException {
        CRServoImplEx turret = hardwareMap.get(CRServoImplEx.class, "turretServo");
        DcMotorEx turretEnc = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        turret.setPwmRange(new PwmControl.PwmRange(1050, 1950));



        waitForStart();

        while (opModeIsActive()) {
            turret.setPower(power);
            panels.addData("vel", ((-turretEnc.getCurrentPosition() - lastPos) / timer.seconds()) / 24576.0);
            panels.addData("pos", (-turretEnc.getCurrentPosition() / 24576.0) % 1);

            panels.update();

            timer.reset();
            lastPos = turretEnc.getCurrentPosition();
        }
    }
}
