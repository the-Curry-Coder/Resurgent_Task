import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task5 {

    private static final Logger log = LoggerFactory.getLogger(Task5.class);

    public ValidationResult validate(Document doc) {
        try {
            if (doc == null) {
                // FIX (issue 1, part a): use IllegalArgumentException for
                // expected validation failures so we can catch them separately
                // from real runtime errors and avoid logging stack traces for them
                throw new IllegalArgumentException("Document is null");
            }
            String content = doc.extractContent();
            if (content.isEmpty()) {
                throw new IllegalArgumentException("Empty content");
            }
            return runValidationRules(content);

        } catch (IllegalArgumentException ve) {
            // expected failure - WARN with just the message, no stack trace
            log.warn("Validation failed: {}", ve.getMessage());
            // FIX (issue 2): was returning null, which broke the caller
            // (see issue 3). Return an invalid result instead.
            return ValidationResult.invalid(ve.getMessage());

        } catch (Exception e) {
            // FIX (issue 1, part b): replaced e.printStackTrace() with
            // log.error - printStackTrace bypasses the logging framework,
            // can't be filtered, and dumps to stderr
            log.error("Unexpected error during document validation", e);
            return ValidationResult.invalid("Internal error");
        }
    }

    public void validateBatch(List<Document> docs) {
        for (Document doc : docs) {
            try {
                ValidationResult r = validate(doc);
                // FIX (issue 3): r used to be null when validation failed,
                // so r.isValid() would NPE. Issue 2's fix makes r non-null
                // now but keeping the guard for safety.
                if (r != null && r.isValid()) {
                    saveResult(r);
                }
            } catch (Exception e) {
                // FIX (issue 4): was silently swallowed, so any failure here
                // (including the NPE from issue 3) just disappeared.
                log.error("Failed to process document in batch", e);
            }
        }
    }

    // unchanged
    private ValidationResult runValidationRules(String content) { return ValidationResult.valid(); }
    private void saveResult(ValidationResult r) { }

    // stubs for compilation
    static class Document {
        public String extractContent() { return ""; }
    }

    static class ValidationResult {
        private final boolean valid;
        private final String message;
        private ValidationResult(boolean valid, String message) {
            this.valid = valid; this.message = message;
        }
        public static ValidationResult valid() { return new ValidationResult(true, null); }
        public static ValidationResult invalid(String msg) { return new ValidationResult(false, msg); }
        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
    }
}
