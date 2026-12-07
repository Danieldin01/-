package totp;

import java.util.Scanner;

public class Main {

    private static final String ACCOUNT = "student@example.com";
    private static final String ISSUER = "TotpProject";
    private static final String QR_FILE = "qr.png";

    public static void main(String[] args) {
        byte[] key;
        if (args.length > 0) {
            key = Base32.decode(args[0]);
        } else {
            key = SecretKeyGenerator.generate();
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("=== TOTP ===");
            System.out.println("1 - New secret key");
            System.out.println("2 - Show secret key (Base32)");
            System.out.println("3 - Show current code");
            System.out.println("4 - Verify a code");
            System.out.println("5 - Show otpauth link");
            System.out.println("6 - Save QR code (" + QR_FILE + ")");
            System.out.println("0 - Exit");
            System.out.print("Choose: ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            long now = System.currentTimeMillis() / 1000;

            switch (choice) {
                case "1" -> {
                    key = SecretKeyGenerator.generate();
                    System.out.println("New key: " + Base32.encode(key));
                }
                case "2" -> System.out.println("Secret key: " + Base32.encode(key));
                case "3" -> {
                    System.out.println("Code: " + TotpGenerator.generate(key, now));
                    System.out.println("Valid for (seconds): " + TotpGenerator.secondsLeft(now));
                }
                case "4" -> {
                    System.out.print("Enter code: ");
                    String code = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
                    if (TotpVerifier.verify(key, code, now)) {
                        System.out.println("Code is CORRECT");
                    } else {
                        System.out.println("Code is WRONG");
                    }
                }
                case "5" -> System.out.println(OtpAuthUri.build(ACCOUNT, ISSUER, Base32.encode(key)));
                case "6" -> {
                    String uri = OtpAuthUri.build(ACCOUNT, ISSUER, Base32.encode(key));
                    QrCodeGenerator.save(uri, QR_FILE);
                    System.out.println("QR code saved: " + QR_FILE);
                }
                case "0" -> running = false;
                default -> System.out.println("Unknown choice");
            }
        }
        System.out.println("Bye");
    }
}
