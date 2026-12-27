package org.firstinspires.ftc.teamcode.util.Controllers;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

public class PID {

    private double p;
    private double i;
    private double d;

    private double lastError;

    private double target;
    private double lastTarget;

    private double integral;
    private double integralLim = 1;

    ElapsedTime timer = new ElapsedTime();

    public PID(double p, double i, double d) {
        setConstants(p,i,d);
    }

    public PID(PIDConstants constants) {
        setConstants(constants);
    }

    public PID() {}

    public void setConstants(double p, double i, double d) {
        this.p = p;
        this.i = i;
        this.d = d;
    }

    public void setConstants(PIDConstants constants) {
        this.p = constants.kP;
        this.i = constants.kI;
        this.d = constants.kD;
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public void setIntegralLim(double limit) {
        integralLim = limit;
    }

    public double run(double value) {
        double error = target - value;
        double derivative = (error - lastError) / timer.seconds();
        integral = integral + (error * timer.seconds());

        if (integral > integralLim) {
            integral = integralLim;
        }
        if (integral < -integralLim) {
            integral = -integralLim;
        }

        if (target != lastTarget) {
            integral = 0;
        }

        double output = (p * error) + (i * integral) + (d * derivative);

        lastError = error;
        lastTarget = target;

        timer.reset();

        return output;
    }

}
