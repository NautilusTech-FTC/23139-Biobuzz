package org.firstinspires.ftc.teamcode.Subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.CRServoImplEx;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.util.Controllers.DualPD;
import org.firstinspires.ftc.teamcode.util.Controllers.PID;
import org.firstinspires.ftc.teamcode.util.Controllers.PIDConstants;
import org.firstinspires.ftc.teamcode.util.Controllers.PIDFS;
import org.firstinspires.ftc.teamcode.util.LookupTable;

@Configurable
public class TurretController {
    private LookupTable timeOfFlight;
    private LookupTable speedForVelP;
    private LookupTable speedForVelN;

    private final CRServoImplEx turretServo;
    private double turretServoLastValue = 0;
    public static int minimumServoDistance = 0;
    private PID turretController;

    private final DcMotorEx turretEncoder;

    public static double predictTime = .5;
    public static double headingPredict = 1;

    private int zeroTicks = 0;
    public static int turretOffset = 216;
    private int turretPos;


    private final int encoderTPR = 8192 * 3; //encoder ticks per revolution
    private final double encoderConst = (double) encoderTPR / (Math.PI * 2); //Used to convert angles into encoder ticks
    private boolean encoderCalibrated;

    private Pose poseCalculated;
    private Pose pollenPose;
    private Pose nectarPose;
    private double pollenDistanceTarget;
    private double nectarDistanceTarget;

    private PIDConstants pollenConsts, nectarConsts;
    private PIDFS pollenController, nectarController;

    private DcMotorEx pollenShooter, nectarShooter;
    private double lastPollenPower, lastNectarPower;

    private DigitalChannel slipRingHall;

    VoltageSensor ctrlHubVoltage;


    public static double pp = 0, pi = 0, pd = 0;

    public static double turretKS = 0.305;
    public static int turretMinimumTicks = 148;

    public TurretController(HardwareMap hardwareMap) {
        initTOF();
        initSFV();
        initControllers();

        turretServo = hardwareMap.get(CRServoImplEx.class, "turretServo");
        turretEncoder = hardwareMap.get (DcMotorEx.class, "FrontLeft"); //We will have the encoder connected to our a port of another motor.
        turretServo.setDirection(DcMotorSimple.Direction.REVERSE);
        turretServo.setPwmRange(new PwmControl.PwmRange(1050, 1950));


        pollenShooter = hardwareMap.get(DcMotorEx.class, "PollenMotor");
        nectarShooter = hardwareMap.get(DcMotorEx.class, "NectarMotor");

        pollenShooter.setDirection(DcMotorSimple.Direction.REVERSE);
        nectarShooter.setDirection(DcMotorSimple.Direction.REVERSE);

        pollenShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        nectarShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        pollenShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        nectarShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        slipRingHall = hardwareMap.get(DigitalChannel.class, "pHall");
        slipRingHall.setMode(DigitalChannel.Mode.INPUT);

        ctrlHubVoltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
    }

    private void initTOF() {
        timeOfFlight = new LookupTable();
        timeOfFlight.put(1,1);
        //TODO: tune and put in values
    }

    private void initSFV() {
        speedForVelP = new LookupTable();
        speedForVelN = new LookupTable();

        speedForVelP.put(1,1);
        speedForVelN.put(1,1);
        //TODO: tune and put in values
    }

    private void initControllers() {
        pollenConsts = new PIDConstants(pp,pi,pd,0.0044811,0.758607);
        nectarConsts = new PIDConstants(0,0,0,0.00471051,0.22888);

        pollenController = new PIDFS(pollenConsts);
        nectarController = new PIDFS(nectarConsts);

        turretController = new PID(2.4/24576,0,0.075/24576);
    }

    public void updateConsts() {
        pollenController.setConstants(pp,pi,pd,0.00494177,-0.136332);
    }

    /**
     * This method projects the robot's pose into the future, allowing for better aim while moving
     * This method is one of two that will set the poseCalculated, allowing the other methods to work off of it
     * @param follower Pedro follower
     */
    public void projectPose(Follower follower) {
        //Get predicted pose
        Pose currentPose = follower.pose();
        Velocity robotVelocity = follower.velocity();

        Pose futurePoseChange = new Pose(
                robotVelocity.vx * predictTime, //predictTime is currently arbitrary. In the future we will make it based off distance from hive
                robotVelocity.vy * predictTime,
                robotVelocity.omega * (-0.0130386*Math.abs(robotVelocity.omega)-0.0684463) //We got this formula using data and regression. Best not to touch until retuning
        );

        //Setting of variables for use in other methods
        poseCalculated = currentPose.plus(futurePoseChange); //add the change in pose
        pollenPose = poseCalculated.plus(new Pose(-3.93701*Math.cos(poseCalculated.heading()), -3.93701*Math.sin(poseCalculated.heading()))); //Calculate the projected position of the pollen shooter
        nectarPose = poseCalculated.plus(new Pose(4.40945*Math.cos(poseCalculated.heading()), 4.40945*Math.sin(poseCalculated.heading()))); //Calculate the projected position of the nectar shooter
    }

    /**
     * This method is one of two that will set the poseCalculated, allowing the other methods to work off of it
     * This one just sets the bot pose to a position
     * @param pose pose to set the robot to
     */
    public void setBotPose(Pose pose) {
        //Setting of variables for use in other methods
        poseCalculated = pose;
        pollenPose = poseCalculated.plus(new Pose(-3.93701*Math.cos(poseCalculated.heading()), -3.93701*Math.sin(poseCalculated.heading()))); //Calculate the position of the pollen shooter
        nectarPose = poseCalculated.plus(new Pose(4.40945*Math.cos(poseCalculated.heading()), 4.40945*Math.sin(poseCalculated.heading()))); //Calculate the position of the nectar shooter
    }

    /**
     * Aims the turret to a specified pose.
     * Required to run a pose calculator prior to running this method
     * @param targetPose the pose you are aiming at
     */
    public void aimToPose(Pose targetPose) {
        double targetAngle = Math.atan2(targetPose.y() - poseCalculated.y(), targetPose.x() - poseCalculated.x()) - poseCalculated.heading();

        turretToAngle(targetAngle);
    }

    /**
     * Aims a specific turret to a specified pose.
     * Required to run a pose calculator prior to running this method
     * @param targetPose the pose you are aiming at
     * @param bias the shooter you are biasing. 0 for pollen, and 1 for nectar
     */
    public void aimToPose(Pose targetPose, int bias) {
        double targetAngle;

        if (bias == 0) {
            targetAngle = Math.atan2(targetPose.y() - pollenPose.y(), targetPose.x() - pollenPose.x()) - pollenPose.heading();

        } else {
            targetAngle = Math.atan2(targetPose.y() - nectarPose.y(), targetPose.x() - nectarPose.x()) - nectarPose.heading();
        }

        turretToAngle(targetAngle);
    }

    /**
     * This sets the speed of the motors based on the distance from the target
     * @param targetPose the pose you are aiming at
     */
    public void runMotorsAdaptive(Pose targetPose) {
        pollenDistanceTarget = Math.sqrt(((targetPose.y() - pollenPose.y())*(targetPose.y() - pollenPose.y())) + ((targetPose.x() - pollenPose.x())*(targetPose.x() - pollenPose.x())));
        double pollenSpeed = speedForVelP.getNearest(pollenDistanceTarget);

        nectarDistanceTarget = Math.sqrt(((targetPose.y() - nectarPose.y())*(targetPose.y() - pollenPose.y())) + ((targetPose.x() - pollenPose.x())*(targetPose.x() - pollenPose.x())));
        double nectarSpeed = speedForVelN.getNearest(nectarDistanceTarget);

        pollenController.setTarget(pollenSpeed);
        nectarController.setTarget(nectarSpeed);

        double voltageComp = 1/ctrlHubVoltage.getVoltage();

        double pollenPower = pollenController.run(pollenShooter.getVelocity()) * voltageComp;
        double nectarPower = nectarController.run(nectarShooter.getVelocity()) * voltageComp;

        pollenShooter.setPower(pollenPower);
        nectarShooter.setPower(nectarPower);
    }

    /**
     * This sets the speed based on variables fed in
     * @param pollenTarget target velocity for pollen
     * @param nectarTarget target velocity for nectar
     */

    TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();
    public void runMotors(double pollenTarget, double nectarTarget) {
        updateConsts();
        pollenController.setTarget(pollenTarget);
        nectarController.setTarget(nectarTarget);

        double voltageComp = 1/ctrlHubVoltage.getVoltage();

        double pollenPower = pollenController.run(pollenShooter.getVelocity()) * voltageComp;
        double nectarPower = nectarController.run(nectarShooter.getVelocity()) * voltageComp;

        pollenShooter.setPower(pollenPower);
        nectarShooter.setPower(nectarPower);
    }

    public void runMotors() { //temp just because
        runMotors(1200,1200);
    }

    /**
     * Moves the turret to a specified angle
     * @param targetAngle The specified angle in question
     */
    double targetTicks;
    public void turretToAngle(double targetAngle) {
        targetAngle = targetAngle % (Math.PI * 2);
        targetAngle += targetAngle < 0 ? Math.PI * 2 : 0;

        turretPos = ((-turretEncoder.getCurrentPosition() % encoderTPR) + encoderTPR) % encoderTPR;

        targetTicks = (zeroTicks + turretOffset + Math.round(targetAngle * encoderConst)) % encoderTPR;

        if (Math.abs(targetTicks-turretPos) > Math.abs((targetTicks + encoderTPR) - turretPos)) {
            targetTicks += encoderTPR;
        }
        if (Math.abs(targetTicks - turretPos) > Math.abs((targetTicks - encoderTPR) - turretPos)) {
            targetTicks -= encoderTPR;
        }

        turretController.setTarget(targetTicks);

        double turretValue = turretController.run(turretPos);

        if (turretMinimumTicks < Math.abs(targetTicks - turretPos)) {
            turretValue = turretValue + Math.signum(turretValue) * turretKS;
        } else {
            turretValue = 0;
        }

        setServo(turretValue);
    }

    public void calibrateEncoder() {
        turretPos = -turretEncoder.getCurrentPosition();
        if (!slipRingHall.getState()) {
            zeroTicks = ((turretPos) + (encoderTPR/2)) % encoderTPR;
            encoderCalibrated = true;
        }
    }

    public boolean calibrationRoutine() {
        encoderCalibrated = false;
        setServo(turretKS + 0.1);
        calibrateEncoder();
        return encoderCalibrated;
    }

    /***
     * Sets the servo while also implementing caching and disabling pwm when speed = 0
     * @param value The speed the servo is set to
     */
    public void setServo(double value) {
        if (value == turretServoLastValue) {return;}

        turretServo.setPower(value);

        turretServoLastValue = value;
    }


    //get methods for testing

    public boolean getHall() {
        return !slipRingHall.getState();
    }

    public int getEncoder() {
        return -turretEncoder.getCurrentPosition();
    }

    public int getZeroTicks() {
        return zeroTicks;
    }

    public Pose getCalcPose() {
        return poseCalculated;
    }

    public double turretServoLastValue() {
        return turretServoLastValue;
    }

    public double targetTicks() {
        return targetTicks;
    }




}