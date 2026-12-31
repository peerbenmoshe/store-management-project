package store.part_2_auth;

/** The command words for editing and blocking users. They are not in Protocol yet. */
class AuthCommands {
    /** USER_UPDATE|username|password|employeeNumber|admin, the reply is updated. */
    static final String USER_UPDATE = "USER_UPDATE";
    /** USER_BLOCK|username|blocked, the reply is saved. */
    static final String USER_BLOCK = "USER_BLOCK";

    /** Not used: there are only constants. */
    private AuthCommands() {
    }
}