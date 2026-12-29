package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.util.Controllers.DualPD;

import java.util.List;

@TeleOp
@Configurable
public class TurretEncoderTest extends LinearOpMode {
    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();

    public static double kp0 = 3, kd0 = 0.2, kp1 = 5.5, kd1 = 0.3, threshold = 0.2;
    //public static double ksp = 0, ksn = 0;

    public static double frequency = 2.0;

    public static double pos0 = 0.25, pos1 = 0.75;

    private List<LynxModule> allHubs;

    @Override
    public void runOpMode() throws InterruptedException {
        allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        DcMotor turretEnc = hardwareMap.get(DcMotor.class, "FrontLeft");
        CRServo servo = hardwareMap.get(CRServo.class, "turretServo");
        servo.setDirection(DcMotorSimple.Direction.REVERSE);

        DualPD positionController = new DualPD(kp0, kd0, kp1, kd1, threshold);
        waitForStart();

        while (opModeIsActive()) {
            for (LynxModule hub : allHubs) {
                hub.clearBulkCache();
            }

            positionController.setConstants(kp0, kd0, kp1, kd1, threshold);

            double pos = (turretEnc.getCurrentPosition()/* % 24576*/) / 24576.0;

            //double target = (getRuntime() % frequency)<frequency/2 ? pos0 : pos1;
            double target = Math.sin(getRuntime());
            positionController.setTarget(target);

            double value = positionController.run(pos);
            //value = value + (value > 0 ? ksp : (value < 0 ? ksn : 0));

            servo.setPower(value);

            telemetry.addData("runt", (getRuntime() % frequency));

            telemetry.addData("target", target);

            telemetry.addData("pos", pos);

            panels.addData("target", target);

            panels.addData("pos", pos);

            panels.addData("val", value);

            telemetry.update();
            panels.update();

        }
    }
}
