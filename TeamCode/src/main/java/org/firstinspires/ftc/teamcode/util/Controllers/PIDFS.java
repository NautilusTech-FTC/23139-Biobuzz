package org.firstinspires.ftc.teamcode.util.Controllers;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class PIDFS {
    private double p = 0, i = 0, d = 0, f = 0, s = 0;

    private double error;
    private double lastError;

    private double target;
    private double lastTarget;

    private double integral;
    private double integralLim = 1;

    private double derivative;

    private double output;

    ElapsedTime timer = new ElapsedTime();

    public PIDFS(double p, double i, double d, double f, double s) {
        setConstants(p, i, d, f, s);
    }

    public PIDFS(PIDConstants constants) {
        setConstants(constants);

    }

    public PIDFS() {}

    public void setConstants(double p, double i, double d, double f, double s) {
        this.p = p;
        this.i = i;
        this.d = d;
        this.f = f;
        this.s = s;
    }

    public void setConstants(PIDConstants constants) {
        this.p = constants.kP;
        this.i = constants.kI;
        this.d = constants.kD;
        this.f = constants.kF;
        this.s = constants.kS;
    }

    public void setTarget(double targetValue) {
        this.target = targetValue;
    }

    public void setIntegralLim(double limit) {
        integralLim = limit;
    }

    public double run(double currentValue) {
        error = target - currentValue;
        derivative = (error - lastError) / timer.seconds();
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

        output = (p * error) + (i * integral) + (d * derivative) + (f * target);
        output += s * Math.signum(output);

        lastError = error;
        lastTarget = target;

        timer.reset();

        return output;
    }
}
