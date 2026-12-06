package appDomain;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.regex.Pattern;

import implementations.BSTree;
import implementations.BSTreeNode;

/** Reads error codes from logs and records where they appeared */
public class LogProcessor
{
    private static final Pattern ERROR_CODE = Pattern.compile("[A-Za-z]+-[0-9]{4}");

    /** Creates a log processor */
    public LogProcessor()
    {
    }

    /**
     * Adds valid first-token codes and their locations to the tree
     * Blank or invalid lines are skipped but still count toward line numbers
     * Earlier additions remain in memory if a later read fails
     *
     * @param input log path, also used as the recorded filename
     * @param tree tree receiving the codes and occurrences
     * @return number of occurrences added, including repeated codes
     * @throws IOException if the log cannot be read
     * @throws NullPointerException if either argument is null
     */
    public int scan(Path input, BSTree tree) throws IOException
    {
        Objects.requireNonNull(input, "Input path is missing");
        Objects.requireNonNull(tree, "Tree is missing");
        int lineNumber = 0;
        int added = 0;

        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF"))
                {
                    line = line.substring(1);
                }
                String code = firstToken(line);
                if (!ERROR_CODE.matcher(code).matches())
                {
                    continue;
                }

                // Keep repeated codes in the same node
                BSTreeNode node = tree.search(code);
                if (node == null)
                {
                    tree.add(code);
                    node = tree.search(code);
                }
                node.addOccurrence(input.toString(), lineNumber);
                added++;
            }
        }
        return added;
    }

    /**
     * Gets the first whitespace-separated token without reading the message
     *
     * @param line original log line
     * @return first token, or an empty string for a blank line
     */
    private String firstToken(String line)
    {
        String trimmed = line.strip();
        int end = 0;
        while (end < trimmed.length() && !Character.isWhitespace(trimmed.charAt(end)))
        {
            end++;
        }
        return trimmed.substring(0, end);
    }
}
