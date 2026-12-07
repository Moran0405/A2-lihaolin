/**
 * Small, shared validation helpers (used by every class that creates park
 * objects).
 *
 * <p>Keeping the checks in one place means an object can never be built in an
 * invalid state, and the same error messages are used everywhere. The checks
 * also refuse the comma character in free text: the Part 7 backup file is
 * comma separated, so forbidding the delimiter keeps that format lossless
 * without needing escape characters.</p>
 */
final class Validation {

    /** Youngest and oldest age the park accepts. */
    static final int MIN_AGE = 0;
    static final int MAX_AGE = 120;

    private Validation() {
        // utility class: never instantiated
    }

    /**
     * @param value the value to check
     * @param label name used in the error message, e.g. "Visitor id"
     * @return the value, once proven to be digits only and positive
     * @throws IllegalArgumentException when the value is not a positive number
     */
    static String requireId(String value, String label) {
        if (value == null || !value.matches("\\d+")) {
            throw new IllegalArgumentException(label + " must contain digits only, but was '" + value + "'");
        }
        if (value.chars().allMatch(digit -> digit == '0')) {
            throw new IllegalArgumentException(label + " must be positive, but was '" + value + "'");
        }
        return value;
    }

    /**
     * @return the trimmed text, proven to be non-blank and free of commas and
     *         line breaks
     * @throws IllegalArgumentException when the text is blank or malformed
     */
    static String requireText(String value, String label) {
        if (value == null) {
            throw new IllegalArgumentException(label + " must not be null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(label + " must not be blank");
        }
        if (trimmed.indexOf(',') >= 0 || trimmed.indexOf('\n') >= 0 || trimmed.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(label + " must not contain a comma or a line break: '" + trimmed + "'");
        }
        return trimmed;
    }

    /**
     * @return the age, once proven to be inside {@link #MIN_AGE}..{@link #MAX_AGE}
     * @throws IllegalArgumentException when the age is not sensible
     */
    static int requireAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE + ", but was " + age);
        }
        return age;
    }

    /**
     * @return the same object, after proving it is not null
     * @throws IllegalArgumentException when the object is null
     */
    static <T> T requireNotNull(T value, String label) {
        if (value == null) {
            throw new IllegalArgumentException(label + " must not be null");
        }
        return value;
    }
}
