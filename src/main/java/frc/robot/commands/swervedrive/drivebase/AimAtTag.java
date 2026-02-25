// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.swervedrive.drivebase;

import java.util.Optional;
import java.util.function.DoubleSupplier;

import edu.wpi.first.apriltag.AprilTag;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.Constants;
import frc.robot.Constants.LimelightConstants;
import frc.robot.subsystems.LimelightHandler;
import frc.robot.subsystems.swervedrive.SwerveSubsystem;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class AimAtTag extends Command {

  protected Translation2d i_scalar(double coordToReturn, double otherCoord) {
    final double r = Math.sqrt(Math.pow(coordToReturn, 2) 
                             + Math.pow(otherCoord, 2));
    final double scale_factor = Math.pow(
        MathUtil.clamp(r,0,1),
        Constants.OperatorConstants.JOYSTICK_SENSITIVITY_FACTOR);
    return new Translation2d((coordToReturn*scale_factor)/(r+Constants.OperatorConstants.EPISLON)* -1,(otherCoord*scale_factor)/(r+Constants.OperatorConstants.EPISLON)* -1);
  }
  /** 
   * Creates a new AimAtTag. */
  SwerveSubsystem m_drivebase;
  LimelightHandler m_LL;
  CommandXboxController m_Controller;
  int m_targetTagID;
  Timer TagOOBTimer;
  PIDController RotController;
  
  public AimAtTag(SwerveSubsystem drivebase, LimelightHandler LL, CommandXboxController Controller, int tagID) {
    // Use addRequirements() here to declare subsystem dependencies.
    m_drivebase = drivebase;
    m_LL = LL;
    m_Controller = Controller;
    m_targetTagID = tagID;
    RotController = new PIDController(LimelightConstants.ROT_REEF_ALIGNMENT_P, 0.f, 0.f);

    addRequirements(drivebase, LL);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    TagOOBTimer = new Timer();
    TagOOBTimer.start();

    RotController.setSetpoint(0);
    RotController.setTolerance(LimelightConstants.ROT_TOLERANCE_REEF_ALIGNMENT);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Optional<Double> outPut = m_LL.getAngleFromTag(m_targetTagID);
    double rot = 0;
    System.out.println(m_LL.SeesTargetTag(m_targetTagID));
    System.out.println(outPut.isPresent() + " 2");
    if (m_LL.SeesTargetTag(m_targetTagID) && outPut.isPresent()) {
       rot = RotController.calculate(outPut.get());
      System.out.println(rot);
    }
        // m_drivebase.drive(new Translation2d(), rot, true);

    m_drivebase.drive(i_scalar(m_Controller.getLeftY(), m_Controller.getLeftX()), rot, true);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return !m_Controller.b().getAsBoolean();
  }
}
