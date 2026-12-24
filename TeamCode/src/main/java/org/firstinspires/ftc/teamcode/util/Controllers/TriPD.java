package org.firstinspires.ftc.teamcode.util.Controllers;

import com.qualcomm.robotcore.util.ElapsedTime;

public class TriPD {
    private double kp0, kd0;
    private double kp1, kd1;
    private double kp2, kd2;

    private double threshold1; //point where we switch to the first more precise controller
    private double threshold2; //point where we switch to the second more precise controller

    private double lastError;
    private double target;
    private double lastTarget;

    ElapsedTime timer = new ElapsedTime();


    public TriPD(double kp0, double kd0, double kp1, double kd1, double kp2, double kd2, double threshold1, double threshold2) {
        setConstants(kp0, kd0, kp1, kd1, kp2, kd2, threshold1, threshold2);
    }

    public TriPD(PIDConstants ctrl0, PIDConstants ctrl1, PIDConstants ctrl2, double threshold1, double threshold2) {
        setConstants(ctrl0, ctrl1, ctrl2, threshold1, threshold2);
    }

    public void setConstants(double kp0, double kd0, double kp1, double kd1, double kp2, double kd2, double threshold1, double threshold2) {
        this.kp0 = kp0;
        this.kd0 = kd0;
        this.kp1 = kp1;
        this.kd1 = kd1;
        this.kp2 = kp2;
        this.kd2 = kd2;
        this.threshold1 = threshold1;
        this.threshold2 = threshold2;
    }

    public void setConstants(PIDConstants ctrl0, PIDConstants ctrl1, PIDConstants ctrl2, double threshold1, double threshold2) {
        this.kp0 = ctrl0.kP;
        this.kd0 = ctrl0.kD;
        this.kp1 = ctrl1.kP;
        this.kd1 = ctrl1.kD;
        this.kp2 = ctrl2.kP;
        this.kd2 = ctrl2.kD;
        this.threshold1 = threshold1;
        this.threshold2 = threshold2;
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public double run(double value) {
        double error = target - value;
        double derivative = (error - lastError) / timer.seconds();

        double output = (Math.abs(error) > threshold1) ?
                (kp0 * error) + (kd0 * derivative):
                    (Math.abs(error) > threshold2) ?
                        (kp1 * error) + (kd1 * derivative):
                        (kp2 * error) + (kd2 * derivative);
        lastError = error;
        lastTarget = target;

        timer.reset();

        return output;
    }
}
