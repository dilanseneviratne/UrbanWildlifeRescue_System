package rescue.model;

import rescue.exceptions.RescueException;

import java.util.ArrayList;
import java.util.List;

public class RescueIncident {
    private final String incidentId;
    private final Animal animal;
    private final String location;
    private final boolean immediateDanger;
    private final List<Equipment> specialRequirements;
    private final String reporterContact;
    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private RescueTeam assignedTeam;

    public RescueIncident(String incidentId, Animal animal, String location, boolean immediateDanger,
                          List<Equipment> specialRequirements, String reporterContact) throws RescueException {
        this(incidentId, animal, location, immediateDanger, specialRequirements, reporterContact,
                0, PriorityLevel.LOW, IncidentStatus.PENDING_ASSIGNMENT, null);
    }

    public RescueIncident(String incidentId, Animal animal, String location, boolean immediateDanger,
                          List<Equipment> specialRequirements, String reporterContact,
                          int priorityScore, PriorityLevel priorityLevel, IncidentStatus status,
                          RescueTeam assignedTeam) throws  RescueException {
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new RescueException("IncidentId is null or empty");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new RescueException("Location is missing");
        }
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location.trim();
        this.immediateDanger = immediateDanger;
        this.specialRequirements = new ArrayList<Equipment>(specialRequirements);
        this.reporterContact = reporterContact;
        this.priorityScore = priorityScore;
        this.priorityLevel = priorityLevel;
        this.status = status;
        this.assignedTeam = assignedTeam;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<Equipment> getSpecialRequirements() {
        return specialRequirements;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public synchronized int getPriorityScore() {
        return priorityScore;
    }

    public synchronized PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public synchronized void setPriority(int score, PriorityLevel level) {
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public synchronized RescueTeam getAssignedTeam() {
        return  assignedTeam;
    }

    public synchronized  void setAssignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public synchronized String getAssignedTeamId(){
        if (assignedTeam == null) {
            return null;
        }
        return  assignedTeam.getTeamId();
    }

    public String toString() {
        return incidentId + " | " + animal + " | " + location + " | " + priorityLevel
                + " (" + priorityScore + ") | " + status;
    }
}
