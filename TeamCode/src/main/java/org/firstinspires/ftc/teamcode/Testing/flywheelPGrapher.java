package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.configurables.annotations.Configurable;
import com.fasterxml.jackson.jr.ob.JSON;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@TeleOp
@Configurable
public class flywheelPGrapher extends LinearOpMode {
    private DcMotorEx flywheel;
    private VoltageSensor ctrlHubVoltage;

    private double lastPower;

    public static double startingValue = 12;
    public static double increment = 0.5;

    public static int averageRange = 5; //Increase if data is innacurate/it doesn't have enough time to spin up


    @Override
    public void runOpMode() {
        ctrlHubVoltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
        File json = new File(AppUtil.FIRST_FOLDER + "/json/test.json");
        flywheel = hardwareMap.get(DcMotorEx.class, "TestMotor");

        double currentTest = startingValue;

        flywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        waitForStart();

        double testStarted = getRuntime();

        ArrayList<Double> velocities = new ArrayList<Double>(6);

        int bufferLoops = -1;

        Map<Double, Double> map = new LinkedHashMap<>();

        while (currentTest > 0) {
            double runtime = getRuntime();
            runShooterAtVolts(currentTest);

            double velocity = flywheel.getVelocity();

            velocities.add(velocity);
            if (velocities.size() == (averageRange + 1)) {
                velocities.remove(0);
            }

            double deltaVelocity = (velocity - velocities.get(0));
            double averageVelocity = velocities.stream().mapToDouble(Double::doubleValue).average().orElse(velocity);
            telemetry.addData("deltaVelocity", deltaVelocity);
            telemetry.addData("averageVelocity", averageVelocity);

            if (Math.abs(deltaVelocity) < 20 && bufferLoops < 0) {
                bufferLoops = 20;
            }
            if (Math.abs(deltaVelocity) > 0) {
                bufferLoops = -1;
            }
            if (bufferLoops > 0) {
                bufferLoops -= 1;
            }
            telemetry.addData("extraLoops", bufferLoops);

            if (runtime-testStarted > 3  && bufferLoops == 0) { //test concludes
                map.put(currentTest, averageVelocity);

                currentTest -= increment;
                testStarted = getRuntime();

            }
            telemetry.addData("currentTest", currentTest);
            telemetry.update();
        }
        String data = null;
        try {
            data = JSON.std.asString(map);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            JSON.std.write(data, json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public void runShooterAtVolts(double volts) {
        double hubVolts = ctrlHubVoltage.getVoltage();
        double power = volts/hubVolts;
        if (power != lastPower) {
            flywheel.setPower(power);
            lastPower = power;
        }

    }


}
