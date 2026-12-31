/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package groupproject;

/**
 *
 * @author Farid
 */


import java.util.Scanner;

public class Admin {
    
    static void addRecord(Scanner input, String type) {
        if ("PARTY".equals(type)) {
            if (Voting.partyCount >= Voting.partyId.length) {
                System.out.println("The party list is full.");
                return;
            }

            System.out.print("Enter party ID: ");
            String id = input.nextLine().trim();
            System.out.print("Enter party name: ");
            String name = input.nextLine().trim();
            if (id.isEmpty() || name.isEmpty()) {
                System.out.println("Invalid input.");
                return;
            }

            for (int i = 0; i < Voting.partyCount; i++) {
                if (id.equals(Voting.partyId[i])) {
                    System.out.println("This party ID already exists.");
                    return;
                }
            }

            Voting.partyId[Voting.partyCount] = id;
            Voting.partyName[Voting.partyCount] = name;
            Voting.partyCount++;
            System.out.println("Party added successfully.");
        }
        else if ("LEVEL".equals(type)) {
            if (Voting.levelCount >= Voting.levelId.length) {
                System.out.println("The level list is full.");
                return;
            }

            System.out.print("Enter level ID: ");
            String id = input.nextLine().trim();
            System.out.print("Enter level name: ");
            String name = input.nextLine().trim();
            if (id.isEmpty() || name.isEmpty()) {
                System.out.println("Invalid input.");
                return;
            }

            for (int i = 0; i < Voting.levelCount; i++) {
                if (id.equals(Voting.levelId[i])) {
                    System.out.println("This level ID already exists.");
                    return;
                }
            }

            Voting.levelId[Voting.levelCount] = id;
            Voting.levelName[Voting.levelCount] = name;
            Voting.levelCount++;
            System.out.println("Level added successfully.");
        }
        else if ("AREA".equals(type)) {
            if (Voting.areaCount >= Voting.areaId.length) {
                System.out.println("The area list is full.");
                return;
            }

            System.out.print("Enter area ID: ");
            String id = input.nextLine().trim();
            System.out.print("Enter area name: ");
            String name = input.nextLine().trim();
            if (id.isEmpty() || name.isEmpty()) {
                System.out.println("Invalid input.");
                return;
            }

            for (int i = 0; i < Voting.areaCount; i++) {
                if (id.equals(Voting.areaId[i])) {
                    System.out.println("This area ID already exists.");
                    return;
                }
            }

            System.out.print("Enter level ID: ");
            String level = input.nextLine().trim();
            int levelIndex = -1;
            for (int i = 0; i < Voting.levelCount; i++) {
                if (level.equals(Voting.levelId[i])) {
                    levelIndex = i;
                    break;
                }
            }
            if (levelIndex == -1) {
                System.out.println("Unknown level ID.");
                return;
            }

            Voting.areaId[Voting.areaCount] = id;
            Voting.areaName[Voting.areaCount] = name;
            Voting.areaLevel[Voting.areaCount] = levelIndex;
            Voting.areaCount++;
            System.out.println("Area added successfully.");
        }
        else if ("CANDIDATE".equals(type)) {
            if (Voting.candidateCount >= Voting.candidateId.length) {
                System.out.println("The candidate list is full.");
                return;
            }

            System.out.print("Enter candidate ID: ");
            String id = input.nextLine().trim();
            System.out.print("Enter candidate name: ");
            String name = input.nextLine().trim();
            if (id.isEmpty() || name.isEmpty()) {
                System.out.println("Invalid input.");
                return;
            }

            for (int i = 0; i < Voting.candidateCount; i++) {
                if (id.equals(Voting.candidateId[i])) {
                    System.out.println("This candidate ID already exists.");
                    return;
                }
            }

            System.out.print("Enter party ID: ");
            String party = input.nextLine().trim();
            int partyIndex = -1;
            for (int i = 0; i < Voting.partyCount; i++) {
                if (party.equals(Voting.partyId[i])) {
                    partyIndex = i;
                    break;
                }
            }
            if (partyIndex == -1) {
                System.out.println("Unknown party ID.");
                return;
            }

            System.out.print("Enter area ID: ");
            String area = input.nextLine().trim();
            int areaIndex = -1;
            for (int i = 0; i < Voting.areaCount; i++) {
                if (area.equals(Voting.areaId[i])) {
                    areaIndex = i;
                    break;
                }
            }
            if (areaIndex == -1) {
                System.out.println("Unknown area ID.");
                return;
            }

            Voting.candidateId[Voting.candidateCount] = id;
            Voting.candidateName[Voting.candidateCount] = name;
            Voting.candidateParty[Voting.candidateCount] = partyIndex;
            Voting.candidateArea[Voting.candidateCount] = areaIndex;
            Voting.votes[Voting.candidateCount] = 0;
            Voting.candidateCount++;
            System.out.println("Candidate added successfully.");
        }
        else {
            System.out.println("Unknown record type.");
        }
    }

    // Use -1 to display candidates from all areas.
    static void showRecords(String type, int areaIndex) {
        boolean found = false;

        if ("PARTY".equals(type)) {
            System.out.println("Party ID | Party Name");
            for (int i = 0; i < Voting.partyCount; i++) {
                System.out.println(Voting.partyId[i] + " | " + Voting.partyName[i]);
                found = true;
            }
        } else if ("LEVEL".equals(type)) {
            System.out.println("Level ID | Level Name");
            for (int i = 0; i < Voting.levelCount; i++) {
                System.out.println(Voting.levelId[i] + " | " + Voting.levelName[i]);
                found = true;
            }
        } else if ("AREA".equals(type)) {
            System.out.println("Area ID | Area Name | Level");
            for (int i = 0; i < Voting.areaCount; i++) {
                int level = Voting.areaLevel[i];
                System.out.println(Voting.areaId[i] + " | " + Voting.areaName[i]
                        + " | " + Voting.levelName[level]);
                found = true;
            }
        } else if ("CANDIDATE".equals(type)) {
            System.out.println("Candidate ID | Name | Party | Area");
            for (int i = 0; i < Voting.candidateCount; i++) {
                int area = Voting.candidateArea[i];
                if (areaIndex == -1 || area == areaIndex) {
                    int party = Voting.candidateParty[i];
                    System.out.println(Voting.candidateId[i] + " | " + Voting.candidateName[i]
                            + " | " + Voting.partyName[party] + " | " + Voting.areaName[area]);
                    found = true;
                }
            }
        } else {
            System.out.println("Unknown record type.");
            return;
        }

        if (!found) {
            System.out.println("No records found.");
        }
    }

    // Voting.java checks admin permissions before calling this method.
    static boolean updateRecord(Scanner input, String candidateId) {
        for (int i = 0; i < Voting.candidateCount; i++) {
            if (Voting.candidateId[i].equals(candidateId)) {
                System.out.println("Current name: " + Voting.candidateName[i]);
                System.out.print("Enter new name: ");
                String name = input.nextLine().trim();
                if (name.isEmpty()) {
                    System.out.println("Name cannot be empty.");
                    return false;
                }
                Voting.candidateName[i] = name;
                System.out.println("Candidate updated successfully.");
                return true;
            }
        }
        System.out.println("Candidate not found.");
        return false;
    }
}
