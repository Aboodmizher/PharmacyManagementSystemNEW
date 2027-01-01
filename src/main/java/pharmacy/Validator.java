package pharmacy;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * All input validation rules in one place. Every method returns {@code null} when the value is valid,
 * otherwise a short message that is shown to the user.
 */
public final class Validator {

    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]*$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^07[789]\\d{7}$");
    private static final Pattern INSURANCE = Pattern.compile("^[A-Za-z0-9-]{5,20}$");
    private static final Pattern MEDICINE = Pattern.compile("^[\\p{L}0-9][\\p{L}0-9 .%()/+-]{1,49}$");
    private static final Pattern INT = Pattern.compile("^\\d{1,6}$");
    private static final Pattern MONEY = Pattern.compile("^\\d{1,5}(\\.\\d{1,3})?$");
    private static final Pattern PERCENT = Pattern.compile("^\\d{1,2}(\\.\\d{1,2})?$");

    private Validator() { }

    public static String required(String s, String label) {
        return s == null || s.trim().isEmpty() ? label + " is required." : null;
    }

    public static String personName(String s, String label) {
        String r = required(s, label);
        if (r != null) return r;
        s = s.trim();
        if (s.length() < 3 || s.length() > 50) return label + " must be 3 to 50 characters.";
        if (!NAME.matcher(s).matches()) return label + " may contain letters, spaces and . ' - only.";
        return null;
    }

    public static String username(String s) {
        String r = required(s, "Username");
        if (r != null) return r;
        return USERNAME.matcher(s.trim()).matches() ? null
                : "Username must be 4 to 20 characters: letters, digits or underscore.";
    }

    public static String email(String s) {
        String r = required(s, "Email");
        if (r != null) return r;
        s = s.trim();
        return s.length() <= 80 && EMAIL.matcher(s).matches() ? null : "Email address is not valid (example: name@mail.com).";
    }

    public static String optionalEmail(String s) {
        return s == null || s.trim().isEmpty() ? null : email(s);
    }

    public static String phone(String s) {
        String r = required(s, "Phone number");
        if (r != null) return r;
        return PHONE.matcher(s.trim()).matches() ? null : "Phone number must be a Jordanian mobile: 10 digits starting with 077, 078 or 079.";
    }

    public static String password(String s) {
        if (s == null || s.isEmpty()) return "Password is required.";
        if (s.length() < 8 || s.length() > 64) return "Password must be 8 to 64 characters.";
        if (s.contains(" ")) return "Password must not contain spaces.";
        boolean letter = s.chars().anyMatch(Character::isLetter), digit = s.chars().anyMatch(Character::isDigit);
        return letter && digit ? null : "Password must contain at least one letter and one digit.";
    }

    public static String confirm(String pass, String confirm) {
        return pass.equals(confirm) ? null : "Password and confirm password do not match.";
    }

    public static String insurance(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        return INSURANCE.matcher(s.trim()).matches() ? null : "Insurance number must be 5 to 20 letters, digits or '-'.";
    }

    public static String address(String s) {
        String r = required(s, "Address");
        if (r != null) return r;
        return s.trim().length() >= 3 && s.trim().length() <= 100 ? null : "Address must be 3 to 100 characters.";
    }

    public static String maxLength(String s, int max, String label) {
        return s != null && s.length() > max ? label + " must be at most " + max + " characters." : null;
    }

    public static LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    public static String date(String s, String label) {
        String r = required(s, label);
        if (r != null) return r;
        return parseDate(s) == null ? label + " must be a real date in the format YYYY-MM-DD." : null;
    }

    public static String birthDate(String s) {
        String r = date(s, "Date of birth");
        if (r != null) return r;
        LocalDate d = parseDate(s);
        if (d.isAfter(LocalDate.now())) return "Date of birth cannot be in the future.";
        if (d.isBefore(LocalDate.now().minusYears(120))) return "Date of birth is too old (more than 120 years).";
        return null;
    }

    public static String futureDate(String s, String label) {
        String r = date(s, label);
        if (r != null) return r;
        return parseDate(s).isAfter(LocalDate.now()) ? null : label + " must be a future date.";
    }

    public static String medicineName(String s) {
        String r = required(s, "Medicine name");
        if (r != null) return r;
        return MEDICINE.matcher(s.trim()).matches() ? null : "Medicine name must be 2 to 50 characters (letters, digits, space and . % ( ) / + -).";
    }

    public static String quantity(String s) {
        String r = required(s, "Quantity");
        if (r != null) return r;
        return INT.matcher(s.trim()).matches() ? null : "Quantity must be a whole number (0 to 999999).";
    }

    public static String price(String s) {
        String r = required(s, "Unit price");
        if (r != null) return r;
        if (!MONEY.matcher(s.trim()).matches()) return "Unit price must be a number with up to 3 decimals (example: 2.500).";
        return Double.parseDouble(s.trim()) > 0 ? null : "Unit price must be greater than zero.";
    }

    public static String discount(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        if (!PERCENT.matcher(s.trim()).matches()) return "Discount must be a number between 0 and 50.";
        return Double.parseDouble(s.trim()) <= 50 ? null : "Discount cannot be more than 50%.";
    }
}
