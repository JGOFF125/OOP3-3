package appDomain;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Handles and validates command-line arguments for the Tracker application
 */
public class CommandLineOptions
{
    private String inputFile;
    private String reportOption;
    private String outputFile;

    /**
     * Reads and validates the command-line arguments
     *
     * Expected format:
     * {@code java -jar Tracker.jar <input.txt> -pf/-pl/-po [-f<output.txt>]}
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

        if (reportOption == null || (!reportOption.equals("-pf") &&
            !reportOption.equals("-pl") &&
            !reportOption.equals("-po")))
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
            if (outputFile.isBlank())
            {
                throw new IllegalArgumentException("Output filename is required");
            }
        }
    }

    /**
     * Gets the input filename
     *
     * @return input filename
     */
    public String getInputFile()
    {
        return inputFile;
    }

    /**
     * Gets the selected report option
     *
     * @return report option
     */
    public String getReportOption()
    {
        return reportOption;
    }

    /**
     * Gets the optional output filename
     *
     * @return output filename, or null if not specified
     */
    public String getOutputFile()
    {
        return outputFile;
    }

    /**
     * Checks file paths before processing can change the repository
     * @param repository binary repository path
     * @throws IOException if a path cannot be resolved
     * @throws IllegalArgumentException if input, output, or repository paths overlap
     */
    public void validatePaths(Path repository) throws IOException
    {
        Path input = Path.of(inputFile);
        if (sameFile(input, repository))
        {
            throw new IllegalArgumentException("Input cannot be the repository file");
        }
        if (outputFile != null)
        {
            Path output = Path.of(outputFile);
            if (sameFile(output, input) || sameFile(output, repository))
            {
                throw new IllegalArgumentException("Output cannot replace the input or repository");
            }
            Path parent = output.toAbsolutePath().getParent();
            if (Files.isDirectory(output) || !Files.isDirectory(parent))
            {
                throw new IllegalArgumentException("Output needs a filename in an existing folder");
            }
        }
    }

    /**
     * Compares paths including existing links to the same file
     * @param first first path
     * @param second second path
     * @return true when both paths identify the same file
     * @throws IOException if either path cannot be resolved
     */
    private boolean sameFile(Path first, Path second) throws IOException
    {
        if (Files.exists(first) && Files.exists(second) && Files.isSameFile(first, second))
        {
            return true;
        }
        return resolvedPath(first).equals(resolvedPath(second));
    }

    /**
     * Resolves links in existing parents even before a file is created
     * @param path path to resolve
     * @return resolved absolute path
     * @throws IOException if an existing parent cannot be resolved
     */
    private Path resolvedPath(Path path) throws IOException
    {
        Path absolute = path.toAbsolutePath();
        Path existing = absolute;
        while (existing != null && !Files.exists(existing))
        {
            existing = existing.getParent();
        }
        return existing == null ? absolute.normalize()
                : existing.toRealPath().resolve(existing.relativize(absolute)).normalize();
    }
}
