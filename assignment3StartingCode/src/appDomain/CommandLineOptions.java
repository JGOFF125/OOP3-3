package appDomain;

/**
 * Handles and validates command-line arguments for the Tracker application.
 */
public class CommandLineOptions
{
    private String inputFile;
    private String reportOption;
    private String outputFile;

    /**
     * Reads and validates the command-line arguments.
     *
     * Expected format:
     * java -jar Tracker.jar <input.txt> -pf/-pl/-po [-f<output.txt>]
     *
     * @param args command-line arguments
     * @throws IllegalArgumentException if the arguments are invalid
     */
    public CommandLineOptions(String[] args)
    {
        if (args == null || args.length < 2 || args.length > 3)
        {
            throw new IllegalArgumentException(
                    "Usage: java -jar Tracker.jar <input.txt> -pf/-pl/-po [-f<output.txt>]");
        }

        inputFile = args[0];
        reportOption = args[1];
        outputFile = null;

        if (inputFile == null || inputFile.isBlank())
        {
            throw new IllegalArgumentException("Input filename is required.");
        }

        if (!reportOption.equals("-pf") &&
            !reportOption.equals("-pl") &&
            !reportOption.equals("-po"))
        {
            throw new IllegalArgumentException(
                    "Invalid report option. Use -pf, -pl, or -po.");
        }

        if (args.length == 3)
        {
            if (args[2] == null ||
                !args[2].startsWith("-f") ||
                args[2].length() <= 2)
            {
                throw new IllegalArgumentException(
                        "Invalid output option. Use -f<output.txt>.");
            }

            outputFile = args[2].substring(2);
        }
    }

    /**
     * Gets the input filename.
     *
     * @return input filename
     */
    public String getInputFile()
    {
        return inputFile;
    }

    /**
     * Gets the selected report option.
     *
     * @return report option
     */
    public String getReportOption()
    {
        return reportOption;
    }

    /**
     * Gets the optional output filename.
     *
     * @return output filename, or null if not specified
     */
    public String getOutputFile()
    {
        return outputFile;
    }
}