package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Flower {
    final Servo intake;

    private double intakeDown;

    private double intakeUp;

    public Flower(HardwareMap hardwareMap, String intake, Servo.Direction dir) {
        this.intake = hardwareMap.get(Servo.class, intake);
        this.intake.setDirection(dir);
    }

    public void setIntakeDown(double downPos) {
        intakeDown = .25;
    }

    public void setIntakeUp(double upPos) {
        intakeUp = 1;
    }

    public void lift(boolean down, boolean up) {

        if (down && !up) {
            intake.setPosition(1);
        } else if (up && !down) {
            intake.setPosition(.25);
        }
    }
}
