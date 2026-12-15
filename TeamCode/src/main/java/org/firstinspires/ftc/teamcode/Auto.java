package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Subsystems.DriveTrain;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class Auto extends OpMode {

    DriveTrain drive;

    //NONE OF THESE AUTOS ARE TESTED

    private final IvySubsystems ivy = new IvySubsystems();
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose shootStart = poseFactory.of(53.8, 7.5, 90);
    private final Pose shootPos = poseFactory.of(58.81, 10.28, 90);

    //Friendly push
    private final Pose start = poseFactory.of(8.6274, 60.1099, 90);
    private final Pose path1 = poseFactory.of(8.6274, 98.6143, 180);


    //Shoot 'n park (medium complexity auto)
    private final Pose park2 = poseFactory.of(11.54, 98.8414, 0);
    private final Pose park2Control1 = poseFactory.of(16.2, 41.36, 0);
    private final Pose park2Control2 = poseFactory.of(1.04, 58.38, 0);
    private final Pose secondShoot = poseFactory.of(59.9234, 133.4216, 270);
    private final Pose park3 = poseFactory.of(9.0261, 114.2315, 90);

    private final Pose shootToParkCtrl = poseFactory.of(57.35, 116.66, 270);

    //Three Tip Auto
    private final Pose threeTipstart = poseFactory.of(54.2631, 8.1158, 90);
    private final Pose threeTipPath1 = poseFactory.of(52.063, 126.5507, 102.4268);
    private final Pose threeTipPath1Control1 = poseFactory.of(54.3717, 34.3378, 0);
    private final Pose threeTipPath1Control2 = poseFactory.of(65.2198, 66.8435, 0);
    private final Pose threeTipPath2 = poseFactory.of(11.1677, 102.5856, -90);
    private final Pose threeTipPath2Control1 = poseFactory.of(58.0853, 103.7466, 0);
    private final Pose threeTipPath2Control2 = poseFactory.of(7.0898, 122.9811, 0);
    private final Pose threeTipPath2Segment2Start = poseFactory.of(11.1677, 102.5856, 11.4929);
    private final Pose threeTipPath2Segment2End = poseFactory.of(11.1677, 102.5856, 270);
    private final Pose threeTipPath3 = poseFactory.of(55.809, 129.1345, 270);
    private final Pose threeTipPath4 = poseFactory.of(13.9492, 45.8999, 177.7032);
    private final Pose threeTipPath4Control1 = poseFactory.of(21.6536, 96.1506, 0);
    private final Pose threeTipPath4Control2 = poseFactory.of(39.8016, 44.863, 0);
    private final Pose threeTipPath4Segment1Start = poseFactory.of(13.9492, 45.8999, 270);
    private final Pose threeTipPath4Segment1End = poseFactory.of(13.9492, 45.8999, 240);
    private final Pose threeTipPath5 = poseFactory.of(54.5864, 8.5467, 180);
    private final Pose threeTipPath5Control1 = poseFactory.of(27.772, 48.2045, 0);
    private final Pose threeTipPath6 = poseFactory.of(8, 7.8062, -179.0893);
    private final Pose threeTipPath7 = poseFactory.of(54.6044, 8.273, -179.4262);
    private final Pose threeTipPath8 = poseFactory.of(10.5616, 97.1565, -101.6009);
    private final Pose threeTipPath8Control1 = poseFactory.of(1.0158, 50.6561, 0);
    private final Pose threeTipPath8Segment1Start = poseFactory.of(10.5616, 97.1565, 180);
    private final Pose threeTipPath8Segment1End = poseFactory.of(10.5616, 97.1565, 315);

    //Four Shoot Auto
    private final Pose fourShootStart = poseFactory.of(54.4046, 7.6318, 90);
    private final Pose shoot1 = poseFactory.of(58.81, 10.28, 90);
    private final Pose flowerIntake1 = poseFactory.of(11.6824, 47.036, -178.9745);
    private final Pose flowerIntake1Control1 = poseFactory.of(44.1206, 47.6166, 0);
    private final Pose shoot2Start = poseFactory.of(11.6824, 47.036, 180);
    private final Pose shoot2 = poseFactory.of(58.81, 131.22, 270);
    private final Pose shoot2Control1 = poseFactory.of(29.4026, 58.0409, 0);
    private final Pose shoot2Control2 = poseFactory.of(14.8751, 90.1795, 0);
    private final Pose shoot2Control3 = poseFactory.of(55.2318, 109.3317, 0);
    private final Pose flowerIntake2Start = poseFactory.of(58.81, 131.22, 270);
    private final Pose flowerIntake2 = poseFactory.of(46.9001, 127.1071, 90);
    private final Pose flowerIntake2Control1 = poseFactory.of(50.7645, 116.9382, 0);
    private final Pose shoot3Start = poseFactory.of(46.9001, 127.1071, 90);
    private final Pose shoot3 = poseFactory.of(58.81, 131.22, 270);
    private final Pose shoot3Control1 = poseFactory.of(50.76, 116.94, 0);
    private final Pose gardenIntakeStart = poseFactory.of(58.81, 131.22, 270);
    private final Pose gardenIntake = poseFactory.of(7.9558, 7.5832, 180);
    private final Pose gardenIntakeControl1 = poseFactory.of(63.4061, 18.1631, 0);
    private final Pose gardenIntakeControl2 = poseFactory.of(63.9788, 11.9042, 0);
    private final Pose shoot4Start = poseFactory.of(7.9558, 7.5832, 180);
    private final Pose shoot4 = poseFactory.of(58.81, 10.28, 90);
    private final Pose shoot4Control1 = poseFactory.of(36.9255, 22.8795, 0);
    private final Pose parkStart = poseFactory.of(58.81, 10.28, 90);
    private final Pose park = poseFactory.of(10.4366, 93.8995, 0);
    private final Pose parkControl1 = poseFactory.of(23.9878, 39.0881, 0);

    Command spinUpWait = waitMs(2000);
    Command shootPause = waitMs(2500);
    Command waitTillShoot = waitMs(15000);

    public Command mediumAuto() {
        return sequential(
                follow(follower, startToShoot()),
                deadline(
                        spinUpWait,
                        ivy.pollenOn
                        ),
                deadline (
                        shootPause,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                ivy.pollenOff,
                ivy.transferOff,
                follow(follower, mediumPath0())
        );
    }

    public Command waitAndShoot() {
        return sequential(
                waitTillShoot,
                deadline(
                        spinUpWait,
                        ivy.pollenOn
                ),
                deadline (
                        shootPause,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                ivy.pollenOff,
                ivy.transferOff,
                follow(follower, parkFromShoot())
        );
    }

    public Command threeTip() {
        return sequential(
                deadline(
                        spinUpWait,
                        ivy.pollenOn
                ),
                deadline(
                        shootPause,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                parallel(
                        follow(follower, threeTipPath1()),
                        ivy.flowerDown,
                        ivy.intakeOn,
                        ivy.transferOn
                ),
                deadline(
                        shootPause,
                        ivy.pollenShoot
                ),
                parallel(
                        follow(follower, threeTipPath2()),
                        ivy.pollenOff,
                        ivy.flowerUp
                ),
                parallel(
                        follow(follower, threeTipPath3()),
                        ivy.pollenOn,
                        ivy.intakeOff
                ),
                deadline(
                        shootPause,
                        ivy.pollenShoot
                ),
                parallel(
                        follow(follower, threeTipPath4()),
                        ivy.pollenOff,
                        ivy.flowerDown,
                        ivy.intakeOn
                ),
                parallel(
                        follow(follower, threeTipPath5()),
                        ivy.flowerUp,
                        ivy.intakeOff
                ),
                deadline(
                        shootPause,
                        ivy.pollenShoot
                ),
                parallel(
                        follow(follower, threeTipPath6()),
                        ivy.intakeOn,
                        ivy.pollenOff
                ),
                parallel(
                        follow(follower, threeTipPath7()),
                        ivy.intakeOff,
                        ivy.pollenOn
                ),
                parallel(
                        follow(follower, threeTipPath8()),
                        ivy.transferOff,
                        ivy.pollenOff
                )
        );
    }

    public Command fourShoot() {
        return sequential(
                parallel(
                        follow(follower, shoot1()), // do i kneed it
                        spinUpWait,
                        ivy.pollenOn
                ),
                deadline (
                        shootPause,
                        ivy.pollenOn,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                parallel (
                        follow(follower, flowerIntake1()),
                        ivy.pollenOff, // do i need pollen off like ever
                        ivy.flowerDown
                ),
                parallel (
                        follow(follower, shoot2()),
                        ivy.flowerUp,
                        ivy.pollenOn
                ),
                deadline (
                        shootPause,
                        ivy.pollenOn,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                parallel (
                        follow(follower, flowerIntake2()),
                        ivy.pollenOff,
                        ivy.flowerDown
                ),
                parallel (
                        follow(follower, shoot3()),
                        ivy.flowerUp,
                        ivy.pollenOn
                ),
                deadline (
                        shootPause,
                        ivy.pollenOn,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                parallel (
                        follow(follower, gardenIntake()),
                        ivy.pollenOn
                ),
                parallel (
                        follow(follower, shoot4()),
                        ivy.flowerUp,
                        ivy.pollenOn
                ),
                deadline (
                        shootPause,
                        ivy.pollenOn,
                        ivy.pollenShoot,
                        ivy.transferOn
                ),
                parallel (
                        follow(follower, park()),
                        ivy.pollenOff,
                        ivy.transferOff
                )
        );
    }


    @Override
    public void init () {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(shootStart);
        ivy.init(hardwareMap);
        if (Robot.Infoz.auto == Robot.autos.PUSH_OTHER_BOT) {
            schedule(follow(follower, simplePath0()));
        }
        if (Robot.Infoz.auto == Robot.autos.SHOOT_AND_PUSH) {
            schedule(mediumAuto());
        }
        if (Robot.Infoz.auto == Robot.autos.WAIT_AND_SHOOT) {
            schedule(waitAndShoot());
        }
        if (Robot.Infoz.auto == Robot.autos.THREE_TIP) {
            schedule(threeTip());
        }
        if (Robot.Infoz.auto == Robot.autos.FOUR_SHOOT) {
            schedule(fourShoot());
        }
    }

    public void run () {

    }

    @Override
    public void loop () {
        Scheduler.execute();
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

    public Path parkFromShoot() {
        return Paths.curve(secondShoot, shootToParkCtrl, park3);
    }

    public Path simplePath0() {
        return Paths.line(start, path1).constant(path1);
    }

    public Path startToShoot() { return Paths.line(shootStart, shootPos).constant(shootPos); }

    public Path mediumPath0() {
        return Paths.curve(shootStart, park2Control1, park2Control2, park2).constant(park2);
    }

    //Three Tip
    public Path threeTipPath1() {
        return Paths.curve(start, threeTipPath1Control1, threeTipPath1Control2, threeTipPath1).tangent();
    }

    public Path threeTipPath2() {
        return Paths.curve(threeTipPath1, threeTipPath2Control1, threeTipPath2Control2, threeTipPath2).heading(Interpolator.piecewise().until(0.3052, Interpolator.tangent.reverse()).until(1, Interpolator.linear(threeTipPath2Segment2Start, threeTipPath2Segment2End)));
    }

    public Path threeTipPath3() {
        return Paths.line(threeTipPath2, threeTipPath3).constant(threeTipPath3);
    }

    public Path threeTipPath4() {
        return Paths.curve(threeTipPath3, threeTipPath4Control1, threeTipPath4Control2, threeTipPath4).heading(Interpolator.piecewise().until(0.1, Interpolator.linear(threeTipPath4Segment1Start, threeTipPath4Segment1End)).until(1, Interpolator.tangent));
    }

    public Path threeTipPath5() {
        return Paths.curve(threeTipPath4, threeTipPath5Control1, threeTipPath5).constant(threeTipPath5);
    }

    public Path threeTipPath6() {
        return Paths.line(threeTipPath5, threeTipPath6).tangent();
    }

    public Path threeTipPath7() {
        return Paths.line(threeTipPath6, threeTipPath7).reverseTangent();
    }

    public Path threeTipPath8() {
        return Paths.curve(threeTipPath7, threeTipPath8Control1, threeTipPath8).heading(Interpolator.piecewise().until(0.2, Interpolator.linear(threeTipPath8Segment1Start, threeTipPath8Segment1End)).until(1, Interpolator.tangent.reverse()));
    }

    // Four Shoot Auto
    public Path shoot1() {
        return Paths.line(fourShootStart, shoot1).constant(shoot1);
    }

    public Path flowerIntake1() {
        return Paths.curve(shoot1, flowerIntake1Control1, flowerIntake1).tangent();
    }

    public Path shoot2() {
        return Paths.curve(shoot2Start, shoot2Control1, shoot2Control2, shoot2Control3, shoot2).linear(shoot2Start, shoot2);
    }

    public Path flowerIntake2() {
        return Paths.curve(flowerIntake2Start, flowerIntake2Control1, flowerIntake2).linear(flowerIntake2Start, flowerIntake2);
    }

    public Path shoot3() {
        return Paths.curve(shoot3Start, shoot3Control1, shoot3).linear(shoot3Start, shoot3);
    }

    public Path gardenIntake() {
        return Paths.curve(gardenIntakeStart, gardenIntakeControl1, gardenIntakeControl2, gardenIntake).linear(gardenIntakeStart, gardenIntake);
    }

    public Path shoot4() {
        return Paths.curve(shoot4Start, shoot4Control1, shoot4).linear(shoot4Start, shoot4);
    }

    public Path park() {
        return Paths.curve(parkStart, parkControl1, park).linear(parkStart, park);
    }
}
