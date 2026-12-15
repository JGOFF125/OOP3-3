package unitTests;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import java.nio.file.Files;
import java.nio.file.Path;

import appDomain.CommandLineOptions;

/** Checks command arguments and file paths */
public class CommandLineOptionsTest
{
    /** Keeps temporary test files isolated */
    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    /**
     * Checks valid arguments
     */
    @Test
    public void testValidArguments()
    {
        String[] args = {"log1.txt", "-pf"};

        CommandLineOptions options = new CommandLineOptions(args);

        assertEquals("log1.txt", options.getInputFile());
        assertEquals("-pf", options.getReportOption());
        assertNull(options.getOutputFile());
    }

    /**
     * Checks all report options
     */
    @Test
    public void testAllReportOptions()
    {
        String[] pf = {"log1.txt", "-pf"};
        String[] pl = {"log1.txt", "-pl"};
        String[] po = {"log1.txt", "-po"};

        assertEquals("-pf", new CommandLineOptions(pf).getReportOption());
        assertEquals("-pl", new CommandLineOptions(pl).getReportOption());
        assertEquals("-po", new CommandLineOptions(po).getReportOption());
    }

    /**
     * Checks output file
     */
    @Test
    public void testOutputFile()
    {
        String[] args = {"log1.txt", "-po", "-freport.txt"};

        CommandLineOptions options = new CommandLineOptions(args);

        assertEquals("report.txt", options.getOutputFile());
    }

    /**
     * Checks missing arguments
     */
    @Test
    public void testMissingArguments()
    {
        String[] args = {"log1.txt"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    /**
     * Checks invalid report option
     */
    @Test
    public void testInvalidReportOption()
    {
        String[] args = {"log1.txt", "-px"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    /**
     * Checks invalid output option
     */
    @Test
    public void testInvalidOutputOption()
    {
        String[] args = {"log1.txt", "-po", "report.txt"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    /**
     * Checks empty output filename
     */
    @Test
    public void testEmptyOutputFilename()
    {
        String[] args = {"log1.txt", "-po", "-f"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    /** Checks blank output filenames are rejected */
    @Test
    public void blankOutputIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(new String[] {"log.txt", "-pf", "-f   "}));
    }

    /** Checks null report options are rejected clearly */
    @Test
    public void nullReportOptionIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(new String[] {"log.txt", null}));
    }

    /**
     * Checks report output cannot overwrite the repository
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void repositoryOutputIsRejected() throws Exception
    {
        Path repository = temporary.getRoot().toPath().resolve("repository.ser");
        CommandLineOptions options = new CommandLineOptions(new String[] {
                "log.txt", "-po", "-f" + repository});
        assertThrows(IllegalArgumentException.class, () -> options.validatePaths(repository));
        assertFalse(Files.exists(repository));
    }

    /**
     * Checks an existing input file is preserved
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void inputOutputCollisionIsRejected() throws Exception
    {
        Path input = temporary.newFile("log.txt").toPath();
        Files.writeString(input, "ABC-0001");
        CommandLineOptions options = new CommandLineOptions(new String[] {
                input.toString(), "-pf", "-f" + input});
        assertThrows(IllegalArgumentException.class,
                () -> options.validatePaths(temporary.getRoot().toPath().resolve("repository.ser")));
        assertEquals("ABC-0001", Files.readString(input));
    }

    /**
     * Checks relative path aliases cannot hide a collision
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void normalizedRepositoryAliasIsRejected() throws Exception
    {
        Path directory = temporary.getRoot().toPath();
        Path repository = directory.resolve("repository.ser");
        CommandLineOptions options = new CommandLineOptions(new String[] {
                "log.txt", "-pf", "-f" + directory.resolve("./repository.ser")});
        assertThrows(IllegalArgumentException.class, () -> options.validatePaths(repository));
    }

    /**
     * Checks the repository cannot be used as the input log
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void repositoryInputIsRejected() throws Exception
    {
        Path repository = temporary.getRoot().toPath().resolve("repository.ser");
        CommandLineOptions options = new CommandLineOptions(new String[] {repository.toString(), "-pf"});
        assertThrows(IllegalArgumentException.class, () -> options.validatePaths(repository));
    }

    /**
     * Checks an output directory is rejected before processing
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void directoryOutputIsRejected() throws Exception
    {
        Path directory = temporary.getRoot().toPath();
        CommandLineOptions options = new CommandLineOptions(new String[] {
                "log.txt", "-po", "-f" + directory});
        assertThrows(IllegalArgumentException.class,
                () -> options.validatePaths(directory.resolve("repository.ser")));
    }

    /**
     * Checks missing report folders are rejected before processing
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void missingOutputParentIsRejected() throws Exception
    {
        Path directory = temporary.getRoot().toPath();
        CommandLineOptions options = new CommandLineOptions(new String[] {
                "log.txt", "-po", "-f" + directory.resolve("missing/report.txt")});
        assertThrows(IllegalArgumentException.class,
                () -> options.validatePaths(directory.resolve("repository.ser")));
    }

    /**
     * Checks separate input and output paths are accepted
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void distinctPathsAreAccepted() throws Exception
    {
        Path directory = temporary.getRoot().toPath();
        CommandLineOptions options = new CommandLineOptions(new String[] {
                directory.resolve("log.txt").toString(), "-pf", "-f" + directory.resolve("report.txt")});
        options.validatePaths(directory.resolve("repository.ser"));
    }
}
