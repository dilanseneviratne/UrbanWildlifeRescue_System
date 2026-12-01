package rescue.model;

import rescue.exceptions.RescueException;

public enum Condition {
    INJURED, TRAPPED, DISPLACED, ABANDONED;

    public static Condition fromString(String text) throws RescueException {
        if (text != null){
            for (Condition c : Condition.values()) {
                if (c.name().equalsIgnoreCase(text.trim())){
                    return c;
                }
            }
        }
        throw new RescueException("Invalid Condition '" + text + "'. Use injured, trapped, displaced or abandoned.");
    }
}
