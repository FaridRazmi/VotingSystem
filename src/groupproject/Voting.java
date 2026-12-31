package groupproject;

import java.util.Scanner;

public class Voting {

    // Shared data: used by all members (Voting.arrayName)

    // Party
    static String[] partyId = new String[100];
    static String[] partyName = new String[100];
    static int partyCount = 0;

    // Level
    static String[] levelId = new String[100];
    static String[] levelName = new String[100];
    static int levelCount = 0;

    // Area
    static String[] areaId = new String[100];
    static String[] areaName = new String[100];
    static int[] areaLevel = new int[100];
    static int areaCount = 0;

    // Candidate
    static String[] candidateId = new String[100];
    static String[] candidateName = new String[100];
    static int[] candidateParty = new int[100];
    static int[] candidateArea = new int[100];
    static int[] votes = new int[100];
    static int candidateCount = 0;

    // Status: REGISTRATION -> OPEN -> CLOSED
    static String status = "REGISTRATION";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        while (!status.equals("CLOSED")) {
            if (status.equals("REGISTRATION")) {
                System.out.println("\n=== SYSTEM SETUP (status: REGISTRATION) ===");
                System.out.println("Admin login required to set up and open voting.");
                if (adminLogin(in)) {
                    adminMenu(in);
                }
            } else if (status.equals("OPEN")) {
                System.out.println("\n=== VOTING BOOTH (status: OPEN) ===");
                System.out.println("1. Vote Now");
                System.out.println("2. Admin Login (View / Close Voting)");
                System.out.print("Choice: ");
                String choice = in.nextLine().trim();

                if (choice.equals("1")) {
                    int areaIndex = Election.selectConstituency(in);
                    if (areaIndex >= 0 && castVote(in, areaIndex)) {
                        System.out.println("Your vote has been recorded. Thank you!");
                    }
                } else if (choice.equals("2")) {
                    if (adminLogin(in)) {
                        adminMenu(in);
                    }
                } else {
                    System.out.println("Invalid choice.");
                }
            }
        }

        if (!Results.showResults("results.txt")) {
            System.out.println("Failed to save results.");
        }
    }

    // Only Admin can log in
    static boolean adminLogin(Scanner in) {
        System.out.print("Admin ID : ");
        String id = in.nextLine().trim();
        System.out.print("Admin PIN: ");
        String pin = in.nextLine().trim();

        if (id.equals("admin") && pin.equals("1111")) {
            return true;
        }
        System.out.println("Wrong Admin ID or PIN.");
        return false;
    }

    static void adminMenu(Scanner in) {
        String choice = "";

        while (!choice.equals("0")) {
            System.out.println("\n=== ADMIN (status: " + status + ") ===");
            System.out.println("1.Party  2.Level  3.Area  4.Candidate  5.Update candidate");
            System.out.println("6.View candidates  7.Open voting  8.Close voting  9.View parties  0.Logout");
            System.out.print("Choice: ");
            choice = in.nextLine().trim();

            boolean registering = status.equals("REGISTRATION");
            boolean allowed = true;

            switch (choice) {
                case "1":
                    if (registering) Admin.addRecord(in, "PARTY");
                    else allowed = false;
                    break;
                case "2":
                    if (registering) Admin.addRecord(in, "LEVEL");
                    else allowed = false;
                    break;
                case "3":
                    if (registering) Admin.addRecord(in, "AREA");
                    else allowed = false;
                    break;
                case "4":
                    if (registering) Admin.addRecord(in, "CANDIDATE");
                    else allowed = false;
                    break;
                case "5":
                    if (registering) {
                        System.out.print("Candidate ID: ");
                        String candidate = in.nextLine().trim();
                        if (Admin.updateRecord(in, candidate)) {
                            System.out.println("Updated.");
                        } else {
                            System.out.println("Not updated.");
                        }
                    } else {
                        allowed = false;
                    }
                    break;
                case "6":
                    Admin.showRecords("CANDIDATE", -1);
                    break;
                case "7":
                    if (registering && candidateCount > 0) {
                        status = "OPEN";
                        choice = "0"; // logout straight to open voting booth
                    } else {
                        allowed = false;
                    }
                    break;
                case "8":
                    if (status.equals("OPEN")) {
                        System.out.print("Close voting? (Y/N): ");
                        if (in.nextLine().trim().equalsIgnoreCase("Y")) {
                            status = "CLOSED";
                            choice = "0";
                        }
                    } else {
                        allowed = false;
                    }
                    break;
                case "9":
                    Admin.showRecords("PARTY", -1);
                    break;
                case "0":
                    break;
                default:
                    allowed = false;
            }

            if (!allowed) {
                System.out.println("Choice not allowed.");
            }
        }
    }

    static void displayCandidates(int areaIndex) {
        System.out.println("\n=== CANDIDATES: " + areaName[areaIndex] + " ===");
        for (int i = 0; i < candidateCount; i++) {
            if (candidateArea[i] == areaIndex) {
                System.out.println(candidateId[i] + " - " + candidateName[i]
                        + " (" + partyName[candidateParty[i]] + ")");
            }
        }
    }

    // Casts a vote directly without requiring a voter account
    static boolean castVote(Scanner in, int areaIndex) {
        if (!status.equals("OPEN")) {
            return false;
        }

        displayCandidates(areaIndex);

        while (true) {
            System.out.print("Enter candidate ID (0 to cancel): ");
            String id = in.nextLine().trim();
            if (id.equals("0")) {
                return false;
            }

            int c = -1;
            for (int i = 0; i < candidateCount; i++) {
                if (candidateId[i].equalsIgnoreCase(id) && candidateArea[i] == areaIndex) {
                    c = i;
                }
            }
            if (c == -1) {
                System.out.println("Candidate is not in this area.");
                continue;
            }

            System.out.println("Candidate: " + candidateName[c]);
            System.out.println("Party    : " + partyName[candidateParty[c]]);

            String answer = "";
            while (!answer.equalsIgnoreCase("Y") && !answer.equalsIgnoreCase("N")) {
                System.out.print("Confirm vote? (Y/N): ");
                answer = in.nextLine().trim();
            }
            if (answer.equalsIgnoreCase("Y")) {
                votes[c]++;
                return true;
            }
        }
    }
}