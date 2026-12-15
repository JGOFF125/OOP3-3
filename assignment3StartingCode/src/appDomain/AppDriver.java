package appDomain;

import java.io.IOException;
import java.nio.file.Path;

import implementations.BSTree;

/**
 * Main class for the Error Tracker application
 */
public class AppDriver
{
	/**
	 * Starts the Error Tracker application
	 *
	 * @param args command-line arguments
	 */
    public static void main(String[] args)
    {
        try
        {
            // Read command-line arguments
            CommandLineOptions options = new CommandLineOptions(args);
            options.validatePaths(RepositoryStore.DEFAULT_PATH);

            // Load the existing repository
            RepositoryStore store = new RepositoryStore();
            BSTree tree = store.load(RepositoryStore.DEFAULT_PATH);

            // Process the input log file
            LogProcessor processor = new LogProcessor();
            processor.scan(Path.of(options.getInputFile()), tree);

            // Save the updated tree
            store.save(RepositoryStore.DEFAULT_PATH, tree);

            // Generate the report
            ReportWriter writer = new ReportWriter();
            String report = writer.createReport(tree, options.getReportOption());

            // Print or save the report
            writer.writeReport(report, options.getOutputFile());
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Error: " + e.getMessage());
        }
        catch (IOException e)
        {
            System.out.println("File error: " + e.getMessage());
        }
        catch (ClassNotFoundException e)
        {
            System.out.println("Repository error: " + e.getMessage());
        }
    }
}
