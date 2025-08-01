package com.example.multithread_data_process.nlp;

import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.CoreSentence;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import org.apache.commons.text.similarity.CosineSimilarity;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class NLPAnalysis {

    private final StanfordCoreNLP pipeline;
    private final List<String> lemmatizedGoodWines;

    public NLPAnalysis(StanfordCoreNLP pipeline) {
        this.pipeline = pipeline;
        this.lemmatizedGoodWines = List.of(
                lemmatize("This dry and restrained wine offers spice in profusion..."),
                lemmatize("This has great depth of flavor with its fresh apple...")
        );
    }

    private void verifyCoreDocument(CoreDocument doc) {
        if (doc == null || doc.text() == null || doc.text().trim().isEmpty()) {
            throw new IllegalArgumentException("Descrição inválida para NLP");
        }

        if (doc.sentences() == null || doc.sentences().isEmpty()) {
            pipeline.annotate(doc);
        }

        if (doc.sentences() == null || doc.sentences().isEmpty()) {
            throw new IllegalStateException("Falha na anotação do documento: não há sentenças");
        }
    }

    public NLPDTO calculateSentiment(CoreDocument doc) {
        verifyCoreDocument(doc);

        int totalSentiment = 0;
        int count = 0;

        for (CoreSentence sentence : doc.sentences()) {
            String sentiment = sentence.sentiment();
            switch (sentiment) {
                case "Very negative": totalSentiment += 0; break;
                case "Negative": totalSentiment += 1; break;
                case "Neutral": totalSentiment += 2; break;
                case "Positive": totalSentiment += 3; break;
                case "Very positive": totalSentiment += 4; break;
            }
            count++;
        }

        double avg = (double) totalSentiment / count;
        NLPDTO dto = new NLPDTO();
        dto.setScore(avg);

        if (avg >= 3.5) dto.setName("veryPositive");
        else if (avg >= 2.5) dto.setName("positive");
        else if (avg >= 1.5) dto.setName("neutral");
        else if (avg >= 0.5) dto.setName("negative");
        else dto.setName("veryNegative");

        return dto;
    }

    public double calculateSimilarity(CoreDocument doc) {
        verifyCoreDocument(doc);

        String lemmatized = doc.tokens().stream()
                .map(CoreLabel::lemma)
                .filter(token -> token.matches("[a-zA-Z]+"))
                .map(String::toLowerCase)
                .collect(Collectors.joining(" "));

        return lemmatizedGoodWines.stream()
                .map(this::lemmatize)
                .map(desc -> computeCosine(lemmatized, desc))
                .max(Comparator.naturalOrder())
                .orElse(0.0);
    }

//    public NLPDTO sentiment(String wineDescription) {
//        CoreDocument doc = new CoreDocument(wineDescription);
//        pipeline.annotate(doc);
//
//        int totalSentiment = 0;
//        int count = 0;
//
//        for (CoreSentence sentence : doc.sentences()) {
//            String sentiment = sentence.sentiment();
//
//            switch (sentiment) {
//                case "Very negative": totalSentiment += 0; break;
//                case "Negative": totalSentiment += 1; break;
//                case "Neutral": totalSentiment += 2; break;
//                case "Positive": totalSentiment += 3; break;
//                case "Very positive": totalSentiment += 4; break;
//            }
//
//            count++;
//        }
//
//        double average = (double) totalSentiment / count;
//
//        NLPDTO result = new NLPDTO();
//        result.setName("score");
//        result.setScore(average);
//
//        if (average >= 3.5) {
//            result.setName("veryPositive");
//        } else if (average >= 2.5) {
//            result.setName("positive");
//        } else if (average >= 1.5) {
//            result.setName("neutral");
//        } else if (average >= 0.5) {
//            result.setName("negative");
//        } else {
//            result.setName("veryNegative");
//        }
//
//        return result;
//    }
//
//    public double classification(String wineDescription) {
//        Map<String, Double> result = new HashMap<>();
//
//        List<String> goodWines = Arrays.asList(
//                "This dry and restrained wine offers spice in profusion. Balanced with acidity and a firm texture, it's very much for food.",
//                "This has great depth of flavor with its fresh apple and pear fruits and touch of spice. It's off dry while balanced with acidity and a crisp texture. Drink now."
//        );
//
//        String descriptionLemmatize = lemmatize(wineDescription);
//
//        for (String word : goodWines ) {
//            String processed = lemmatize(word);
//            double similarity = computeCosine(descriptionLemmatize, processed);
//            result.put(word, similarity);
//        }
//
//        Map.Entry<String, Double> bestMatch = result.entrySet()
//                .stream()
//                .max(Map.Entry.comparingByValue())
//                .orElse(null);
//
//        if (bestMatch == null) {
//            throw new RuntimeException();
//        }
//
//        double score = bestMatch.getValue();
//        return Math.round(score * 100.0) / 100.0;
//    }

    private String lemmatize(String text) {
        CoreDocument doc = new CoreDocument(text);
        pipeline.annotate(doc);
        return doc
            .tokens()
            .stream()
            .map(CoreLabel::lemma)
            .filter(token -> token.matches("[a-zA-Z]+"))
            .map(String::toLowerCase)
            .collect(Collectors.joining(" "));
    }

    private static double computeCosine(String a, String b) {
        Map<CharSequence, Integer> left = getTermFreqMap(a);
        Map<CharSequence, Integer> right = getTermFreqMap(b);
        CosineSimilarity cosineSimilarity = new CosineSimilarity();
        return cosineSimilarity.cosineSimilarity(left, right);
    }

    private static Map<CharSequence, Integer> getTermFreqMap(String text) {
        Map<CharSequence, Integer> freq = new HashMap<>();
        for (String word : text.split("\\s+")) {
            freq.put(word, freq.getOrDefault(word, 0) + 1);
        }
        return freq;
    }
}
