package com.example.project2;

import java.io.*;
import java.net.*;
import java.math.*;
import java.util.*;

public class BigDecimalServer {
    private static final int SCALE = 8;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter port number to listen on: ");
        int port;
        try {
            port = scanner.nextInt();
        } catch (Exception e) {
            System.err.println("Invalid port number.");
            return;
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is listening on port " + port);
            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    String operation = in.readLine();
                    String num1Str = in.readLine();
                    String num2Str = in.readLine();

                    if (operation != null && num1Str != null && num2Str != null) {
                        String result = processRequest(operation, num1Str, num2Str);
                        out.println(result);
                    }

                } catch (IOException e) {
                    System.err.println("Error handling client connection: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not listen on port " + port + ": " + e.getMessage());
        }
    }

    private static String processRequest(String op, String n1, String n2) {
        if (!op.equals("add") && !op.equals("sub") && !op.equals("mult") && !op.equals("shuffle")) {
            return "Unknown operation";
        }

        boolean v1 = isBigDecimalNumber(n1);
        boolean v2 = isBigDecimalNumber(n2);

        if (!v1 && !v2) return "Both values: not numbers";
        if (!v1) return "First value: not a number";
        if (!v2) return "Second value: not a number";

        BigDecimal b1 = new BigDecimal(n1);
        BigDecimal b2 = new BigDecimal(n2);

        switch (op) {
            case "add":
                return b1.add(b2).setScale(SCALE, RoundingMode.HALF_UP).toPlainString();
            case "sub":
                return b1.subtract(b2).setScale(SCALE, RoundingMode.HALF_UP).toPlainString();
            case "mult":
                return b1.multiply(b2).setScale(SCALE, RoundingMode.HALF_UP).toPlainString();
            case "shuffle":
                return shuffle(n1, n2);
            default:
                return "Unknown operation";
        }
    }

    public static boolean isBigDecimalNumber(String num) {
        if (num == null || num.isEmpty() || num.contains(",")) return false;
        try {
            new BigDecimal(num);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String shuffle(String n1, String n2) {
        String[] parts1 = split(n1);
        String[] parts2 = split(n2);

        String int1 = parts1[0];
        String dec1 = parts1[1];
        String int2 = parts2[0];
        String dec2 = parts2[1];

        int maxIntLen = Math.max(int1.length(), int2.length());
        int1 = padLeading(int1, maxIntLen);
        int2 = padLeading(int2, maxIntLen);

        int maxDecLen = Math.max(dec1.length(), dec2.length());
        dec1 = padTrailing(dec1, maxDecLen);
        dec2 = padTrailing(dec2, maxDecLen);

        StringBuilder shuffledInt = new StringBuilder();
        for (int i = 0; i < maxIntLen; i++) {
            shuffledInt.append(int1.charAt(i)).append(int2.charAt(i));
        }

        StringBuilder shuffledDec = new StringBuilder();
        for (int i = 0; i < maxDecLen; i++) {
            shuffledDec.append(dec1.charAt(i)).append(dec2.charAt(i));
        }

        String result = shuffledInt.toString();
        if (maxDecLen > 0) {
            result += "." + shuffledDec.toString();
        }
        
        return result;
    }

    private static String[] split(String n) {
        int dotIndex = n.indexOf('.');
        if (dotIndex == -1) {
            return new String[]{n, ""};
        } else {
            return new String[]{n.substring(0, dotIndex), n.substring(dotIndex + 1)};
        }
    }

    private static String padLeading(String s, int len) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < len) {
            sb.insert(0, '0');
        }
        return sb.toString();
    }

    private static String padTrailing(String s, int len) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < len) {
            sb.append('0');
        }
        return sb.toString();
    }
}
