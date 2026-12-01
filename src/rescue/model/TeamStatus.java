package rescue.model;

import rescue.exceptions.InvalidTeamException;

public enum TeamStatus {
    AVAILABLE, ASSIGNED, UNAVAILABLE;

    public static TeamStatus fromString(String text) throws InvalidTeamException {
        if (text != null){
            for (TeamStatus t : TeamStatus.values()) {
                if (t.name().equalsIgnoreCase(text.trim())) {
                    return t;
                }
            }
        }
        throw new InvalidTeamException("Invalid Team Status '" + text + "'.");
    }
}
