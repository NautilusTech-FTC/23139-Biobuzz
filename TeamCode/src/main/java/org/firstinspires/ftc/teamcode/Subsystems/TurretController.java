package org.firstinspires.ftc.teamcode.Subsystems;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.util.Controllers.PIDConstants;
import org.firstinspires.ftc.teamcode.util.Controllers.PIDFS;
import org.firstinspires.ftc.teamcode.util.LookupTable;

public class TurretController {
    private LookupTable timeOfFlight;
    private LookupTable speedForVel;

    private ServoImplEx turretServo;
    private int turretServoLastValue = 0;
    private static int minimumServoDistance = 0;

    private DcMotorEx turretEncoder;

    public static double predictTime = 1;

    private int zeroTicks = 0;
    private int turretPos;


    private final int encoderTPR = 8192; //encoder ticks per revolution
    private final double encoderConst = (double) encoderTPR / 360; //Used to convert angles into encoder ticks

    private Pose currentPose;
    private Velocity robotVelocity;
    private Pose projectedPose;

    private PIDConstants pollenConsts, nectarConsts;
    private PIDFS pollenController, nectarController;

    private DcMotorEx pollenShooter, nectarShooter;
    private double lastPollenPower, lastNectarPower;

    VoltageSensor ctrlHubVoltage;

    public TurretController(HardwareMap hardwareMap) {
        initTOF();
        initSFV();

        turretServo = hardwareMap.get(ServoImplEx.class, "turretServo");
        turretEncoder = hardwareMap.get (DcMotorEx.class, "IntakeMotor"); //We will have the encoder connected to our a port of another motor.

        turretServo.setPwmDisable();


        pollenShooter = hardwareMap.get(DcMotorEx.class, "PollenMotor");
        nectarShooter = hardwareMap.get(DcMotorEx.class, "NectarMotor");

        pollenShooter.setDirection(DcMotorSimple.Direction.REVERSE);
        nectarShooter.setDirection(DcMotorSimple.Direction.REVERSE);

        pollenShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        nectarShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        pollenShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        nectarShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        ctrlHubVoltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
    }

    private void initTOF() {
        timeOfFlight.put(1,1);
        //TODO: tune and put in values
    }

    private void initSFV() {
        speedForVel.put(1,1);
        //TODO: tune and put in values
    }

    private void initControllers() {
        pollenConsts = new PIDConstants(0,0,0,0,0);
        nectarConsts = new PIDConstants(0,0,0,0,0);

        pollenController = new PIDFS(pollenConsts);
        nectarController = new PIDFS(nectarConsts);
    }

    /**
     * This must be ran before calling any other methods. This updates the pose and projects it forwards predictTime seconds
     * @param follower Pedro follower
     */
    public void projectPose(Follower follower) {
        //Get predicted pose
        currentPose = follower.pose();
        robotVelocity = follower.velocity();

        Pose deltaPose = new Pose(
                robotVelocity.vx * predictTime,
                robotVelocity.vy * predictTime,
                robotVelocity.omega * predictTime
        );

        projectedPose = currentPose.plus(deltaPose);
    }

    /**
     * Aims the turret to a specified pose
     * @param targetPose the pose you are aiming at
     */
    public void aimToPose(Pose targetPose) {
        double targetAngle = Math.atan2(targetPose.y() - projectedPose.y(), targetPose.x() - projectedPose.x()) - projectedPose.heading();

        turretToAngle(targetAngle);
    }

    /**
     * This sets the speed of the motors based on the distance from the target
     * @param targetPose the pose you are aiming at
     */
    public void runMotorsAdaptive(Pose targetPose) {
        //TODO: Write this
    }

    /**
     * This sets the speed based on variables fed in
     * @param pollenTarget target velocity for pollen
     * @param nectarTarget target velocity for nectar
     */
    public void runMotors(double pollenTarget, double nectarTarget) {
        pollenController.setTarget(pollenTarget);
        pollenController.setTarget(nectarTarget);

        double voltageComp = 12/ctrlHubVoltage.getVoltage();

        double pollenPower = pollenController.run(pollenShooter.getVelocity()) * voltageComp;
        double nectarPower = nectarController.run(nectarShooter.getVelocity()) * voltageComp;

        pollenShooter.setPower(pollenPower);
        nectarShooter.setPower(nectarPower);
    }

    public void runMotors() {
        runMotors(1200,1200);
    }


    private void turretToAngle(double targetAngle) {
        turretPos = turretEncoder.getCurrentPosition();

        int targetTicks = (zeroTicks + (int)Math.round(targetAngle * encoderConst)) % encoderTPR;

        int deltaTicks = targetTicks - turretPos;

        if (Math.abs(deltaTicks) >= minimumServoDistance) {
            setServo(deltaTicks > 0 ? 1 : -1);
        } else {
            setServo(0);
        }
    }

    /***
     * Sets the servo while also implementing caching and disabling pwm when speed = 0
     * @param value The speed the servo is set to
     */
    private void setServo(int value) {
        if (value == turretServoLastValue) {return;}

        if (value == 0) {
            turretServo.setPwmDisable();
            turretServoLastValue = 0;
            return;
        }

        turretServo.setPosition(value == 1 ? 1.0 : 0.0);

        if (turretServoLastValue == 0) {
            turretServo.setPwmEnable();
        }

        turretServoLastValue = value;
    }


}
