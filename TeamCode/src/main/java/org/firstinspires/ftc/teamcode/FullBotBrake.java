package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

// This is the intake class and functionaity combined with the driving function
// THIS HAS SHOOTING
// FULL FUNCTIONALITY OF THE ROBOT
// This has precise intake controls
@TeleOp(name="FB Precise Brake (COMPETITION READY)", group="Linear OpMode")
public class FullBotBrake extends LinearOpMode {

    // Declare OpMode members for each of the 4 motors and intake.
    private ElapsedTime runtime = new ElapsedTime();
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;
    private DcMotor Launcher_Left = null;
    private DcMotor Launcher_Right = null;
    private DcMotor Intake;

    // Actual intake power that changes gradually
    private double currentIntakePower = 0;

    // How quickly the intake changes power
    private final double intakeRampRate = 0.05;

    // Double 0-1 determining how fast the intake will spin
    private double IntakePowerState = 0.4;
    // Is Intake active, starts false
    private boolean IntakeActive = false;
    private boolean PrecisionMode = false;
    private boolean ReverseIntake = false;

    private boolean LauncherActive = false;

    // Fix for [button]WasReleased being false at startup
    private boolean TrianglePressed = false;
    private boolean SquarePressed = false;
    private boolean CirclePressed = false;
    private boolean aPressed = false;
    private boolean locationLockActive = false;
    public void getReadyToShoot()
    {
        Intake.setPower(0.2);
        sleep(500);
        Intake.setPower(0);
    }

    @Override
    public void runOpMode() {

        frontLeftDrive = hardwareMap.get(DcMotor.class, "front_left_drive"); // 1 on expansion
        backLeftDrive = hardwareMap.get(DcMotor.class, "back_left_drive"); // 2 on expansion
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive"); // 0 on control hub
        backRightDrive = hardwareMap.get(DcMotor.class, "back_right_drive"); // 1 on control hub
        Intake = hardwareMap.get(DcMotor.class, "intake_main"); // 0 on expansion

        Launcher_Left = hardwareMap.get(DcMotor.class, "launcher_left"); // 3 on expansion
        Launcher_Right = hardwareMap.get(DcMotor.class, "launcher_right"); // 2 on control

        Launcher_Left.setDirection(DcMotor.Direction.FORWARD);
        Launcher_Right.setDirection(DcMotor.Direction.REVERSE);

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);
        Intake.setDirection(DcMotor.Direction.FORWARD);

        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            // If location lock is active, ignore inputs, else drive normally
            if(gamepad1.dpad_down)
            {
                if(!locationLockActive)
                {
                    frontLeftDrive.setTargetPosition(frontLeftDrive.getCurrentPosition());
                    backLeftDrive.setTargetPosition(backLeftDrive.getCurrentPosition());
                    frontRightDrive.setTargetPosition(frontRightDrive.getCurrentPosition());
                    backRightDrive.setTargetPosition(backRightDrive.getCurrentPosition());

                    frontLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    backLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    frontRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    backRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);

                    locationLockActive = true;
                }

                frontLeftDrive.setPower(0.5);
                frontRightDrive.setPower(0.5);
                backLeftDrive.setPower(0.5);
                backRightDrive.setPower(0.5);
            }
            else {

                if(locationLockActive)
                {
                    frontLeftDrive.setPower(0);
                    frontRightDrive.setPower(0);
                    backLeftDrive.setPower(0);
                    backRightDrive.setPower(0);

                    frontLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                    backLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                    frontRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                    backRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

                    locationLockActive = false;
                }

                double max;

                // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
                // The variable names are a little misleading sorry im lazy to fix it :P
                double y = -gamepad1.left_stick_y; // y controls FW/BW
                double x = gamepad1.left_stick_x; // x controls strafing
                double rx = gamepad1.right_stick_x; // rx controls spin

                // Mecanum wheel powers
                double frontLeftPower = y + x + rx;
                double frontRightPower = y - x - rx;
                double backLeftPower = y - x + rx;
                double backRightPower = y + x - rx;

                // Normalize wheel powers
                max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
                max = Math.max(max, Math.abs(backLeftPower));
                max = Math.max(max, Math.abs(backRightPower));

                if (max > 1.0) {
                    frontLeftPower /= max;
                    frontRightPower /= max;
                    backLeftPower /= max;
                    backRightPower /= max;
                }

            /*
            frontLeftPower  = gamepad1.x ? 1.0 : 0.0;  // X gamepad
            backLeftPower   = gamepad1.a ? 1.0 : 0.0;  // A gamepad
            frontRightPower = gamepad1.y ? 1.0 : 0.0;  // Y gamepad
            backRightPower  = gamepad1.b ? 1.0 : 0.0;  // B gamepad
            */

                /* Precision mode section */

                // Square toggles precision mode
                if (gamepad1.squareWasPressed() && (gamepad1.squareWasReleased() || !SquarePressed)) {
                    PrecisionMode = !PrecisionMode;
                    SquarePressed = true;
                }


                /* */

                // If precision mode, slow everything to 25% output
                if (PrecisionMode) {
                    frontLeftPower *= 0.25;
                    frontRightPower *= 0.25;
                    backLeftPower *= 0.25;
                    backRightPower *= 0.25;
                }

                // Send calculated power to wheels
                frontLeftDrive.setPower(frontLeftPower);
                frontRightDrive.setPower(frontRightPower);
                backLeftDrive.setPower(backLeftPower);
                backRightDrive.setPower(backRightPower);

                telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
                telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            }

            IntakePowerState = 0.40;

            if(gamepad1.aWasPressed() && (gamepad1.aWasReleased() || !aPressed))
            {
                Intake.setPower(0.2);
                sleep(500);
                Intake.setPower(0);
            }

            /* INTAKE SECTION */

            // Triangle toggles the intake
            if(gamepad1.triangleWasPressed() && (gamepad1.triangleWasReleased() || !TrianglePressed))
            {
                IntakeActive = !IntakeActive;
                TrianglePressed = true;
            }

            // If right bumper held, make intake power 0.2, if right trigger held, make intake power 0.8
            if(gamepad1.right_bumper)
            {
                IntakePowerState = 0.2;
            }
            if(gamepad1.right_trigger_pressed)
            {
                IntakePowerState = 1;
            }

            // REVERSE INTAKE IF RIGHT BUTTON IS PRESSED
            ReverseIntake = !gamepad1.dpad_right;

            // LAUNCHER SECTION
            if(gamepad1.circleWasPressed() && (gamepad1.circleWasReleased() && !CirclePressed))
            {
                LauncherActive = !LauncherActive;
            }

            if(LauncherActive)
            {
                Launcher_Left.setPower(1);
                Launcher_Right.setPower(1);
            } else {
                Launcher_Left.setPower(0);
                Launcher_Right.setPower(0);
            }

            // Experimental
            //Intake target power
            double targetIntakePower = 0;

            if (IntakeActive) {
                targetIntakePower = IntakePowerState;

                if (ReverseIntake) {
                    targetIntakePower = -IntakePowerState;
                }
            }

            // Gradually move current power toward target power.
            if (currentIntakePower < targetIntakePower) {
                currentIntakePower += intakeRampRate;

                if (currentIntakePower > targetIntakePower) {
                    currentIntakePower = targetIntakePower;
                }
            }
            else if (currentIntakePower > targetIntakePower) {
                currentIntakePower -= intakeRampRate;

                if (currentIntakePower < targetIntakePower) {
                    currentIntakePower = targetIntakePower;
                }
            }

            // Apply the gradually changing power
            Intake.setPower(currentIntakePower);

            telemetry.addData("PrecisionMode", PrecisionMode);
            telemetry.addData("IntakeActive", IntakeActive);
            telemetry.addData("IntakeTargetPower", currentIntakePower);
            telemetry.addData("IntakePower", Intake.getPower());

            telemetry.addData("LauncherActive", LauncherActive);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.update();
        }
    }}
