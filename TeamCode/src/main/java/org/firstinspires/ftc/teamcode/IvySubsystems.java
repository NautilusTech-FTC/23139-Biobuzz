package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.RunMode.RUN_USING_ENCODER;
import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.FORWARD;
import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.REVERSE;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Subsystems.Flower;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.PIDFShooter;

public class IvySubsystems {
    private Flower flower;
    private Intake intake;
    private Intake transfer;
    private PIDFShooter shooterP;
    private PIDFShooter shooterN;
    public Command flowerDown;
    public Command flowerUp;
    public Command intakeOn;
    public Command intakeOff;
    public Command transferOn;
    public Command transferOff;
    public Command pollenOn;
    public Command pollenShoot;
    public Command pollenOff;
    public Command nectarOn;
    public Command nectarShoot;
    public Command nectarOff;

    public void init(HardwareMap hardwareMap) {
        //Hardware Maps
        intake = new Intake(hardwareMap, "IntakeMotor", FORWARD);
        transfer = new Intake(hardwareMap, "TransferMotor", FORWARD);
        shooterP = new PIDFShooter(hardwareMap, "PollenMotor", "PollenGate", RUN_USING_ENCODER, REVERSE);
        shooterN = new PIDFShooter(hardwareMap, "NectarMotor", "NectarGate", RUN_USING_ENCODER, REVERSE);
        flower = new Flower(hardwareMap, "FlowerRamp", Servo.Direction.REVERSE);

        shooterP.setCloseGate(.22);
        shooterP.setOpenGate(0.04);
        shooterP.pidf.setPIDF(0.008, 0, 0, 0.00035);
        shooterN.setCloseGate(.6746);
        shooterN.setOpenGate(.42);
        shooterN.pidf.setPIDF(0.005, 0, 0.0001, 0.000325);
        flower.setIntakeDown(0.6);
        flower.setIntakeUp(0);

        createCommands();
    }

    void createCommands () {
        //Flower Commands
        flowerDown = Command.build()
                .setStart(() -> {
                    flower.lift(true, false);
                })
                .setDone(() -> true);
        flowerUp = Command.build()
                .setStart(() -> {
                    flower.lift(false, true);
                })
                .setDone(() -> true);

        //Intake Commands
        intakeOn = Command.build()
                .setStart(() -> {
                    intake.intake(true, false);
                })
                .setDone(() -> true);
        intakeOff = Command.build()
                .setStart(() -> {
                    intake.intake(false, false);
                })
                .setDone(() -> true);

        //Transfer Commands
        transferOn = Command.build()
                .setStart(() -> {
                    transfer.intake(true, false);
                })
                .setDone(() -> true);
        transferOff = Command.build()
                .setStart(() -> {
                    transfer.intake(false, false);
                })
                .setDone(() -> true);

        //Pollen Shooter Commands
        pollenOn = Command.build()
                .setExecute(() -> {
                    shooterP.shoot(true, false, 1600);
                });
        pollenShoot = Command.build()
                .setStart(() -> {
                    shooterP.ctrlGate(true, false);
                })
                .setDone(() -> true);
        pollenOff = Command.build()
                .setStart(() -> {
                    shooterP.shoot(false, true, 1600);
                    shooterP.ctrlGate(false, true);
                })
                .setDone(() -> true);

        //Nectar Shooter Commands
        nectarOn = Command.build()
                .setExecute(() -> {
                    shooterN.shoot(true, false, 1600);
                    shooterN.ctrlGate(false, true);
                });
        nectarShoot = Command.build()
                .setStart(() -> {
                    shooterN.shoot(false, false, 1600);
                    shooterN.ctrlGate(true, false);
                })
                .setDone(() -> true);
        nectarOff = Command.build()
                .setStart(() -> {
                    shooterN.shoot(false, true, 1600);
                    shooterN.ctrlGate(false, true);
                })
                .setDone(() -> true);
    }
}
