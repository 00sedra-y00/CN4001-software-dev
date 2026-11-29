import java.util.Scanner;

// Task 2 (Fer3on): one Scanner for the whole program, and safe input methods.
// Asking again after a wrong answer is "a line", so it uses a LOOP (Lecture 8: rule of thumb).
// Checking the characters of a String uses RECURSION: look at the first character,
// then recurse on the rest (Lecture 8: occurs).
public class InputHelper {

    Scanner scanner;

    public InputHelper() {
        scanner = new Scanner(System.in);
    }

    // ---------- reading input (loops: keep asking until the answer is valid) ----------

    // reads one line of text
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed. Goodbye.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    // text that cannot be empty and cannot contain | (we use | in the save files)
    public String readText(String prompt) {
        while (true) {
            String text = readLine(prompt);
            // check the length FIRST, so the recursion below is never deeper than 100 calls
            if (text.isEmpty())
                System.out.println("This field cannot be empty.");
            else if (text.length() > 100)
                System.out.println("Please keep it under 100 characters.");
            else if (occurs('|', text))
                System.out.println("The character | is not allowed.");
            else
                return text;
        }
    }

    // any whole number
    public int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // a whole number from min to max (used for menu choices)
    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max)
                return value;
            System.out.println("Invalid choice. Enter a number from " + min + " to " + max + ".");
        }
    }

    // 0 or more (stock quantity, minimum level)
    public int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value < 0)
                System.out.println("The number cannot be negative.");
            else if (value > 1000000)
                System.out.println("That number is too large.");
            else
                return value;
        }
    }

    // 1 or more (order quantities)
    public int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value <= 0)
                System.out.println("The number must be greater than zero.");
            else if (value > 1000000)
                System.out.println("That number is too large.");
            else
                return value;
        }
    }

    // a price greater than zero
    public double readPositiveDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                double value = Double.parseDouble(text);
                if (value > 0 && value <= 1000000)
                    return value;
                System.out.println("The price must be greater than zero and not too large.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number, for example 250 or 199.99.");
            }
        }
    }

    // phone number: 8 to 15 digits only, for example 01012345678
    public String readPhone(String prompt) {
        while (true) {
            String phone = readLine(prompt);
            if (phone.length() >= 8 && phone.length() <= 15 && allDigits(phone))
                return phone;
            System.out.println("Invalid phone number. Use 8 to 15 digits, for example 01012345678.");
        }
    }

    // true for y, false for n
    public boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt + " (y/n): ").toLowerCase();
            switch (answer) {
                case "y":
                case "yes":
                    return true;
                case "n":
                case "no":
                    return false;
                default:
                    System.out.println("Please type y or n.");
            }
        }
    }

    // ---------- recursion on Strings (Lecture 8) ----------
    // Each one: anchor = the empty String, recursive step = s.substring(1).
    // Every call makes the String one character shorter, so the anchor is always reached.

    // does character c occur in s?
    public static boolean occurs(char c, String s) {
        if (s.isEmpty())
            return false;                       // anchor 1
        if (c == s.charAt(0))
            return true;                        // anchor 2
        return occurs(c, s.substring(1));       // recursive step
    }

    // is every character a digit?
    public static boolean allDigits(String s) {
        if (s.isEmpty())
            return true;                                        // anchor
        if (!Character.isDigit(s.charAt(0)))
            return false;
        return allDigits(s.substring(1));                       // recursive step
    }

    // does s contain at least one digit?
    public static boolean hasDigit(String s) {
        if (s.isEmpty())
            return false;                                       // anchor
        if (Character.isDigit(s.charAt(0)))
            return true;
        return hasDigit(s.substring(1));                        // recursive step
    }

    // does s contain at least one letter?
    public static boolean hasLetter(String s) {
        if (s.isEmpty())
            return false;                                       // anchor
        if (Character.isLetter(s.charAt(0)))
            return true;
        return hasLetter(s.substring(1));                       // recursive step
    }

    // is every character a letter, a digit, or the one extra character allowed?
    public static boolean allLettersDigitsOr(char extra, String s) {
        if (s.isEmpty())
            return true;                                        // anchor
        char c = s.charAt(0);
        if (!Character.isLetterOrDigit(c) && c != extra)
            return false;
        return allLettersDigitsOr(extra, s.substring(1));       // recursive step
    }
}
