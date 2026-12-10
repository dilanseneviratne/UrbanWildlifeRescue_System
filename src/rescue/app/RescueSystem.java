/*
 * CM2601 - Object Oriented Development
 * Individual Coursework: Urban Wildlife Rescue Coordination System
 *
 * Student Name : [Your full name]
 * RGU ID       : [Your RGU ID]
 *
 * PROJECT STRUCTURE (src folder)
 *   rescue.app         - RescueSystem (main entry point)
 *   rescue.ui          - ConsoleMenu (console user interface and menu loop)
 *   rescue.model       - Animal (abstract), Bird, Reptile, Mammal, Equipment, RescueIncident,
 *                        RescueTeam and the enums Condition, PriorityLevel, IncidentStatus, TeamStatus
 *   rescue.service     - RescueCoordinator, PriorityCalculator, TeamMatcher, IncidentManager,
 *                        Validator
 *   rescue.concurrency - ReportProcessor, PriorityTask, TeamSearchTask
 *   rescue.io          - FileManager (CSV and report files), AppLogger
 *   rescue.exceptions  - RescueException and its sub classes
 *
 * HOW TO RUN (from the project folder, Java 8 or later)
 *   Windows : dir /s /b src\*.java > sources.txt
 *             javac -d out @sources.txt
 *             java -cp out rescue.app.RescueSystem
 *   Linux/Mac: javac -d out $(find src -name "*.java")
 *              java -cp out rescue.app.RescueSystem
 *   (or open the folder in IntelliJ / Eclipse / NetBeans and run RescueSystem)
 *
 * FILES USED (created in the folder where the program is started)
 *   incidents.csv      - all incidents (loaded at start, saved after every change)
 *   teams.csv          - all rescue teams (loaded at start, saved after every change)
 *   rescue_report.txt  - report of completed and pending incidents
 *   rescue_system.log  - simple log of what the system did
 * If incidents.csv or teams.csv does not exist, a small sample file is created.
 */
package rescue.app;

import rescue.exceptions.FileOperationException;
import rescue.io.AppLogger;
import rescue.io.FileManager;
import rescue.service.IncidentManager;
import rescue.service.RescueCoordinator;
import rescue.ui.ConsoleMenu;

import java.io.IOException;

public class RescueSystem {

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager(new FileManager());
        RescueCoordinator coordinator = new RescueCoordinator("Coordinator", manager);

        System.out.println("  URBAN WILDLIFE RESCUE COORDINATION SYSTEM");
        try {
            for (String message : manager.loadData()) {
                System.out.println(message);
            }
        } catch (FileOperationException | IOException e) {
            System.out.println("ERROR: " + e.getMessage());
            System.out.println("The system will start with no data.");
            AppLogger.log("ERROR", e.getMessage());
        }

        ConsoleMenu menu = new ConsoleMenu(manager, coordinator);
        menu.start();
        System.out.println("All data has been saved. Goodbye.");
    }
}
