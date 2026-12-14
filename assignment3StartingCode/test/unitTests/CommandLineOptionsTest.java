package unitTests;

import static org.junit.Assert.*;

import org.junit.Test;

import appDomain.CommandLineOptions;

public class CommandLineOptionsTest
{
    @Test
    public void testValidArguments()
    {
        String[] args = {"log1.txt", "-pf"};

        CommandLineOptions options = new CommandLineOptions(args);

        assertEquals("log1.txt", options.getInputFile());
        assertEquals("-pf", options.getReportOption());
        assertNull(options.getOutputFile());
    }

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

    @Test
    public void testOutputFile()
    {
        String[] args = {"log1.txt", "-po", "-freport.txt"};

        CommandLineOptions options = new CommandLineOptions(args);

        assertEquals("report.txt", options.getOutputFile());
    }

    @Test
    public void testMissingArguments()
    {
        String[] args = {"log1.txt"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    @Test
    public void testInvalidReportOption()
    {
        String[] args = {"log1.txt", "-px"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    @Test
    public void testInvalidOutputOption()
    {
        String[] args = {"log1.txt", "-po", "report.txt"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }

    @Test
    public void testEmptyOutputFilename()
    {
        String[] args = {"log1.txt", "-po", "-f"};

        assertThrows(IllegalArgumentException.class,
                () -> new CommandLineOptions(args));
    }
}