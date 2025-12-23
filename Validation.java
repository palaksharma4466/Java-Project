import java.util.regex.Pattern;

public class Validation {
    public static boolean isValidEmail(String email) {
        String emailRegex = "^[a-z0-9+_.-]+@[a-z0-9.-]+$";
        return Pattern.matches(emailRegex, email);
    }

    public static boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$";
        return Pattern.matches(passwordRegex, password);
    }
    public static boolean isValidPhone(String phone) {
    return phone.matches("^[6789][0-9]{9}$");
}
  public static boolean isValidName(String name) {
    if (name == null) return false;

    name = name.trim(); 
    if (name.length() < 3 || name.length() > 60) return false;
    if (name.matches(".*\\d.*")) return false;
    if (name.contains("  ")) return false;
    String regex = "^([A-Z][a-zA-Z.]*)((\\s[A-Z][a-zA-Z.]*)*)$";
    return name.matches(regex);
}
   public static boolean isBack(String input) {
    if (input != null && input.trim().equalsIgnoreCase("back")) {
        System.out.println("Going back to previous menu...");
        return true;
    }
    return false;
}
   public static boolean isValidAadhaar(String aadhaar) {
    String regex = "^[2-9]{1}[0-9]{11}$";
    return aadhaar != null && aadhaar.matches(regex);
}
  public static boolean isValidAddress(String address) {
    if (address == null) return false;
    String regex = "^[A-Za-z0-9 ,.-]{5,100}$";
    return address.matches(regex);
}

  public static boolean isValidYesNo(String input) {
    if (input == null) return false;
    return input.equalsIgnoreCase("yes") || input.equalsIgnoreCase("no");
}
  public static boolean isValidNumeric(String input) {
    if (input == null || input.trim().isEmpty()) {
        return false;
    }
    return input.matches("\\d+");
}
}