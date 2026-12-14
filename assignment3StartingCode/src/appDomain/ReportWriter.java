package appDomain;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import implementations.BSTree;
import implementations.BSTreeNode;
import utilities.Iterator;

/**
 * Creates reports for the error codes stored in the BST.
 */
public class ReportWriter
{
    /**
     * Creates a report using the selected traversal.
     *
     * @param tree the BST containing error codes
     * @param option the selected report option
     * @return the completed report
     */
    public String createReport(BSTree tree, String option)
    {
        StringBuilder report = new StringBuilder();
        Iterator iterator;

        if (option.equals("-pf"))
        {
            iterator = tree.inorderIterator();
        }
        else if (option.equals("-pl"))
        {
            iterator = tree.preorderIterator();
        }
        else if (option.equals("-po"))
        {
            iterator = tree.postorderIterator();
        }
        else
        {
            throw new IllegalArgumentException("Invalid report option.");
        }

        while (iterator.hasNext())
        {
            String code = iterator.next();
            BSTreeNode node = tree.search(code);

            report.append("Error Code: ").append(code).append("\n");

            List<String> files = node.getFileNames();

            for (String file : files)
            {
                report.append("File: ").append(file).append("\n");

                if (!option.equals("-pf"))
                {
                    List<Integer> lines = node.getLineNumbers(file);

                    report.append("Line Numbers: ");

                    for (int i = 0; i < lines.size(); i++)
                    {
                        report.append(lines.get(i));

                        if (i < lines.size() - 1)
                        {
                            report.append(", ");
                        }
                    }

                    report.append("\n");
                }
            }

            if (option.equals("-po"))
            {
                report.append("Frequency: ")
                      .append(node.getFrequency())
                      .append("\n");
            }

            report.append("\n");
        }

        return report.toString();
    }

    /**
     * Prints the report or saves it to a file.
     *
     * @param report the report contents
     * @param outputFile the output filename, or null to print
     * @throws IOException if the output file cannot be written
     */
    public void writeReport(String report, String outputFile) throws IOException
    {
        if (outputFile == null)
        {
            System.out.print(report);
        }
        else
        {
            Files.writeString(
                    Path.of(outputFile),
                    report,
                    StandardCharsets.UTF_8);
        }
    }
}