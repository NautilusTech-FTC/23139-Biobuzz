package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

import java.util.Timer;

@Utility
@Configurable
public class MotorStats extends OpMode {
    VoltageSensor ctrlHubVoltage;
    private DcMotorEx motor;
    @Override
    public void init() {
        motor = hardwareMap.get(DcMotorEx.class, "NectarMotor");
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        ctrlHubVoltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
    }

    //TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();

    public static int speed = 900;

    @Override
    public void loop() {
        if (gamepad1.a) {
            motor.setDirection(DcMotorSimple.Direction.FORWARD);
        }
        if (gamepad1.b) {
            motor.setDirection(DcMotorSimple.Direction.REVERSE);
        }

        runShooterAtVolts((0.00471051*speed)+0.22888);



        telemetry.addData("Shooter Amps", motor.getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Shooter Velocity", motor.getVelocity());
        telemetry.addData("Direction (A/B to change)", motor.getDirection());

        /*panels.addData("FTC Vel", motor.getVelocity());
        panels.addData("Shooter Amps", motor.getCurrent(CurrentUnit.AMPS));
        panels.update();*/



    }

    double lastPower;

    public void runShooterAtVolts(double volts) {
        double hubVolts = ctrlHubVoltage.getVoltage();
        double power = volts/hubVolts;
        if (power != lastPower) {
            motor.setPower(power);
            lastPower = power;
        }

    }
}
