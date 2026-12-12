package rescue.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import rescue.exceptions.RescueException;
import rescue.io.AppLogger;
import rescue.model.Animal;
import rescue.model.Condition;
import rescue.model.Equipment;
import rescue.model.IncidentStatus;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import rescue.service.IncidentManager;
import rescue.service.RescueCoordinator;
import rescue.service.Validator;
import rescue.exceptions.InvalidTeamException;

/** Console-based menu interface for the Urban Wildlife Rescue Coordination System. */
public class ConsoleMenu {

    private final Scanner scanner;
    private final IncidentManager manager;
    private final RescueCoordinator coordinator;

    public ConsoleMenu(IncidentManager manager, RescueCoordinator coordinator) {
        this(manager, coordinator, new Scanner(System.in));
    }

    public ConsoleMenu(IncidentManager manager, RescueCoordinator coordinator, Scanner scanner) {
        this.manager = manager;
        this.coordinator = coordinator;
        this.scanner = scanner;
    }

    /** Starts the interactive console menu loop until the user chooses to exit. */
    public void start() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ", 0, 12);
            switch (choice) {
                case 1:
                    reportIncident();
                    break;
                case 2:
                    viewIncidents();
                    break;
                case 3:
                    registerTeam();
                    break;
                case 4:
                    viewTeams();
                    break;
                case 5:
                    searchTeams();
                    break;
                case 6:
                    assignTeam();
                    break;
                case 7:
                    updateStatus();
                    break;
                case 8:
                    updateAvailability();
                    break;

                case 9:
                    generateReport();
                    break;
                case 10:
                    demoConcurrentReports();
                    break;
                case 11:
                    demoConcurrentPriorities();
                    break;
                case 12:
                    demoConcurrentSearch();
                    break;
                default:
                    running = false;
            }
        }
    }

    private void showMenu() {
        System.out.println();
        System.out.println(" MAIN MENU ");
        printMenuLine(1, "[Reporter]", "Report an incident");
        printMenuLine(2, "[Coordinator/Team]", "View incidents");
        printMenuLine(3, "[Coordinator]", "Register a rescue team");
        printMenuLine(4, "[Coordinator]", "View rescue teams");
        printMenuLine(5, "[Coordinator]", "Search available teams for an incident");
        printMenuLine(6, "[Coordinator]", "Assign a rescue team");
        printMenuLine(7, "[Rescue Team]", "Update incident status");
        printMenuLine(8, "[Coordinator]", "Update rescue team availability");
        printMenuLine(9, "[Coordinator]", "Generate rescue report");
        printMenuLine(10, "[Concurrency]", "Process multiple incoming reports");
        printMenuLine(11, "[Concurrency]", "Calculate priorities concurrently");
        printMenuLine(12, "[Concurrency]", "Search teams for all pending incidents");
        System.out.println(" 0. Exit");
    }

    private void printMenuLine(int number, String role, String text) {
        System.out.printf("%2d. %-19s %s%n", number, role, text);
    }

    // input helpers

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Exiting.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /** Keeps asking until the typed value is valid for the given field. */
    private String askUntilValid(String prompt, String field) {
        while (true) {
            String text = readLine(prompt);
            try {
                checkField(field, text);
                return text;
            } catch (RescueException e) {
                System.out.println("  Invalid input: " + e.getMessage());
            }
        }
    }

    /** Runs the Validator check for one field. Throws an exception if the value is wrong. */
    private void checkField(String field, String text) throws RescueException {
        switch (field) {
            case "animalType":
                Validator.animalType(text);
                break;
            case "condition":
                Condition.fromString(text);
                break;
            case "count":
                Validator.count(text);
                break;
            case "location":
                Validator.location(text);
                break;
            case "yesNo":
                Validator.yesNo(text);
                break;
            case "contact":
                Validator.contact(text);
                break;
            case "teamId":
                String validId = Validator.teamId(text);
                if (manager.teamExists(validId)) {
                    throw new InvalidTeamException("Team ID " + validId + " already exists.");
                }
                break;
            case "teamMembers":
                Validator.teamMembers(text);
                break;
            case "teamAnimalTypes":
                Validator.teamAnimalTypes(text);
                break;
            case "teamSkills":
                Validator.teamSkills(text);
                break;
            case "maxIncidents":
                Validator.maxIncidents(text);
                break;
            default:
                throw new RescueException("Unknown field: " + field);
        }
    }

    private String shorten(String text, int length) {
        if (text.length() <= length) {
            return text;
        }
        return text.substring(0, length - 2) + "..";
    }

    private void showError(RescueException e) {
        System.out.println("ERROR: " + e.getMessage());
        AppLogger.log("ERROR", e.getClass().getSimpleName() + ": " + e.getMessage());
    }

    // ----- printing -----

    private void printIncidentTable(List<RescueIncident> list) {
        System.out.printf("%-9s %-8s %-10s %-24s %-3s %-6s %-5s %-9s %-19s %-6s%n",
                "ID", "Animal", "Condition", "Location", "No.", "Danger", "Score", "Priority", "Status", "Team");
        for (RescueIncident i : list) {
            System.out.printf("%-9s %-8s %-10s %-24s %-3d %-6s %-5d %-9s %-19s %-6s%n",
                    i.getIncidentId(), i.getAnimal().getType(), i.getAnimal().getCondition(),
                    shorten(i.getLocation(), 24), i.getAnimal().getCount(),
                    i.isImmediateDanger() ? "Yes" : "No", i.getPriorityScore(), i.getPriorityLevel(),
                    i.getStatus(), i.getAssignedTeamId() == null ? "-" : i.getAssignedTeamId());
        }
    }

    private void printIncidentDetails(RescueIncident i) {
        System.out.println("Incident ID        : " + i.getIncidentId());
        System.out.println("Animal             : " + i.getAnimal());
        System.out.println("Location           : " + i.getLocation());
        System.out.println("Immediate danger   : " + (i.isImmediateDanger() ? "Yes" : "No"));
        System.out.println("Special requirements: " + Equipment.joinNames(i.getSpecialRequirements(), ", "));
        System.out.println("Reporter contact   : " + i.getReporterContact());
        System.out.println("Priority           : " + i.getPriorityLevel() + " (score " + i.getPriorityScore() + ")");
        System.out.println("Status             : " + i.getStatus());
        System.out.println("Assigned team      : " + (i.getAssignedTeamId() == null ? "-" : i.getAssignedTeamId()));
        System.out.println("Handling note      : " + i.getAnimal().getHandlingNote());
    }

    private void printTeamTable(List<RescueTeam> list) {
        System.out.printf("%-6s %-22s %-22s %-12s %-8s%n", "ID", "Members", "Animals", "Status", "Workload");
        for (RescueTeam t : list) {
            System.out.printf("%-6s %-22s %-22s %-12s %d/%d%n", t.getTeamId(),
                    shorten(String.join(", ", t.getMembers()), 22), String.join(", ", t.getAnimalTypes()),
                    t.getStatus(), t.getCurrentWorkload(), t.getMaxIncidents());
            System.out.println("       Skills: " + String.join(", ", t.getSkills())
                    + " | Equipment: " + Equipment.joinNames(t.getEquipment(), ", "));
        }
    }

    // menu actions

    /** Use case: Report Incident. */
    private void reportIncident() {
        System.out.println("\n--- Report an Incident ---");
        String type = askUntilValid("Animal type (bird/reptile/mammal): ", "animalType");
        String condition = askUntilValid("Condition (injured/trapped/displaced/abandoned): ", "condition");
        String count = askUntilValid("Number of animals: ", "count");
        String location = askUntilValid("Approximate location: ", "location");
        String danger = askUntilValid("Immediate danger? (yes/no): ", "yesNo");
        String requirements = readLine("Special requirements, separated by commas (or press Enter for none): ");
        String contact = askUntilValid("Reporter contact (phone or e-mail): ", "contact");
        try {
            RescueIncident incident = manager.reportIncident(type, condition, count, location, danger,
                    requirements, contact);
            System.out.println("\nIncident reported successfully.");
            System.out.println("Incident ID : " + incident.getIncidentId());
            System.out.println("Priority    : " + incident.getPriorityLevel() + " (score " + incident.getPriorityScore() + ")");
            System.out.println("Status      : " + incident.getStatus());
        } catch (RescueException e) {
            showError(e);
        }
    }

    /** Use case: View Incident. */
    private void viewIncidents() {
        List<RescueIncident> list = manager.getIncidentsByPriority(manager.getIncidents());
        if (list.isEmpty()) {
            System.out.println("There are no incidents.");
            return;
        }
        System.out.println("\nIncidents (most urgent first):");
        printIncidentTable(list);
        String id = readLine("\nEnter an incident ID to see its details (or press Enter to go back): ");
        if (!id.isEmpty()) {
            try {
                printIncidentDetails(manager.findIncident(id));
            } catch (RescueException e) {
                showError(e);
            }
        }
    }

    /** Use case: Register Rescue Team. */
    private void registerTeam() {
        System.out.println("\n--- Register a Rescue Team ---");
        String id = askUntilValid("Team ID (e.g. T05): ", "teamId");
        String members = askUntilValid("Team members, separated by commas: ", "teamMembers");
        String animals = askUntilValid("Animal categories handled (bird, reptile, mammal): ", "teamAnimalTypes");
        String skills = askUntilValid("Rescue skills, separated by commas (first aid, extraction, relocation, animal care ...): ", "teamSkills");
        String equipment = readLine("Available equipment, separated by commas (or press Enter for none): ");
        String max = askUntilValid("Maximum simultaneous incidents (1-10): ", "maxIncidents");
        String available = askUntilValid("Is the team currently available? (yes/no): ", "yesNo");
        try {
            RescueTeam team = new RescueTeam(Validator.teamId(id), Validator.teamMembers(members),
                    Validator.teamAnimalTypes(animals), Validator.teamSkills(skills),
                    Validator.equipmentList(equipment, ","), Validator.yesNo(available),
                    Validator.maxIncidents(max));
            coordinator.registerTeam(team);
            System.out.println("Team " + team.getTeamId() + " registered successfully.");
        } catch (RescueException e) {
            showError(e);
        }
    }

    private void viewTeams() {
        List<RescueTeam> list = manager.getTeams();
        if (list.isEmpty()) {
            System.out.println("There are no rescue teams.");
            return;
        }
        System.out.println("\nRescue teams:");
        printTeamTable(list);
    }

    /** Use case: Search Available Teams. */
    private void searchTeams() {
        String id = readLine("Enter the incident ID: ");
        try {
            RescueIncident incident = manager.findIncident(id);
            showSuitableTeams(incident);
        } catch (RescueException e) {
            showError(e);
        }
    }

    /** Prints suitable teams. Returns the list so the caller can use it. */
    private List<RescueTeam> showSuitableTeams(RescueIncident incident) {
        Animal animal = incident.getAnimal();
        System.out.println("\nIncident " + incident.getIncidentId() + ": " + animal + " at " + incident.getLocation());
        System.out.println("Looking for: animal type '" + animal.getType() + "', skill '"
                + manager.getRequiredSkill(incident) + "', equipment: "
                + Equipment.joinNames(incident.getSpecialRequirements(), ", "));
        List<RescueTeam> found;
        try {
            found = coordinator.searchAvailableTeams(incident.getIncidentId());
        } catch (RescueException e) {
            showError(e);
            return new ArrayList<RescueTeam>();
        }
        if (found.isEmpty()) {
            System.out.println("No suitable team is available.");
        } else {
            System.out.println("Suitable teams (best first):");
            printTeamTable(found);
        }
        return found;
    }

    /** Use case: Assign Rescue Team. */
    private void assignTeam() {
        List<RescueIncident> pending = manager.getPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("There are no incidents waiting for assignment.");
            return;
        }
        System.out.println("\nIncidents waiting for assignment (most urgent first):");
        printIncidentTable(pending);
        String incidentId = readLine("\nEnter the incident ID to assign (or press Enter to cancel): ");
        if (incidentId.isEmpty()) {
            return;
        }
        try {
            RescueIncident incident = manager.findIncident(incidentId);
            List<RescueTeam> found = showSuitableTeams(incident);
            if (found.isEmpty()) {
                System.out.println("The incident stays in PENDING_ASSIGNMENT until a suitable team is free.");
                return;
            }
            String teamId = readLine("\nEnter the team ID to assign (or press Enter to cancel): ");
            if (teamId.isEmpty()) {
                return;
            }
            coordinator.assignTeam(incident.getIncidentId(), teamId);
            System.out.println("Team " + teamId.toUpperCase() + " has been assigned to "
                    + incident.getIncidentId() + ". Status is now " + incident.getStatus() + ".");
        } catch (RescueException e) {
            showError(e);
        }
    }

    /** Use case: Update Incident Status. */
    private void updateStatus() {
        String id = readLine("Enter the incident ID: ");
        try {
            RescueIncident incident = manager.findIncident(id);
            System.out.println("Current status of " + incident.getIncidentId() + ": " + incident.getStatus());
            String text = readLine("New status (IN_PROGRESS or COMPLETED): ");
            IncidentStatus newStatus = IncidentStatus.fromString(text);
            manager.updateStatus(id, newStatus);
            System.out.println("Status updated to " + newStatus + ".");
        } catch (RescueException e) {
            showError(e);
        }
    }

    /** Use case: Generate Rescue Report. */
    private void generateReport() {
        try {
            List<String> lines = coordinator.generateReport();
            System.out.println();
            for (String line : lines) {
                System.out.println(line);
            }
            System.out.println("\nThe report was saved to rescue_report.txt");
        } catch (RescueException e) {
            showError(e);
        }
    }

    // concurrency demonstrations

    private void demoConcurrentReports() {
        System.out.println("\nThis will submit 5 sample reports at the same time (2 of them are invalid on purpose).");
        String answer = readLine("Continue? (yes/no): ");
        if (!answer.equalsIgnoreCase("yes") && !answer.equalsIgnoreCase("y")) {
            return;
        }
        List<String[]> reports = new ArrayList<String[]>();
        reports.add(new String[]{"bird", "injured", "2", "Duplication Road Colombo 04", "yes", "animal carrier", "0771112223"});
        reports.add(new String[]{"mammal", "trapped", "1", "Construction site Nugegoda", "yes", "climbing equipment", "0712223334"});
        reports.add(new String[]{"reptile", "displaced", "1", "Garden in Kandy", "no", "", "0723334445"});
        reports.add(new String[]{"fish", "injured", "1", "Beira Lake", "no", "", "0734445556"});
        reports.add(new String[]{"mammal", "abandoned", "3", "", "no", "animal carrier", "0745556667"});
        List<String> results = manager.processReportsConcurrently(reports);
        System.out.println();
        for (String line : results) {
            System.out.println(line);
        }
    }

    private void demoConcurrentPriorities() {
        try {
            System.out.println("\nCalculating the priority of every incident (one thread per incident)...");
            for (String line : manager.calculatePrioritiesConcurrently()) {
                System.out.println(line);
            }
        } catch (RescueException e) {
            showError(e);
        }
    }

    private void demoConcurrentSearch() {
        System.out.println("\nSearching teams for all pending incidents (one thread per incident)...");
        List<String> lines = manager.searchTeamsForPendingConcurrently();
        if (lines.isEmpty()) {
            System.out.println("There are no pending incidents.");
        }
        for (String line : lines) {
            System.out.println(line);
        }
    }

    /**
     * Use case: Update Rescue Team Availability
     */
    private void updateAvailability(){
        List<RescueTeam> list = manager.getTeams();
        if (list.isEmpty()) {
            System.out.println("There are no rescue teams.");
            return;
        }
        System.out.println("\nRescue Team");
        printTeamTable(list);
        String teamId = readLine("\nEnter the team ID to update (or press Enter to cancel): ");
        if (teamId.isEmpty()) {
            return;
        }
        try{
            RescueTeam team = manager.findTeam(teamId);
            System.out.println("Current status of " + team.getTeamId() + ": " + team.getStatus()
                    + " (workload " + team.getCurrentWorkload() + "/" + team.getMaxIncidents() + ")");
            String availableText = askUntilValid("Set team available for duty? (yes/no): ", "yesNo");
            boolean available = Validator.yesNo(availableText);
            coordinator.updateTeamAvailability(team.getTeamId(), available);
            System.out.println("Team " + team.getTeamId() + " status is now " + team.getStatus() + ".");
        } catch (RescueException e) {
            showError(e);
        }
    }
}
