
public class ServerException extends Exception {

    public static final char TypeConnectTimeout = 1;
    public static final char TypeInputTimeout = 2;
    public static final char TypeIncorrectResponseCode = 3;
    public static final char TypeSalt = 4;
    private char type = -1;

    public ServerException(String message, char _type) {
        super(message);
        type = _type;
    }

    public char getType() {
        return type;
    }
}
