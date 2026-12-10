public final class IdValidator {

    public static final String REQUIRED_PREFIX = "02000";

    private IdValidator() {
    }

    public static boolean isValid(String id) {
        return id != null && id.startsWith(REQUIRED_PREFIX) && onlyDigits(id);
    }

    public static void validate(String id) throws InvalidStudentIdException {
        if (!isValid(id)) {
            throw new InvalidStudentIdException(
                    "Invalid student ID. It must start with " + REQUIRED_PREFIX
                            + " and have digits only.");
        }
    }

    public static void validate(String id, String voterName) throws InvalidStudentIdException {
        try {
            validate(id);
        } catch (InvalidStudentIdException e) {
            throw new InvalidStudentIdException("Sorry, " + voterName + ". " + e.getMessage());
        }
    }

    private static boolean onlyDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
