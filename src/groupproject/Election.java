package groupproject;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.util.Scanner;
/**
 *
 * @author Adam
 */
public class Election {
    
    // choose a level, then a constituency.
    // Returns the constituency index, or -1 if cancelled / nothing available.
    static int selectConstituency(Scanner in) {
        if (Voting.levelCount == 0 || Voting.areaCount == 0) {
            System.out.println("No election data yet. Please contact the admin.");
            return -1;
        }

        // Step 1: choose the election level
                int level = -1;
        while (level == -1) {
            System.out.println("\n=== SELECT ELECTION LEVEL ===");
            for (int i = 0; i < Voting.levelCount; i++) {
                System.out.println((i + 1) + ". " + Voting.levelName[i]);
            }
            System.out.println("0. Cancel");
            System.out.print("Your choice: ");

            String input = in.nextLine().trim();
            if (input.equals("0")) {
                return -1;
            }
            for (int i = 0; i < Voting.levelCount; i++) {
                if (input.equals(String.valueOf(i + 1))) {
                    level = i;
                }
            }
            if (level == -1) {
                System.out.println("Invalid choice. Try again.");
            }
        } 

        // Step 2: show the constituencies in that level
        if (!showAreas(level)) {
            System.out.println("No constituency with candidates at this level.");
            return -1;
        }

        // Step 3: enter a constituency ID (repeat until valid)
        while (true) {
            System.out.print("Enter constituency ID (0 to cancel): ");
            String id = in.nextLine().trim();
            if (id.equals("0")) {
                return -1;
            }

            int area = findArea(id);
            if (area == -1) {
                System.out.println("ID not found. Try again.");
            } else if (Voting.areaLevel[area] != level) {
                System.out.println("That constituency is not in this level.");
            } else if (!hasCandidate(area)) {
                System.out.println("No candidates in this constituency yet.");
            } else {
                // Step 4: show the candidates and return the index
                System.out.println("\n=== CANDIDATES: " + Voting.areaName[area] + " ===");
                Admin.showRecords("CANDIDATE", area);
                return area;
            }
        }
    }

    // Prints constituencies of one level that have candidates.
    // Returns false if there are none.
    static boolean showAreas(int level) {
        boolean found = false;
        System.out.println("\n=== CONSTITUENCIES ===");
        for (int a = 0; a < Voting.areaCount; a++) {
            if (Voting.areaLevel[a] == level && hasCandidate(a)) {
                System.out.println(Voting.areaId[a] + " - " + Voting.areaName[a]);
                found = true;
            }
        }
        return found;
    }

    // Linear search: returns the index of the ID, or -1 if not found.
    static int findArea(String id) {
        for (int a = 0; a < Voting.areaCount; a++) {
            if (Voting.areaId[a].equalsIgnoreCase(id)) {
                return a;
            }
        }
        return -1;
    }

    // Returns true if at least one candidate stands in this constituency.
    static boolean hasCandidate(int area) {
        for (int c = 0; c < Voting.candidateCount; c++) {
            if (Voting.candidateArea[c] == area) {
                return true;
            }
        }
        return false;
    }
}

