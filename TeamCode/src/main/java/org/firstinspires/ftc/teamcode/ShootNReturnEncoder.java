package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Autonomous(name = "Shoot Return ACTIVE ENCODER (COMPETITION READY)", group = "Linear OpMode")
public class ShootNReturnEncoder extends LinearOpMode {
    private DcMotorEx frontLeftDrive = null;
    private DcMotorEx backLeftDrive = null;
    private DcMotorEx frontRightDrive = null;
    private DcMotorEx backRightDrive = null;
    private DcMotorEx Launcher_Left = null;
    private DcMotorEx Launcher_Right = null;
    private DcMotorEx Intake;
    private boolean auto_finished = false;
    private boolean brakes_engaged = false;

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
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "front_left_drive"); // 1 on expansion
        backLeftDrive = hardwareMap.get(DcMotorEx.class, "back_left_drive"); // 2 on expansion
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "front_right_drive"); // 0 on control hub
        backRightDrive = hardwareMap.get(DcMotorEx.class, "back_right_drive"); // 1 on control hub
        Intake = hardwareMap.get(DcMotorEx.class, "intake_main"); // 0 on expansion

        Launcher_Left = hardwareMap.get(DcMotorEx.class, "launcher_left"); // 3 on expansion
        Launcher_Right = hardwareMap.get(DcMotorEx.class, "launcher_right"); // 2 on control

        Launcher_Left.setDirection(DcMotor.Direction.FORWARD);
        Launcher_Right.setDirection(DcMotor.Direction.REVERSE);

        Intake.setDirection(DcMotor.Direction.FORWARD);

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        // Wait for the game to start (driver presses START)f
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        // TEST pls
        while (opModeIsActive())
        {
            // Run auto until bot returns to base and wait.
            if (!auto_finished) {
                telemetry.addLine("Running Auto...");
                telemetry.update();
                // PHASE 1
                // Move forward
                driveDirection("backward", 0.5, 750);

                // PHASE 2
                // Rev up launcher
                Launcher_Left.setPower(0.8);
                Launcher_Right.setPower(0.8);
                sleep(2000);
                // Initiate Intake
                Intake.setPower(-0.2);
                sleep(4000);

                // Stop Intake & Launcher
                Launcher_Left.setPower(0);
                Launcher_Right.setPower(0);
                Intake.setPower(0);

                // FINAL PHASE, test to find real movement time
                driveDirection("right", 1, 1000);
                driveDirection("backward", 1, 1000);

                auto_finished = true;

                // Output velocity to find optimal velocity
                telemetry.addData("LLeft Velocity: ", Launcher_Left.getVelocity());
                telemetry.addData("LRight Velocity: ", Launcher_Right.getVelocity());
                telemetry.update();
            } else {
                if(!brakes_engaged) {
                    frontLeftDrive.setTargetPosition(frontLeftDrive.getCurrentPosition());
                    backLeftDrive.setTargetPosition(backLeftDrive.getCurrentPosition());
                    frontRightDrive.setTargetPosition(frontRightDrive.getCurrentPosition());
                    backRightDrive.setTargetPosition(backRightDrive.getCurrentPosition());

                    frontLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    backLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    frontRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    backRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                }

                // Brake after auto
                frontLeftDrive.setPower(1);
                frontRightDrive.setPower(1);
                backLeftDrive.setPower(1);
                backRightDrive.setPower(1);

                telemetry.addLine("Auto Finished");
                telemetry.update();
            }
        }
    }
}
