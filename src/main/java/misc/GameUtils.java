package misc;

import java.util.Optional;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;


public class GameUtils {
    private static Optional<Alliance> m_Alliance;

    public GameUtils() {
        m_Alliance = DriverStation.getAlliance(); // only needs to be ran once
    }

    // def not needed but just incase
    public static Optional<Alliance> UpdateAlliance() {
        return DriverStation.getAlliance();
    }
}
