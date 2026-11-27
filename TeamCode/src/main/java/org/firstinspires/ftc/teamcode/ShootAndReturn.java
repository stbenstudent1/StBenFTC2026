package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

// Move forward 1 second, shoot, wait 5 seconds, move backward 1 second
// NOT TESTED
@Autonomous(name = "Shoot and Return", group = "Linear OpMode")
public class ShootAndReturn extends LinearOpMode {
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;
    private DcMotor Launcher = null;
    private DcMotor Intake;
    private boolean auto_finished = false;

    // blehbelhelbhelbh
    public void moveMecanum(double x, double y, double rotation, double speed) {

        // Calculate individual wheel powers
        double frontLeftPower  = y + x + rotation;
        double backLeftPower   = y - x + rotation;
        double frontRightPower = y - x - rotation;
        double backRightPower  = y + x - rotation;

        // Normalize powers so none exceed 1.0
        double maxPower = Math.max(1.0, Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(backLeftPower)),
                Math.max(Math.abs(frontRightPower), Math.abs(backRightPower))
        ));

        // Apply speed and normalized power
        frontLeftDrive.setPower((frontLeftPower / maxPower) * speed);
        backLeftDrive.setPower((backLeftPower / maxPower) * speed);
        frontRightDrive.setPower((frontRightPower / maxPower) * speed);
        backRightDrive.setPower((backRightPower / maxPower) * speed);
    }

    // easy to use
    public void driveDirection(String direction, double speed, long time) {

        double x = 0;
        double y = 0;

        switch (direction.toLowerCase()) {

            case "forward":
                y = 1;
                break;

            case "backward":
                y = -1;
                break;

            case "left":
                x = -1;
                break;

            case "right":
                x = 1;
                break;

            case "forward_left":
                x = -1;
                y = 1;
                break;

            case "forward_right":
                x = 1;
                y = 1;
                break;

            case "backward_left":
                x = -1;
                y = -1;
                break;

            case "backward_right":
                x = 1;
                y = -1;
                break;

            default:
                setAllMotorPower(0);
                return;
        }

        moveMecanum(x, y, 0, speed);

        sleep(time);

        setAllMotorPower(0);
    }

    public void setAllMotorPower(double value)
    {
        frontLeftDrive.setPower(value);
        backLeftDrive.setPower(value);
        frontRightDrive.setPower(value);
        backRightDrive.setPower(value);
    }

    @Override
    public void runOpMode()
    {
        frontLeftDrive = hardwareMap.get(DcMotor.class, "front_left_drive"); // 1 on expansion
        backLeftDrive = hardwareMap.get(DcMotor.class, "back_left_drive"); // 2 on expansion
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive"); // 0 on control hub
        backRightDrive = hardwareMap.get(DcMotor.class, "back_right_drive"); // 1 on control hub
        Intake = hardwareMap.get(DcMotor.class, "intake_main"); // 0 on expansion

        Launcher = hardwareMap.get(DcMotor.class, "launcher"); // 3 on expansion

        Launcher.setDirection(DcMotor.Direction.FORWARD);
        Intake.setDirection(DcMotor.Direction.FORWARD);

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        // Wait for the game to start (driver presses START)f
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        // TEST TOMORROW
        while (opModeIsActive())
        {
            // Run auto until bot returns to base and wait.
            if (!auto_finished) {
                telemetry.addLine("Running Auto...");
                telemetry.update();
                // PHASE 1
                // Move forward
                driveDirection("forward", 0.5, 1000);

                // PHASE 2
                // Rev up launcher
                Launcher.setPower(1);
                sleep(2000);
                // Initiate Intake
                Intake.setPower(1);
                sleep(2000);

                Launcher.setPower(0);
                Intake.setPower(0);

                // FINAL PHASE, test to find real movement time
                driveDirection("left", 1, 1000);
                driveDirection("forward", 1, 2000);

                auto_finished = true;
            } else {
                telemetry.addLine("Auto Finished");
                telemetry.update();
            }
        }
    }
}
