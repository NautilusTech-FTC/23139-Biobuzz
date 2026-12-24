package org.firstinspires.ftc.teamcode.util.Controllers;

import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * PD controller that swaps constants when the error gets below a threshold.
 */
public class DualPD {
    private double kp0, kd0;
    private double kp1, kd1;

    private double threshold; //point where we switch to the more precise controller

    private double lastError;
    private double target;
    private double lastTarget;

    ElapsedTime timer = new ElapsedTime();


    public DualPD(double kp0, double kd0, double kp1, double kd1, double threshold) {
        setConstants(kp0, kd0, kp1, kd1, threshold);
    }

    public DualPD(PIDConstants ctrl0, PIDConstants ctrl1, double threshold) {
        setConstants(ctrl0, ctrl1, threshold);
    }

    public void setConstants(double kp0, double kd0, double kp1, double kd1, double threshold) {
        this.kp0 = kp0;
        this.kd0 = kd0;
        this.kp1 = kp1;
        this.kd1 = kd1;
        this.threshold = threshold;
    }

    public void setConstants(PIDConstants ctrl0, PIDConstants ctrl1, double threshold) {
        this.kp0 = ctrl0.kP;
        this.kd0 = ctrl0.kD;
        this.kp1 = ctrl1.kP;
        this.kd1 = ctrl1.kD;
        this.threshold = threshold;
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public double run(double value) {
        double error = target - value;
        double derivative = (error - lastError) / timer.seconds();

        double output = (Math.abs(error) > threshold) ?
                (kp0 * error) + (kd0 * derivative):
                (kp1 * error) + (kd1 * derivative);

        lastError = error;
        lastTarget = target;

        timer.reset();

        return output;
    }



}
