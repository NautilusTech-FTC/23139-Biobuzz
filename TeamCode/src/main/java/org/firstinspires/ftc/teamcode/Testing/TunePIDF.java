package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.*;
import static com.qualcomm.robotcore.hardware.DcMotor.RunMode.*;

import org.firstinspires.ftc.teamcode.Subsystems.DriveTrain;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.PIDFShooter;

@Disabled
@TeleOp
public class TunePIDF extends OpMode {
    private DriveTrain drive;
    private Intake intake;
    private Intake transfer;
    private PIDFShooter shooterP;
    private PIDFShooter shooterN;

    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();

    double lSY;
    double lSX;
    double rSX;

    double rT;
    boolean lB1;
    boolean rB1;
    boolean lB2;
    boolean rB2;

    boolean x;
    boolean y;
    boolean a;
    boolean b;

    boolean down;
    boolean up;
    boolean left;
    boolean right;

    public void init() {
        drive = new DriveTrain(
                hardwareMap,
                "FrontLeft", "FrontRight", "BackRight", "BackLeft",
                REVERSE, FORWARD, FORWARD, REVERSE);

        intake = new Intake(hardwareMap, "IntakeMotor", FORWARD);
        transfer = new Intake(hardwareMap, "TransferMotor", FORWARD);
        shooterP = new PIDFShooter(hardwareMap, "PollenMotor", "PollenGate", RUN_USING_ENCODER, REVERSE);
        shooterN = new PIDFShooter(hardwareMap, "NectarMotor", "NectarGate", RUN_USING_ENCODER, REVERSE);

        shooterP.setCloseGate(0.269);
        shooterP.setOpenGate(0.303);
        shooterP.pidf.setConstants(0.00125, 0, 0.00003, 0.0004225);
        shooterN.pidf.setConstants(0.0012, 0, 0, 0.0004225);
        shooterN.setCloseGate(0);
        shooterN.setOpenGate(0.02);
    }

    public void loop() {
        ctrlVars();

        intake.intake(lB1, rB1);
        transfer.intake(lB2, rB2);
        drive.operate(lSY, lSX, rSX, rT);
        shooterP.shoot(x, b, 920);
        //shooterN.shoot(x, b, 940);

        //PIDF tuning:
        //telemetry.addData("Shooter Speed: ", shooterP.getShooterVelocity());
        panels.addData("Shooter Speed", shooterP.getShooterVelocity());

        shooterP.pidf.tunePIDF(a, down, up, left, right, telemetry);
        panels.update();
    }

    private void ctrlVars() {
        lSY = gamepad1.left_stick_y;
        lSX = gamepad1.left_stick_x;
        rSX = gamepad1.right_stick_x;
        rT = gamepad1.right_trigger;
        lB1 = gamepad1.left_bumper;
        rB1 = gamepad1.right_bumper;
        lB2 = gamepad2.left_bumper;
        rB2 = gamepad2.right_bumper;
        x = gamepad2.x;
        y = gamepad2.y;
        a = gamepad2.aWasPressed(); //pidf tuning
        b = gamepad2.b;

        //PIDF tuning:
        down = gamepad2.dpadDownWasPressed();
        up = gamepad2.dpadUpWasPressed();
        left = gamepad2.dpadLeftWasPressed();
        right = gamepad2.dpadRightWasPressed();
    }
}
