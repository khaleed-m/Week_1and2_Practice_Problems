import java.util.*;

class PlagiarismDetector {

    // n-gram size
    private static final int N = 5;

    // ngram -> set of documentIds
    private HashMap<String, Set<String>> ngramIndex = new HashMap<>();

    // documentId -> list of ngrams
    private HashMap<String, List<String>> documentNgrams = new HashMap<>();


    // Break text into n-grams
    private List<String> generateNgrams(String text) {

        List<String> ngrams = new ArrayList<>();

        String[] words = text.toLowerCase().split("\\s+");

        for (int i = 0; i <= words.length - N; i++) {

            StringBuilder sb = new StringBuilder();

            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }

            ngrams.add(sb.toString().trim());
        }

        return ngrams;
    }


    // Add document to database
    public void addDocument(String docId, String text) {

        List<String> ngrams = generateNgrams(text);

        documentNgrams.put(docId, ngrams);

        for (String gram : ngrams) {

            ngramIndex.putIfAbsent(gram, new HashSet<>());

            ngramIndex.get(gram).add(docId);
        }
    }


    // Analyze a document for plagiarism
    public void analyzeDocument(String docId) {

        List<String> ngrams = documentNgrams.get(docId);

        HashMap<String, Integer> similarityCount = new HashMap<>();

        for (String gram : ngrams) {

            if (ngramIndex.containsKey(gram)) {

                for (String otherDoc : ngramIndex.get(gram)) {

                    if (!otherDoc.equals(docId)) {

                        similarityCount.put(
                                otherDoc,
                                similarityCount.getOrDefault(otherDoc, 0) + 1
                        );
                    }
                }
            }
        }

        System.out.println("\nAnalyzing Document: " + docId);
        System.out.println("Extracted " + ngrams.size() + " n-grams");

        for (String otherDoc : similarityCount.keySet()) {

            int matches = similarityCount.get(otherDoc);

            double similarity =
                    (matches * 100.0) / ngrams.size();

            System.out.println(
                    "Found " + matches + " matching n-grams with "
                            + otherDoc
                            + " → Similarity: "
                            + String.format("%.2f", similarity) + "%"
            );

            if (similarity > 60) {
                System.out.println("PLAGIARISM DETECTED with " + otherDoc);
            }
        }
    }


    public static void main(String[] args) {

        PlagiarismDetector detector = new PlagiarismDetector();

        String essay1 = "machine learning is a method of data analysis that automates analytical model building";
        String essay2 = "machine learning is a method of data analysis that automatically builds analytical models";
        String essay3 = "football is a popular sport played worldwide with millions of fans";

        detector.addDocument("essay_089.txt", essay1);
        detector.addDocument("essay_092.txt", essay2);
        detector.addDocument("essay_123.txt", essay3);

        detector.analyzeDocument("essay_092.txt");
    }
}