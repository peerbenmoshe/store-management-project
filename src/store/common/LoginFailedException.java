package store.common;

/** Thrown when a login is refused. */
public class LoginFailedException extends StoreException {

    /**
     * Creates the exception.
     *
     * @param message a full sentence for the user; the client prints it as is
     */
    public LoginFailedException(String message) {
        super(message);
    }
}
