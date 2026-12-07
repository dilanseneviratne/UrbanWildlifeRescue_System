package rescue.service;

import org.junit.Before;
import org.junit.Test;
import rescue.TestData;
import rescue.model.Condition;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * for team matching
 */
public class TeamMatcherTest {

    private final TeamMatcher matcher = new TeamMatcher();
    private RescueIncident injuredMammal;

    @Before
    public void setUp() throws Exception {
        injuredMammal = TestData.incident("INC-T1", "mammal", Condition.INJURED, 1, "Kandy", false,
                TestData.equipment("animal carrier"));
    }

    /**
     * UT-22: each animal condition needs the right rescue skill
     */
    @Test
    public void requiredSkillForCondition() {
        assertEquals("first aid", matcher.getRequiredSkill(Condition.INJURED));
        assertEquals("extraction", matcher.getRequiredSkill(Condition.TRAPPED));
        assertEquals("relocation", matcher.getRequiredSkill(Condition.DISPLACED));
        assertEquals("animal care", matcher.getRequiredSkill(Condition.ABANDONED));
    }

    /**
     * UT-23: a team that passes all 4 checks is suitable
     */
    @Test
    public void teamPassingAllChecksSuitable() throws Exception {
        RescueTeam team = TestData.team("T10", TestData.list("mammal"), TestData.list("first aid"),
                TestData.equipment("animal carrier"), true, 2);
        assertTrue(matcher.isSuitable(team, injuredMammal));
    }

    /**
     * UT-24: a team that does not handle the animal type is not suitable
     */
    @Test
    public void wrongAnimalTypeNotSuitable() throws  Exception {
        RescueTeam team = TestData.team("T10", TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment("animal carrier"), true, 2);
        assertFalse(matcher.isSuitable(team, injuredMammal));
    }

    /**
     * UT-25: A team which does not have the required skill set is not suitable.
     */
    @Test
    public void missingSkillSetNotSuitable() throws  Exception {
        RescueTeam team = TestData.team("T10", TestData.list("mammal"), TestData.list("extraction"),
                TestData.equipment("animal carrier"), true, 2);
        assertFalse(matcher.isSuitable(team, injuredMammal));
    }

    /**
     * UT-26: a team without the required equipment is not suitable
     */
    @Test
    public void missingEquipmentIsNotSuitable() throws   Exception {
        RescueTeam team = TestData.team("T10", TestData.list("mammal"), TestData.list("first aid"),
                TestData.equipment("net"), true, 2);
        assertFalse(matcher.isSuitable(team, injuredMammal));
    }

    /**
     * UT-27: an unavailable team is not suitable
     */
    @Test
    public void unavailableTeamNotSuitable() throws   Exception {
        RescueTeam team = TestData.team("T10", TestData.list("mammal"), TestData.list("first aid"),
                TestData.equipment("animal carrier"), false, 2);
        assertFalse(matcher.isSuitable(team, injuredMammal));
    }

    /**
     * UT-28: suitable teams are ranked with the most free capacity first; unsuitable ones are left out.
     */
    @Test
    public void suitableTeamsRankedByFreeCapacity() throws  Exception {
        RescueTeam small = TestData.team("T10", TestData.list("mammal"), TestData.list("first aid"),
                TestData.equipment("animal carrier"), true, 1);
        RescueTeam big = TestData.team("T11", TestData.list("mammal"), TestData.list("first aid"),
                TestData.equipment("animal carrier"), true, 3);
        RescueTeam wrong = TestData.team("T12", TestData.list("bird"), TestData.list("first aid"),
                TestData.equipment("animal carrier"), true, 5);
        List<RescueTeam> teams = new ArrayList<RescueTeam>();
        teams.add(small);
        teams.add(big);
        teams.add(wrong);

        List<RescueTeam> found = matcher.findSuitableTeams(injuredMammal, teams);
        assertEquals(2, found.size());
        assertEquals("T11", found.get(0).getTeamId());;
    }
}
