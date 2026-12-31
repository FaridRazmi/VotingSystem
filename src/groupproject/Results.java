package groupproject;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class Results {

    static boolean showResults(String fileName) {
        StringBuilder report = new StringBuilder();

        report.append("=== ELECTION RESULTS ===\n");

        // 01 & 02: Calculate per area, per level, and overall without mutating Voting.votes[]
        for (int a = 0; a < Voting.areaCount; a++) {
            appendGroupReport(
                    report,
                    "AREA: " + Voting.areaId[a] + " - " + Voting.areaName[a],
                    a,
                    -1,
                    false
            );
        }

        for (int p = 0; p < Voting.levelCount; p++) {
            appendGroupReport(
                    report,
                    "LEVEL: " + Voting.levelId[p] + " - " + Voting.levelName[p],
                    -1,
                    p,
                    false
            );
        }

        appendGroupReport(report, "OVERALL", -1, -1, true);

        String reportText = report.toString();
        System.out.print(reportText);

        // 05: Write the exact same report to file using BufferedWriter
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(reportText);
            return true;
        } catch (IOException e) {
            System.out.println("Error saving results to file: " + e.getMessage());
            return false;
        }
    }

    private static void appendGroupReport(
            StringBuilder out,
            String title,
            int targetArea,
            int targetLevel,
            boolean includeOverallCandidates
    ) {
        out.append("\n--- ").append(title).append(" ---\n");

        int[] partyVotes = new int[Math.max(1, Voting.partyCount)];
        int totalVotes = 0;

        // Track eligible candidates in this group
        int[] eligibleCandidateIdx = new int[Voting.candidateCount];
        int eligibleCount = 0;

        for (int c = 0; c < Voting.candidateCount; c++) {
            int cArea = Voting.candidateArea[c];
            int cParty = Voting.candidateParty[c];
            int cVotes = Voting.votes[c];

            boolean matches = false;
            if (targetArea != -1) {
                matches = (cArea == targetArea);
            } else if (targetLevel != -1) {
                matches = (cArea >= 0 && cArea < Voting.areaCount && Voting.areaLevel[cArea] == targetLevel);
            } else if (includeOverallCandidates) {
                matches = true;
            }

            if (matches) {
                totalVotes += cVotes;
                if (cParty >= 0 && cParty < partyVotes.length) {
                    partyVotes[cParty] += cVotes;
                }
                eligibleCandidateIdx[eligibleCount] = c;
                eligibleCount++;
            }
        }

        // Candidate breakdown, percentage, and text graph
        if (eligibleCount > 0) {
            out.append("Candidates:\n");
            int maxCandVotes = 0;
            for (int i = 0; i < eligibleCount; i++) {
                int c = eligibleCandidateIdx[i];
                int v = Voting.votes[c];
                if (v > maxCandVotes) {
                    maxCandVotes = v;
                }
                double pct = (totalVotes > 0) ? (100.0 * v / totalVotes) : 0.0;
                out.append(String.format(Locale.US, "  %s (%s): %d votes (%.2f%%) %s%n",
                        Voting.candidateName[c],
                        Voting.partyName[Voting.candidateParty[c]],
                        v,
                        pct,
                        repeatChar('#', v)));
            }

            if (maxCandVotes == 0) {
                out.append("Candidate Winner: No votes\n");
            } else {
                out.append("Candidate Winner(s): ");
                boolean first = true;
                for (int i = 0; i < eligibleCount; i++) {
                    int c = eligibleCandidateIdx[i];
                    if (Voting.votes[c] == maxCandVotes) {
                        if (!first) out.append(", ");
                        out.append(Voting.candidateName[c]);
                        first = false;
                    }
                }
                out.append(" (").append(maxCandVotes).append(" votes)\n");
            }
        }

        // Party breakdown, percentage, and text graph
        if (Voting.partyCount > 0) {
            out.append("Parties:\n");
            int maxPartyVotes = 0;
            for (int p = 0; p < Voting.partyCount; p++) {
                int pv = partyVotes[p];
                if (pv > maxPartyVotes) {
                    maxPartyVotes = pv;
                }
                double pct = (totalVotes > 0) ? (100.0 * pv / totalVotes) : 0.0;
                out.append(String.format(Locale.US, "  %s: %d of %d votes (%.2f%%) %s%n",
                        Voting.partyName[p],
                        pv,
                        totalVotes,
                        pct,
                        repeatChar('#', pv)));
            }

            if (maxPartyVotes == 0) {
                out.append("Party Winner: No votes\n");
            } else {
                out.append("Party Winner(s): ");
                boolean first = true;
                for (int p = 0; p < Voting.partyCount; p++) {
                    if (partyVotes[p] == maxPartyVotes) {
                        if (!first) out.append(", ");
                        out.append(Voting.partyName[p]);
                        first = false;
                    }
                }
                out.append(" (").append(maxPartyVotes).append(" votes)\n");
            }
        }
    }

    private static String repeatChar(char ch, int count) {
        if (count <= 0) return "";
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
}