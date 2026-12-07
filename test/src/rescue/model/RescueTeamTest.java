package rescue.model;

import org.junit.Test;
import rescue.TestData;
import rescue.exceptions.InvalidTeamException;
import rescue.exceptions.TeamUnavailableException;

import java.util.List;

import static org.junit.Assert.*;

/**
 * unit test for rescue team: workload, availability and equipment.
 * */
public class RescueTeamTest {
    /**
     * UT-01: taking an incident adds one to the workload and sets the status to ASSIGNED.
     * */
    @Test
    public void takeIncidentIncreaseWorkload() throws Exception{
        RescueTeam team = TestData.team("T10", TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment(), true, 2);
        team.takeIncident();
        assertEquals(1, team.getCurrentWorkload());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertTrue(team.isAvailable());
    }

    /**
     * UT-02: a team that is already full cannot take another incident.
     */
    @Test(expected = TeamUnavailableException.class)
    public void fullTeamCannotTakeIncident() throws  Exception{
        RescueTeam team = TestData.team("T10", TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment(), true, 1);
        team.takeIncident();
        team.takeIncident(); //workload must be 2/1
    }

    /**
     * UT-03: an UNAVAILABLE team cannot take an incident
     */
    @Test(expected = TeamUnavailableException.class)
    public void unavailableTeamCannotTakeIncident() throws  Exception{
        RescueTeam team = TestData.team("T10", TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment(), false, 2);
        team.takeIncident();
    }

    /**
     * UT-04: finishing the only incident makes the team AVAILABLE again
     */
    @Test
    public void finishIncidentFreeTeam() throws  Exception{
        RescueTeam team = TestData.team("T10", TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment(), true, 2);
        team.takeIncident();
        team.finishIncident();
        assertEquals(0, team.getCurrentWorkload());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
    }

    /**
     * UT-05: the team reports exactly which equipment is missing.
     */
    @Test
    public void missingEquipmentIsFound() throws Exception {
        RescueTeam team = TestData.team("T10", TestData.list("mammal"), TestData.list("extraction"),
                TestData.equipment("net"), true, 2);
        List<Equipment> missing = team.getMissingEquipment(TestData.equipment("net", "climbing equipment"));
        assertEquals(1, missing.size());
        assertEquals("climibing equipment", missing.get(0).getName());
        assertFalse(team.hasEquipment(TestData.equipment("net", "climbing equipment")));
    }

    /**
     * UT-06: a team with no member is rejected.
     */
    @Test(expected = InvalidTeamException.class)
    public void teamWithoutMembersIsInvalid() throws Exception {
        new RescueTeam("T10", TestData.list(), TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment(), true, 2);
    }

    /**
     * UT-07: a team with an unknown animal category is rejected
     */
    @Test(expected = InvalidTeamException.class)
    public void teamWithInvalidAnimalTypeIsInvalid() throws Exception {
        TestData.team("T10", TestData.list("fish"), TestData.list("first aid"),
                TestData.equipment(), true, 2);
    }
}
