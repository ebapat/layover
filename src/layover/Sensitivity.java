package layover;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Answers "what if my priorities were different?" by re-ranking the same trips
 * with one weight changed at a time. The routes are not searched again: the
 * TripOptions already hold everything the scorer needs.
 */
public class Sensitivity {
    public static final int TOP_COUNT = 3;

    // "Matters a lot more" without going so far that one factor drowns out the rest.
    private static final double BOOST = 3.0;

    /** The best trips under one changed weight. */
    public static class Scenario {
        public final String description;
        public final List<String> topNames;
        public final boolean sameTopPick;

        Scenario(String description, List<String> topNames, boolean sameTopPick) {
            this.description = description;
            this.topNames = topNames;
            this.sameTopPick = sameTopPick;
        }
    }

    public static class Report {
        public final List<String> baselineTop;
        public final List<Scenario> scenarios;

        Report(List<String> baselineTop, List<Scenario> scenarios) {
            this.baselineTop = baselineTop;
            this.scenarios = scenarios;
        }

        /** How many scenarios still had the same #1 trip as the current weights. */
        public int stableCount() {
            int count = 0;
            for (Scenario s : scenarios) {
                if (s.sameTopPick) {
                    count++;
                }
            }
            return count;
        }
    }

    public static Report analyze(List<TripOption> options, Map<String, Double> weights) {
        List<String> baselineTop = topNames(Scorer.rank(options, weights));
        List<Scenario> scenarios = new ArrayList<>();

        for (String factor : Config.WEIGHT_NAMES) {
            double current = weights.getOrDefault(factor, 0.0);
            addScenario(scenarios, "ignore " + factor, factor, 0.0, current, options, weights, baselineTop);
            addScenario(scenarios, "triple " + factor, factor, current * BOOST, current, options, weights, baselineTop);
        }
        return new Report(baselineTop, scenarios);
    }

    private static void addScenario(List<Scenario> scenarios, String description, String factor,
                                    double newWeight, double currentWeight,
                                    List<TripOption> options, Map<String, Double> weights,
                                    List<String> baselineTop) {
        // Ignoring a weight that is already 0 (or tripling it) changes nothing,
        // so listing it would just be noise.
        if (newWeight == currentWeight) {
            return;
        }
        Map<String, Double> changed = new LinkedHashMap<>(weights);
        changed.put(factor, newWeight);

        List<String> top = topNames(Scorer.rank(options, changed));
        boolean sameTopPick = top.isEmpty() || baselineTop.isEmpty() || top.get(0).equals(baselineTop.get(0));
        scenarios.add(new Scenario(description, top, sameTopPick));
    }

    private static List<String> topNames(List<ScoredTrip> ranked) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < ranked.size() && i < TOP_COUNT; i++) {
            names.add(ranked.get(i).option.destination.name);
        }
        return names;
    }
}
