package exe3KnockKnock;

public class RuppinRegistrationProtocol implements Protocol {
    private static final int START = 0;
    private static final int REGISTER_OR_LOGIN = 1;
    private static final int NEW_NAME = 2;
    private static final int NEW_PASSWORD = 3;
    private static final int STATUS = 4;
    private static final int YEARS = 5;
    private static final int LOGIN_NAME = 6;
    private static final int LOGIN_PASSWORD = 7;
    private static final int UPDATE = 8;
    private static final int CHANGE_NAME = 9;
    private static final int ENTER_NAME = 10;
    private static final int CHANGE_PASSWORD = 11;
    private static final int ENTER_PASSWORD = 12;
    private static final int CHANGE_YEARS = 13;
    private static final int ENTER_YEARS = 14;
    private static final int FINISHED = 15;

    private int state = START;
    private final ClientRegistry registry;
    private String reservedName;
    private String username;
    private String password;
    private String status;
    private Client currentClient;

    private static final String NAME_ERROR =
            "Name not OK. Username exists. Choose a different name:";
    private static final String PASSWORD_ERROR =
            "Password not OK. Enter a strong password:";
    private static final String ASK_NAME =
            "Do you want to change your username? (yes/no)";
    private static final String ASK_PASSWORD =
            "Do you want to change your password? (yes/no)";
    private static final String ASK_YEARS =
            "Do you want to update your years of study? (yes/no)";
    private static final String DONE =
            "Thanks. Your information has been updated.";

    public RuppinRegistrationProtocol(ClientRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String processInput(String input) {
        switch (state) {
        case START:
            state = REGISTER_OR_LOGIN;
            return "Do you want to register? (yes/no)";
        case REGISTER_OR_LOGIN:
            if (input.equals("yes")) {
                state = NEW_NAME;
                return "Enter a username:";
            }
            state = LOGIN_NAME;
            return "Username:";
        case NEW_NAME:
            if (!registry.reserveName(input)) return NAME_ERROR;
            reservedName = input;
            state = NEW_PASSWORD;
            return "Checking name... OK. Enter a strong password:";
        case NEW_PASSWORD:
            if (!isStrongPassword(input)) return PASSWORD_ERROR;
            password = input;
            state = STATUS;
            return "Password accepted. What is your academic status? "
                    + "(student/teacher/other)";
        case STATUS:
            status = input;
            state = YEARS;
            return "How many years have you been at Ruppin?";
        case YEARS:
            registry.register(new Client(reservedName, password, status,
                    Integer.parseInt(input)));
            reservedName = null;
            return finish("Registration complete.");
        case LOGIN_NAME:
            username = input;
            state = LOGIN_PASSWORD;
            return "Password:";
        case LOGIN_PASSWORD:
            currentClient = registry.authenticate(username, input);
            if (currentClient == null) {
                state = LOGIN_NAME;
                return "Incorrect username or password. Username:";
            }
            state = UPDATE;
            return registry.describe(currentClient)
                    + " Do you want to update your information? (yes/no)";
        case UPDATE:
            if (input.equals("no")) return finish("Bye.");
            state = CHANGE_NAME;
            return ASK_NAME;
        case CHANGE_NAME:
            if (input.equals("yes")) {
                state = ENTER_NAME;
                return "Enter new username:";
            }
            state = CHANGE_PASSWORD;
            return ASK_PASSWORD;
        case ENTER_NAME:
            if (!registry.changeUsername(currentClient, input)) return NAME_ERROR;
            state = CHANGE_PASSWORD;
            return "Username updated successfully. " + ASK_PASSWORD;
        case CHANGE_PASSWORD:
            if (input.equals("yes")) {
                state = ENTER_PASSWORD;
                return "Enter new password:";
            }
            state = CHANGE_YEARS;
            return ASK_YEARS;
        case ENTER_PASSWORD:
            if (!isStrongPassword(input)) return PASSWORD_ERROR;
            registry.changePassword(currentClient, input);
            state = CHANGE_YEARS;
            return "Password updated successfully. " + ASK_YEARS;
        case CHANGE_YEARS:
            if (input.equals("no")) return finish(DONE);
            state = ENTER_YEARS;
            return "Enter number of years:";
        case ENTER_YEARS:
            registry.changeYears(currentClient, Integer.parseInt(input));
            return finish("Years of study updated successfully. " + DONE);
        default:
            return "Bye.";
        }
    }

    private boolean isStrongPassword(String value) {
        if (value.length() < 9) return false;
        boolean upper = false, lower = false, digit = false;
        for (char c : value.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            if (Character.isLowerCase(c)) lower = true;
            if (Character.isDigit(c)) digit = true;
        }
        return upper && lower && digit;
    }

    private String finish(String message) {
        state = FINISHED;
        return message;
    }

    @Override
    public boolean isFinished() {
        return state == FINISHED;
    }

    @Override
    public void close() {
        if (reservedName != null) {
            registry.releaseName(reservedName);
            reservedName = null;
        }
    }
}
