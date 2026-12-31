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

import static org.firstinspires.ftc.teamcode.AprilTag.hiveTip;

import org.firstinspires.ftc.teamcode.Subsystems.DriveTrain;
import org.firstinspires.ftc.teamcode.Subsystems.Flower;
import org.firstinspires.ftc.teamcode.Subsystems.TurretController;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.util.Controllers.PIDFS;

import java.util.List;

@Configurable
@TeleOp
public class MainTeleOp extends OpMode {
    private DriveTrain drive;
    private TurretController turret;
    private Flower flower;

    private DcMotor intake;
    private DcMotor transfer;

    private Servo pollenGate, nectarGate;

    private AprilTag aprilTag = new AprilTag();
    private Follower follower;

    private double strafeY, strafeX, pivotBot;

    private double brakeTrigger;
    private boolean intakeTrigger, outtakeTrigger;
    private double transInTrigger, transOutTrigger;
    private PIDFS transferController = new PIDFS(0,0,0,0,0);

    private boolean pollenToggle, pollenOn, nectarToggle,  nectarOn, pollenOpen, nectarOpen, relocalizeButton;
    private boolean alignButton;
    private double pollenCooldown, nectarCooldown;

    private boolean flowerDeploy;
    private boolean flowerLift;

    private double runTime;

    private Robot.drives driveMode = Robot.drives.PEDRO_ROBOT_CENTRIC;
    private FieldManager field = PanelsField.INSTANCE.getField();
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private List<LynxModule> allHubs;

    public static double pollenOpenPos = .5, pollenClosePos = .5, nectarOpenPos = .5, nectarClosePos = .5;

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

        pollenGate = hardwareMap.get(Servo.class, "PollenGate");
        nectarGate = hardwareMap.get(Servo.class, "NectarGate");

        turret = new TurretController(hardwareMap);

        flower = new Flower(hardwareMap, "FlowerRamp", Servo.Direction.REVERSE);

        flower.setIntakeDown(0.6);
        flower.setIntakeUp(0);

        //Fetch from robot data
        driveMode = Robot.Infoz.drive;

        //init pedro
        follower = Constants.create(hardwareMap);
        follower.setPose(Robot.Infoz.autoEndPose);

        field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());
        field.setStyle("red", "blue", 2.0);

        aprilTag.init(hardwareMap);
    }

    ElapsedTime loopTimer = new ElapsedTime(); //loop time calc

    @Override
    public void loop() {
        for (LynxModule hub : allHubs) { // if this doesn't run, we're kinda screwed as all sensor inputs gets disabled! just a fun scenario. You totally shouldn't worry
            hub.clearBulkCache();
        }

        ctrlVars();
        macrosAndToggles();
        drive();

        intake();
        transfer();

        double targetX = Robot.Infoz.alliance == Robot.alliances.RED_ALLIANCE ? 58 : 83.5;
        double targetY = follower.pose().y() < 70.75 ? 51 : 90.5;

        turret.projectPose(follower);
        turret.aimToPose(new Pose(targetX,targetY));
        turret.runMotors(pollenOn ? 1500 : 0,nectarOn ? 1500 : 0); //TODO: adjust temporary velocity constants

        flower.lift(flowerDeploy, flowerLift);
        telemetry.addData("Loop Time (ms)", loopTimer.milliseconds());
        loopTimer.reset();
    }

    private void ctrlVars() { //This class allows you to easily change controls :O the drivers won't be happy if you change too much though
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
        alignButton = gamepad1.a;
        relocalizeButton = gamepad1.options;

        runTime = getRuntime();
    }

    private void macrosAndToggles() {
        if (pollenToggle & (pollenCooldown < runTime)) {
            pollenCooldown = runTime + 0.25;

            pollenOn = !pollenOn; //Toggle pollen

            //nectarOn = !pollenOn && nectarOn; //Turn nectar off if pollen is on
        }

        if (nectarToggle & (nectarCooldown < runTime)) {
            nectarCooldown = runTime + 0.25;

            nectarOn = !nectarOn;

            //pollenOn = !nectarOn && pollenOn; //Turn pollen off if nectar is on
        }

        if (relocalizeButton) {
            if (Robot.Infoz.alliance == Robot.alliances.RED_ALLIANCE) {
                follower.setPose(
                        new Pose(
                                8.0787402 /*205.2mm pulled from cad*/,
                                133.794685039 /*141.5in minus 195.715mm pulled from cad*/,
                                0 /*Facing right on coords*/
                        )
                );
            } else {
                follower.setPose(
                        new Pose(
                                133.4212598 /*141.5in minus 205.2mm pulled from cad*/, //thank goodness google's calculator can detect the word "minus" because I would be screwed if I had to type a hyphen
                                7.705314961 /*195.715mm pulled from cad*/,
                                Math.PI /*Facing left on coords*/
                        )
                );

            }
        }
    }

    private void intake() { //intake function. This is very complicated. please dm me on discord if you need help understanding. My username is "hnagd"
        if (intakeTrigger) {
            intake.setPower(0.7);
        } else if (outtakeTrigger) {
            intake.setPower(-0.4);
        } else {
            intake.setPower(0);
        }
    }

    private void transfer() { //transfer function
        transfer.setPower(transInTrigger-transOutTrigger); //TODO: pidfs for transfer for consistent velocity

        if (pollenOpen) {
            pollenGate.setPosition(pollenOpenPos);
        } else {
            pollenGate.setPosition(pollenClosePos);
        }

        if (nectarOpen) {
            nectarGate.setPosition(nectarOpenPos);
        } else {
            nectarGate.setPosition(nectarClosePos);
        }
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

            case PEDRO_FIELD_CENTRIC: //For the reccord, we have this, I'm the one who programmed it, but I still won't let the drivers use it :D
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

        if (alignButton) {
            //Align code will overwrite powers
            double angle = (Math.round(pose.heading()*2/Math.PI))*Math.PI/2;
            //telemetry.addData("heading angle", angle);
            powers = ManualDrive.headingLock(follower, Controller.proportional(.75), powers, angle);
        }
        ManualDrive.driveOrHold(follower, powers);

        /*field.moveCursor(pose.x(), pose.y());
        field.circle(3);
        field.line(targetX, targetY);
        field.update();*/

        follower.update();
    }

    @Override
    public void stop () { //saving positions is important.
        if (Robot.Infoz.alliance == Robot.alliances.BLUE_ALLIANCE) { //Invert pose if blue
            Robot.Infoz.autoEndPose = poseFactory.of(141.5,141.5, 180).minus(follower.pose());
        } else {
            Robot.Infoz.autoEndPose = follower.pose();
        }

    }
}
