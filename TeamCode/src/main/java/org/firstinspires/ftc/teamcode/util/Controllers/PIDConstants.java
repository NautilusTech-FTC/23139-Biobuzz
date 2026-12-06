package org.firstinspires.ftc.teamcode.util.Controllers;

public class PIDConstants {
    public double kP, kI, kD, kF, kS;

    public PIDConstants(double kP, double kI, double kD) {
        setConstants(kP, kI, kD, 0, 0);
    }

    public PIDConstants(double kP, double kI, double kD, double kF) {
        setConstants(kP, kI, kD, kF, 0);
    }
    public PIDConstants(double kP, double kI, double kD, double kF, double kA) {
        setConstants(kP, kI, kD, kF, kA);
    }

    public void setConstants(double kP, double kI, double kD) {
        setConstants(kP, kI, kD, 0, 0);
    }

    public void setConstants(double kP, double kI, double kD, double kF) {
        setConstants(kP, kI, kD, kF, 0);
    }

    public void setConstants(double kP, double kI, double kD, double kF, double kA) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.kF = kF;
        this.kS = kA;
    }
}
