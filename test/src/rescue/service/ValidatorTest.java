package rescue.service;

import org.junit.Test;
import rescue.exceptions.InvalidAnimalTypeException;
import rescue.exceptions.InvalidTeamException;
import rescue.exceptions.MissingLocationException;
import rescue.exceptions.RescueException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * for input validation
 */
public class ValidatorTest {

    /**
     * UT-14: an animal type that is not bird/reptile/mamal is rejected
     */
    @Test(expected = InvalidAnimalTypeException.class)
    public void invalidAnimalTypeIsRejected() throws Exception {
        Validator.animalType("fish");
    }

    /**
     * UT-15: a valid animal type is accepted, ignoring spaces and capital letters
     */
    @Test
    public void validAnimalTypeIsCleaned() throws  Exception {
        assertEquals("bird", Validator.animalType("Bird"));
    }

    /**
     * UT-16: an empty location is rejected
     */
    @Test(expected = MissingLocationException.class)
    public void emptyLocationIsRejected() throws  Exception {
        Validator.location("   ");
    }

    /**
     * UT-17: the number of animals must be a whole number
     */
    @Test(expected = RescueException.class)
    public void nonNumericCountIsRejected() throws   Exception {
        Validator.count("abc");
    }

    /**
     * UT-18: the number of animals must be at least 1.
     */
    @Test(expected = RescueException.class)
    public void zeroCountIsRejected() throws Exception {
        Validator.count("0");
    }

    /** UT-19: a phone number or an e-mail address is a valid contact. */
    @Test
    public void validContactsAreAccepted() throws Exception {
        assertEquals("077 123 4567", Validator.contact("077 123 4567"));
        assertEquals("sam@mail.com", Validator.contact("sam@mail.com"));
    }

    /** UT-20: text that is neither a phone number nor an e-mail address is rejected. */
    @Test(expected = RescueException.class)
    public void invalidContactIsRejected() throws Exception {
        Validator.contact("12ab");
    }

    /** UT-21: a team ID that is too short or has lowercase letters is rejected; a valid uppercase one is accepted. */
    @Test
    public void teamIdRules() throws Exception {
        assertEquals("T05", Validator.teamId("T05"));
        boolean rejected = false;
        try {
            Validator.teamId("T");
        } catch (InvalidTeamException e) {
            rejected = true;
        }
        assertTrue(rejected);

        boolean lowercaseRejected = false;
        try {
            Validator.teamId("t05");
        } catch (InvalidTeamException e) {
            lowercaseRejected = true;
        }
        assertTrue(lowercaseRejected);
    }
}
