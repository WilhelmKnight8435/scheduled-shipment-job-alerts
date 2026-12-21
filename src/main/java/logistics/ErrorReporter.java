package logistics;

import java.io.IOException;

@FunctionalInterface
public interface ErrorReporter {
    void capture(String title, String message, String fingerprint, String exception)
            throws IOException, InterruptedException;
}
