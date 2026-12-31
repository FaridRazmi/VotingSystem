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
                System.out.println("Register parties and voting categories, then add candidates.");
                System.out.println("Log in as admin to begin setup.");
                if (adminLogin(in)) {
                    adminMenu(in);
                }
            } else if (status.equals("OPEN")) {
                System.out.println("\n=== VOTING BOOTH (status: OPEN) ===");
                System.out.println("1. Vote Now");
                System.out.println("2. Admin Login (View / Close Voting)");
                System.out.print("Enter menu number: ");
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
                    System.out.println("Invalid choice. Enter 1 to vote or 2 for admin login.");
                }
            }
        }

        if (!Results.showResults("results.txt")) {
            System.out.println("Failed to save results.");
        }
    }

    // Only Admin can log in
    static boolean adminLogin(Scanner in) {
        System.out.println("\n--------------- ADMIN LOGIN ----------------");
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
            System.out.println("----------------------------------------------");
            System.out.println("  SETUP - available during registration");
            System.out.println("  1. Add party");
            System.out.println("  2. Add voting category (level and area)");
            System.out.println("  3. Add candidate");
            System.out.println("  4. Update candidate name");
            System.out.println();
            System.out.println("  VIEW RECORDS");
            System.out.println("  5. View candidates");
            System.out.println("  8. View parties");
            System.out.println();
            System.out.println("  VOTING CONTROL");
            System.out.println("  6. Open voting (requires a candidate)");
            System.out.println("  7. Close voting and show results");
            System.out.println("  0. Logout");
            System.out.println("----------------------------------------------");
            System.out.print("Enter menu number: ");
            choice = in.nextLine().trim();

            boolean registering = status.equals("REGISTRATION");
            boolean allowed = true;

            switch (choice) {
                case "1":
                    if (registering) Admin.addRecord(in, "PARTY");
                    else allowed = false;
                    break;
                case "2":
                    if (registering) Admin.addRecord(in, "VOTING_CATEGORY");
                    else allowed = false;
                    break;
                case "3":
                    if (registering) Admin.addRecord(in, "CANDIDATE");
                    else allowed = false;
                    break;
                case "4":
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
                case "5":
                    Admin.showRecords("CANDIDATE", -1);
                    break;
                case "6":
                    if (registering && candidateCount > 0) {
                        status = "OPEN";
                        choice = "0"; // logout straight to open voting booth
                    } else {
                        allowed = false;
                    }
                    break;
                case "7":
                    if (status.equals("OPEN")) {
                        System.out.println("\nClosing voting will end this session and generate results.");
                        System.out.print("Enter Y to close or N to return: ");
                        if (in.nextLine().trim().equalsIgnoreCase("Y")) {
                            status = "CLOSED";
                            choice = "0";
                        }
                    } else {
                        allowed = false;
                    }
                    break;
                case "8":
                    Admin.showRecords("PARTY", -1);
                    break;
                case "0":
                    break;
                default:
                    allowed = false;
            }

            if (!allowed) {
                System.out.println("This option is unavailable. Check the menu and current status.");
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
                System.out.println("Invalid candidate ID. Choose an ID from the list above.");
                continue;
            }

            System.out.println("\n--------------- REVIEW YOUR VOTE ------------");
            System.out.println("Candidate: " + candidateName[c]);
            System.out.println("Party    : " + partyName[candidateParty[c]]);

            String answer = "";
            while (!answer.equalsIgnoreCase("Y") && !answer.equalsIgnoreCase("N")) {
                System.out.print("Confirm vote (Y = submit, N = choose again): ");
                answer = in.nextLine().trim();
            }
            if (answer.equalsIgnoreCase("Y")) {
                votes[c]++;
                return true;
            }
        }
    }
}