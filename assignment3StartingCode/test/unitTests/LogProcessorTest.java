package unitTests;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import appDomain.LogProcessor;
import implementations.BSTree;

/** Checks log parsing and occurrence locations */
public class LogProcessorTest
{
    private Path directory;
    private BSTree tree;
    private LogProcessor processor;

    /**
     * Creates a fresh tree and temporary folder for each test
     * @throws IOException if setup fails
     */
    @Before
    public void setUp() throws IOException
    {
        directory = Files.createTempDirectory("tracker-log-test-");
        tree = new BSTree();
        processor = new LogProcessor();
    }

    /** Removes temporary logs */
    @After
    public void tearDown()
    {
        for (File file : directory.toFile().listFiles())
        {
            assertTrue(file.delete());
        }
        assertTrue(directory.toFile().delete());
    }

    /**
     * Creates a log with the requested text
     * @param name log filename
     * @param text log contents
     * @return written log path
     * @throws IOException if writing fails
     */
    private Path log(String name, String text) throws IOException
    {
        return Files.writeString(directory.resolve(name), text, StandardCharsets.UTF_8);
    }

    /**
     * Checks duplicate codes share a node and keep both locations
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void repeatedCodeKeepsOriginalLines() throws IOException
    {
        Path input = log("log.txt", "ABC-0001 first\nXYZ-9999 other\nABC-0001 again\n");
        assertEquals(3, processor.scan(input, tree));
        assertEquals(2, tree.size());
        assertArrayEquals(new int[] {1, 3}, tree.search("ABC-0001").getLineNumbers(input.toString()));
        assertEquals(2, tree.search("ABC-0001").getFrequency());
    }

    /**
     * Checks skipped lines still count toward original line numbers
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void skippedLinesKeepTheirPositions() throws IOException
    {
        Path input = log("log.txt", "\ninvalid ABC-0001\n \t\nABC-0001 valid\n");
        assertEquals(1, processor.scan(input, tree));
        assertArrayEquals(new int[] {4}, tree.search("ABC-0001").getLineNumbers(input.toString()));
    }

    /**
     * Checks codes later in the message are ignored
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void onlyFirstTokenIsUsed() throws IOException
    {
        Path input = log("log.txt", "message ABC-0001\nXYZ-1234 mentions ABC-0001\n");
        assertEquals(1, processor.scan(input, tree));
        assertFalse(tree.contains("ABC-0001"));
        assertTrue(tree.contains("XYZ-1234"));
    }

    /**
     * Checks the numeric part has exactly four ASCII digits
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void malformedCodesAreSkipped() throws IOException
    {
        Path input = log("log.txt", "ABC-123\nABC-12345\nABC-12x4\nABC-1234,\n123-0001\n-1234\nABC-１２３４\nABC-0000\n");
        assertEquals(1, processor.scan(input, tree));
        assertEquals(1, tree.size());
        assertTrue(tree.contains("ABC-0000"));
    }

    /**
     * Checks letter prefixes are preserved without forcing three letters
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void letterPrefixesKeepTheirCase() throws IOException
    {
        Path input = log("log.txt", "A-0000\nLONG-9999\nabc-1234\nABC-1234\n");
        assertEquals(4, processor.scan(input, tree));
        assertEquals(4, tree.size());
    }

    /**
     * Checks whitespace, Windows line endings, and a final line without newline
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void whitespaceAndLineEndingsAreHandled() throws IOException
    {
        Path input = log("log.txt", " \tABC-0001\tmessage\r\n\r\nXYZ-0002");
        assertEquals(2, processor.scan(input, tree));
        assertArrayEquals(new int[] {3}, tree.search("XYZ-0002").getLineNumbers(input.toString()));
    }

    /**
     * Checks a UTF-8 byte order mark does not hide the first code
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void firstLineByteOrderMarkIsSkipped() throws IOException
    {
        assertEquals(1, processor.scan(log("log.txt", "\uFEFFABC-0001 text"), tree));
        assertTrue(tree.contains("ABC-0001"));
    }

    /**
     * Checks empty logs add nothing
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void emptyLogLeavesTreeAlone() throws IOException
    {
        tree.add("OLD-0001");
        assertEquals(0, processor.scan(log("empty.txt", ""), tree));
        assertEquals(1, tree.size());
    }

    /**
     * Checks different files keep separate line lists
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void multipleFilesKeepTheirOwnLocations() throws IOException
    {
        Path first = log("first log.txt", "ABC-0001\n");
        Path second = log("second.txt", "\nABC-0001\nXYZ-0002\n");
        processor.scan(first, tree);
        processor.scan(second, tree);
        assertEquals(2, tree.search("ABC-0001").getFileNames().length);
        assertArrayEquals(new int[] {1}, tree.search("ABC-0001").getLineNumbers(first.toString()));
        assertArrayEquals(new int[] {2}, tree.search("ABC-0001").getLineNumbers(second.toString()));
        assertEquals(2, tree.search("ABC-0001").getFrequency());
    }

    /**
     * Checks rescanning records new occurrences rather than losing them
     * @throws IOException if test setup or file access fails
     */
    @Test
    public void rescanningAccumulatesOccurrences() throws IOException
    {
        Path input = log("log.txt", "ABC-0001\n");
        processor.scan(input, tree);
        processor.scan(input, tree);
        assertEquals(1, tree.size());
        assertEquals(2, tree.search("ABC-0001").getFrequency());
    }

    /**
     * Checks a missing file is reported without adding codes
     * @throws IOException if test setup or file access fails
     */
    @Test(expected = IOException.class)
    public void missingFileIsReported() throws IOException
    {
        processor.scan(directory.resolve("missing.txt"), tree);
    }

    /**
     * Checks a directory cannot be scanned as a log
     * @throws IOException if test setup or file access fails
     */
    @Test(expected = IOException.class)
    public void directoryInputIsReported() throws IOException
    {
        processor.scan(directory, tree);
    }

    /**
     * Checks null paths are rejected
     * @throws IOException if test setup or file access fails
     */
    @Test(expected = NullPointerException.class)
    public void nullPathIsRejected() throws IOException
    {
        processor.scan(null, tree);
    }

    /**
     * Checks null trees are rejected
     * @throws IOException if test setup or file access fails
     */
    @Test(expected = NullPointerException.class)
    public void nullTreeIsRejected() throws IOException
    {
        processor.scan(log("log.txt", "ABC-0001"), null);
    }
}
