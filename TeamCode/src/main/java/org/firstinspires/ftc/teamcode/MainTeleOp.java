package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.controllers.Controller;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.*;
import static com.qualcomm.robotcore.hardware.DcMotor.RunMode.*;

import static org.firstinspires.ftc.teamcode.AprilTag.hiveTip;

import org.firstinspires.ftc.teamcode.Subsystems.DriveTrain;
import org.firstinspires.ftc.teamcode.Subsystems.Flower;
import org.firstinspires.ftc.teamcode.Subsystems.PIDFShooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.List;

@Configurable
@TeleOp
public class MainTeleOp extends OpMode {
    private DriveTrain drive;
    private PIDFShooter shooterP;
    private PIDFShooter shooterN;
    private Flower flower;

    private DcMotor intake;
    private DcMotor transfer;

    private AprilTag aprilTag = new AprilTag();
    private Follower follower;


    private double strafeY, strafeX, pivotBot;

    private double brakeTrigger;
    private boolean intakeTrigger, outtakeTrigger;
    private double transInTrigger, transOutTrigger;

    private boolean pollenToggle, pollenOn, nectarToggle,  nectarOn, pollenOpen, pollenClose, nectarOpen, nectarClose;
    private boolean aimButton;
    private double pollenCooldown, nectarCooldown;

    private boolean flowerDeploy;
    private boolean flowerLift;


    public static double pollenV = 1600;
    public static double nectarV = 1700;

    private double runTime;

    private Robot.drives driveMode = Robot.drives.PEDRO_ROBOT_CENTRIC;
    private FieldManager field = PanelsField.INSTANCE.getField();
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private List<LynxModule> allHubs;

    public static double pollenP = 0.008, pollenI = 0, PollenD = 0, PollenF = 0.00035;
    public static double nectarP = 0.005, nectarI = 0, nectarD = 0.0001, nectarF = 0.000325;

    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();


    @Override
    public void init() {
        allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        //instance subsystems:
        drive = new DriveTrain(
                hardwareMap,
                "FrontLeft", "FrontRight", "BackRight", "BackLeft",
                REVERSE, FORWARD, FORWARD, REVERSE);

        intake = hardwareMap.get(DcMotor.class, "IntakeMotor");
        transfer = hardwareMap.get(DcMotor.class, "TransferMotor");

        shooterP = new PIDFShooter(hardwareMap, "PollenMotor", "PollenGate", RUN_WITHOUT_ENCODER, REVERSE);
        shooterN = new PIDFShooter(hardwareMap, "NectarMotor", "NectarGate", RUN_WITHOUT_ENCODER, REVERSE);
        flower = new Flower(hardwareMap, "FlowerRamp", Servo.Direction.FORWARD);

        //config shooters
        shooterP.setCloseGate(.22);
        shooterP.setOpenGate(0.04);
        shooterP.pidf.setPIDF(pollenP, pollenI, PollenD, PollenF);
        shooterN.setCloseGate(.6746);
        shooterN.setOpenGate(.42);
        shooterN.pidf.setPIDF(nectarP, nectarI, nectarD, nectarF);

        flower.setIntakeDown(1);
        flower.setIntakeUp(.25);

        //Fetch from robot data
        driveMode = Robot.Infoz.drive;

        //init pedro
        follower = Constants.create(hardwareMap);
        follower.setPose(Robot.Infoz.autoEndPose);

        field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());
        field.setStyle("red", "blue", 2.0);

        aprilTag.init(hardwareMap);

        transfer.setDirection(REVERSE);
        //intake.setDirection(REVERSE);



    }

    ElapsedTime loopTimer = new ElapsedTime(); //loop time calc

    @Override
    public void loop() {
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }

        ctrlVars();
        macrosAndToggles();
        drive();

        intake();
        transfer();

        shooterP.pidf.setPIDF(pollenP, pollenI, PollenD, PollenF);
        shooterN.pidf.setPIDF(nectarP, nectarI, nectarD, nectarF);



        shooterP.shoot(pollenOn, !pollenOn, pollenV);
        shooterN.shoot(nectarOn, !nectarOn, nectarV);

        shooterP.ctrlGate(pollenOpen, !pollenOpen);
        shooterN.ctrlGate(nectarOpen, !nectarOpen);
        flower.lift(flowerDeploy, flowerLift);
        telemetry.addData("Loop Time (ms)", loopTimer.milliseconds());
        loopTimer.reset();

        panels.addData("pollenV", shooterP.getShooterVelocity());

        panels.addData("nectarV", shooterN.getShooterVelocity());
        panels.update();
    }

    private void ctrlVars() {
        strafeY = gamepad1.left_stick_y;
        strafeX = gamepad1.left_stick_x;
        pivotBot = gamepad1.right_stick_x;
        brakeTrigger = gamepad1.right_trigger;
        intakeTrigger = gamepad1.left_bumper;
        outtakeTrigger = gamepad1.right_bumper;
        transInTrigger = gamepad2.left_trigger;
        transOutTrigger = gamepad2.right_trigger;
        pollenToggle = gamepad2.yWasPressed();
        nectarToggle = gamepad2.xWasPressed();
        pollenOpen = gamepad2.b;
        nectarOpen = gamepad2.a;
        flowerDeploy = gamepad1.dpad_down;
        flowerLift = gamepad1.dpad_up;
        aimButton = gamepad1.a;

        runTime = getRuntime();
    }

    private void macrosAndToggles() {
        if (pollenToggle & (pollenCooldown < runTime)) {
            pollenCooldown = runTime + 0.25;

            pollenOn = !pollenOn; //Toggle pollen

            nectarOn = !pollenOn && nectarOn; //Turn nectar off if pollen is on
        }

        if (nectarToggle & (nectarCooldown < runTime)) {
            nectarCooldown = runTime + 0.25;

            nectarOn = !nectarOn;

            pollenOn = !nectarOn && pollenOn; //Turn pollen off if nectar is on
        }
    }

    private void intake() { //intake function
        if (intakeTrigger) {
            intake.setPower(1);
        } else if (outtakeTrigger) {
            intake.setPower(-0.5);
        } else {
            intake.setPower(0);
        }
    }

    private void transfer() { //transfer function
        transfer.setPower(intakeTrigger ? 1 : transInTrigger-transOutTrigger);
    }


    private void drive() {
        DrivePowers powers = null;
        switch (driveMode) { //Switch based off of drivemode
            case ROBOT_CENTRIC:
                drive.operate(strafeY, strafeX, pivotBot, brakeTrigger);
                return; //This is so we can have pedro code below the switch statement that will not run if its set to normal robot centric

            case PEDRO_ROBOT_CENTRIC:
                powers = new DrivePowers(-strafeY, -strafeX, -pivotBot);
                break;

            case PEDRO_FIELD_CENTRIC:
                powers = ManualDrive.fieldCentric(
                        -strafeY, -strafeX, -pivotBot,
                        follower.pose().heading());
                follower.manual(powers);
                break;
        }

        Pose pose = follower.pose();

        aprilTag.setHiveTip();

        double targetX = Robot.Infoz.alliance == Robot.alliances.RED_ALLIANCE ? 58 : 83.5;
        double targetY = aprilTag.currentTip == hiveTip.AUDIENCE_SIDE_UP ? 90.5 : 51;

        //telemetry.addData("tip", aprilTag.currentTip);

        if(aimButton) {

            //Aim code will overwrite powers
            double angle = Math.atan2(targetY-pose.y(), targetX-pose.x());
            //telemetry.addData("heading angle", angle);
            powers = ManualDrive.headingLock(follower, Controller.proportional(.75), powers, angle);
        }
        ManualDrive.driveOrHold(follower, powers);

        field.moveCursor(pose.x(), pose.y());
        field.circle(3);
        field.line(targetX, targetY);
        field.update();

        follower.update();
    }

    @Override
    public void stop () {
        if (Robot.Infoz.alliance == Robot.alliances.BLUE_ALLIANCE) { //Invert pose if blue
            Robot.Infoz.autoEndPose = poseFactory.of(141.5,141.5, 180).minus(follower.pose());
        } else {
            Robot.Infoz.autoEndPose = follower.pose();
        }

    }
}
