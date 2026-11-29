package layover;

import java.util.List;

/** Prints ranked trips and sensitivity results as tables. */
public class TripPrinter {

    public static void printRanking(List<ScoredTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println("No trips to rank. Add a destination or check your home airport.");
            return;
        }
        System.out.printf("%-4s %-18s %-5s %7s %9s %6s %5s  %s%n",
                "Rank", "Destination", "Code", "Miles", "Est. cost", "Hours", "Score", "Route");
        int rank = 1;
        for (ScoredTrip trip : trips) {
            TripOption o = trip.option;
            System.out.printf("%-4d %-18s %-5s %7.0f %9s %6.1f %5.1f  %s%s%n",
                    rank++, o.destination.name, o.destination.airportCode, o.miles,
                    String.format("$%.0f", o.cost), o.hours, trip.score,
                    String.join(" > ", o.route), o.newCountry ? "  (new country)" : "");
        }
        System.out.println("Costs are rough estimates from distance, not real fares.");
    }
        public static void printSensitivity(Sensitivity.Report report) {
        if (report.baselineTop.isEmpty()) {
            System.out.println("No trips to compare. Add a destination or check your home airport.");
            return;
        }
        if (report.scenarios.isEmpty()) {
            System.out.println("Every weight is 0, so there is nothing to compare. "
                    + "Raise a weight with option 7 first.");
            return;
        }
        System.out.println("Your current top picks: "
                + String.join(", ", report.baselineTop));
        System.out.println();
        System.out.printf("  %-24s %s%n", "What if I...", "Top picks");
        for (Sensitivity.Scenario s : report.scenarios) {
            System.out.printf("%s %-24s %s%n", s.sameTopPick ? " " : "*", s.description,
                    String.join(", ", s.topNames));
        }
        System.out.println("* = a different #1 pick than now");
        System.out.println("Your #1 pick (" + report.baselineTop.get(0) + ") stayed on top in "
                + report.stableCount() + " of " + report.scenarios.size() + " scenarios.");
    }
}