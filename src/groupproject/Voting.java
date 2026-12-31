package groupproject;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
import java.util.Scanner;
/**
 *
 * @author Dell
 */
public class Voting {

    // Shared data: used by all members (Voting.arrayName)
    
    //Party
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
    
    //Candidate
    static String[] candidateId = new String[100];
    static String[] candidateName = new String[100];
    static int[] candidateParty = new int[100];
    static int[] candidateArea = new int[100];
    static int[] votes = new int[100];
    static int candidateCount = 0;

    // P3 data
    static String status = "REGISTRATION"; // REGISTRATION -> OPEN -> CLOSED
    static String votedList = "";          // remembers who voted at which level

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        while (!status.equals("CLOSED")) {
            System.out.println("\n=== LOGIN (status: " + status + ") ===");
            System.out.print("ID : ");
            String id = in.nextLine().trim();
            System.out.print("PIN: ");
            String pin = in.nextLine().trim();

            int user = login(id, pin);

            if (user == -1) {
                System.out.println("Wrong ID or PIN.");
            } else if (user == 0) {
                adminMenu(in);
            } else if (status.equals("OPEN")) {
                int areaIndex = Election.selectConstituency(in);
                if (areaIndex >= 0 && castVote(in, user, areaIndex)) {
                    System.out.println("Your vote has been recorded.");
                }
            } else {
                System.out.println("Voting is not open yet.");
            }
        }

        if (!Results.showResults("results.txt")) {
            System.out.println("Failed to save results.");
        }
    }

    // Returns the user number (0 = admin), or -1 if login fails
    static int login(String id, String pin) {
        switch (id) {
            case "A01":
                if (pin.equals("9123")) return 0;
                break;
            case "V01":
                if (pin.equals("0042")) return 1;
                break;
            case "V02":
                if (pin.equals("0015")) return 2;
                break;
            case "V03":
                if (pin.equals("0033")) return 3;
                break;
        }
        return -1;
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
                        choice = "0"; // logout so voters can login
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

    // Returns true if one vote is recorded
    static boolean castVote(Scanner in, int userIndex, int areaIndex) {
        if (!status.equals("OPEN")) {
            return false;
        }

        // Example: ";1-2;" means user 1 has voted at level 2
        String key = ";" + userIndex + "-" + areaLevel[areaIndex] + ";";
        if (votedList.indexOf(key) != -1) {
            System.out.println("You have already voted for this level.");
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
                votedList = votedList + key;
                return true;
            }
        }
    }
}