package com.family.mathmod.question;

/** The topics a player can pick from. Questions are in Hebrew, no word problems. */
public enum Topic {
    ADD_SUB("addsub", "חיבור וחיסור"),
    MULT_DIV("multdiv", "לוח הכפל והחילוק"),
    FRACTIONS("fractions", "שברים ואחוזים"),
    GEOMETRY("geometry", "גיאומטריה ומדידות");

    public final String id;
    public final String label;

    Topic(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public static Topic byId(String id) {
        for (Topic t : values()) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }
}
