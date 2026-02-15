package com.example.csvutil;

import com.example.csvutil.utils.Levenshtein;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@RequiredArgsConstructor
public class HeaderMatcher {

    private static final int MAX_EDIT_DISTANCE = 3;
    private final Map<String, List<String>> knownVariations = new HashMap<>();
    private final Levenshtein levenshtein;

    /**
     * Step 1: Teach the matcher your specific dictionary.
     * @param standardHeader The official key you want in your Java object (e.g. "email")
     * @param synonyms The list of common CSV headers for this key
     */
    public void registerHeader(String standardHeader, String... synonyms) {
        List<String> list = new ArrayList<>();
        list.add(standardHeader); // Always check against the word itself!
        list.addAll(Arrays.asList(synonyms));
        knownVariations.put(standardHeader, list);
    }

    /**
     * Step 2: The Main Algorithm
     * Tries to find which "Standard Header" the "Unknown CSV Header" belongs to.
     */
    public Optional<String> matchHeader(String unknownCsvHeader) {
        String cleanHeader = unknownCsvHeader.trim().toLowerCase();

        String bestMatchStandardHeader = null;
        int bestDistance = Integer.MAX_VALUE;

        // Iterate through all registered standard headers (email, user, etc.)
        for (Map.Entry<String, List<String>> entry : knownVariations.entrySet()) {
            String standardKey = entry.getKey();
            List<String> variations = entry.getValue();

            // Exact Dictionary Match (Distance 0)
            if (variations.contains(cleanHeader)) {
                return Optional.of(standardKey);
            }

            // Fuzzy Match against ALL variations
            for (String variation : variations) {
                int distance = levenshtein.calculateLevenshtein(cleanHeader, variation.toLowerCase());

                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestMatchStandardHeader = standardKey;
                }
            }
        }

        if (bestDistance <= MAX_EDIT_DISTANCE) {
            System.out.println("Fuzzy Match: Mapped '" + unknownCsvHeader +
                    "' to '" + bestMatchStandardHeader + "' (Distance: " + bestDistance + ")");
            return Optional.of(bestMatchStandardHeader);
        }

        return Optional.empty();
    }
}
