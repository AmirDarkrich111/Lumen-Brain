
package io.github.amirdarkrich111.lumenbrain;

import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;

import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;

import java.io.InputStream;

@Extension(
    description = "Lumen AI Persian NLP and Reasoning Engine",
    icon = "icon.png"
)
public class LumenBrain extends AndroidNonvisibleComponent {

    private SentenceDetectorME sentenceDetector;
    private TokenizerME tokenizer;
    private String lastError = "";

    public LumenBrain(ComponentContainer container) {
        super(container.$form());
    }

    @SimpleFunction(description = "Loads the offline Persian NLP models.")
    public boolean LoadPersianModels() {
        try (
            InputStream sentenceStream =
                form.openAssetForExtension(
                    this,
                    "opennlp-fa-ud-perdt-sentence-1.3-2.5.4.bin"
                );

            InputStream tokenStream =
                form.openAssetForExtension(
                    this,
                    "opennlp-fa-ud-perdt-tokens-1.3-2.5.4.bin"
                )
        ) {
            SentenceModel sentenceModel =
                new SentenceModel(sentenceStream);

            TokenizerModel tokenizerModel =
                new TokenizerModel(tokenStream);

            sentenceDetector =
                new SentenceDetectorME(sentenceModel);

            tokenizer =
                new TokenizerME(tokenizerModel);

            lastError = "";
            return true;

        } catch (Exception e) {
            sentenceDetector = null;
            tokenizer = null;
            lastError = e.getClass().getSimpleName()
                + ": " + String.valueOf(e.getMessage());
            return false;
        }
    }

    @SimpleFunction(description = "Normalizes Persian and Arabic letters.")
    public String NormalizePersianText(String text) {
        if (text == null) {
            return "";
        }

        return text
            .replace('\u064A', '\u06CC')
            .replace('\u0643', '\u06A9')
            .replaceAll("[\\u064B-\\u065F\\u0670]", "")
            .replaceAll("\\s+", " ")
            .trim();
    }

    @SimpleFunction(description = "Splits Persian text into tokens.")
    public String TokenizePersian(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        if (tokenizer == null && !LoadPersianModels()) {
            return "ERROR: " + lastError;
        }

        String[] words = tokenizer.tokenize(
            NormalizePersianText(text)
        );

        return join(words, " | ");
    }

    @SimpleFunction(description = "Detects Persian sentence boundaries.")
    public String SplitPersianSentences(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        if (sentenceDetector == null && !LoadPersianModels()) {
            return "ERROR: " + lastError;
        }

        String[] sentences = sentenceDetector.sentDetect(
            NormalizePersianText(text)
        );

        return join(sentences, "\n");
    }

    @SimpleFunction(description = "Checks whether the Persian models are loaded.")
    public boolean IsModelLoaded() {
        return tokenizer != null && sentenceDetector != null;
    }

    @SimpleFunction(description = "Returns the most recent model loading error.")
    public String GetLastError() {
        return lastError;
    }

    private String join(String[] items, String separator) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                result.append(separator);
            }
            result.append(items[i]);
        }

        return result.toString();
    }
}
