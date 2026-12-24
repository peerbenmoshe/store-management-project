package store.common;

/**
 * The job of an employee in a branch (requirement 8).
 * <p>
 * Owner: TeamMember#3. The values are fixed by the Team API.
 * The roles differ only by what they are allowed to do, and that is checked by
 * TeamMember#2's Permissions, so an enum is enough (team plan, Part 3 step 1).
 */
public enum Role {
    /** Shift manager: manages employees in the branch, sees reports, may join chats. */
    SHIFT_MANAGER("Shift manager"),
    /** Cashier. */
    CASHIER("Cashier"),
    /** Seller. */
    SELLER("Seller");

    private final String displayName;

    /** @param displayName the name shown to users */
    Role(String displayName) {
        this.displayName = displayName;
    }

    /** @return a readable name, for example "Shift manager" */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Turns text such as "cashier" or " SHIFT_MANAGER " into a Role.
     *
     * @param text the role name typed by a user or read from a file
     * @return the matching role
     * @throws InvalidInputException if the text is not one of the three roles
     */
    public static Role parse(String text) throws InvalidInputException {
        if (text != null) {
            String t = text.trim().toUpperCase().replace(' ', '_');
            for (Role r : values()) {
                if (r.name().equals(t)) return r;
            }
        }
        throw new InvalidInputException("Role must be SHIFT_MANAGER, CASHIER or SELLER.");
    }
}
