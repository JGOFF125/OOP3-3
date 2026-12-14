package unitTests;

import static org.junit.Assert.*;

import org.junit.Test;

import appDomain.ReportWriter;
import implementations.BSTree;
import implementations.BSTreeNode;

public class ReportWriterTest
{
    @Test
    public void testInorderReport()
    {
        BSTree tree = new BSTree();
        tree.add("BBB-1234");
        tree.add("AAA-1234");

        BSTreeNode node = tree.search("AAA-1234");
        node.addOccurrence("log1.txt", 1);

        ReportWriter writer = new ReportWriter();
        String report = writer.createReport(tree, "-pf");

        assertTrue(report.contains("AAA-1234"));
        assertTrue(report.contains("BBB-1234"));
        assertTrue(report.contains("log1.txt"));

        assertTrue(report.indexOf("AAA-1234") <
                   report.indexOf("BBB-1234"));
    }

    @Test
    public void testPreorderReport()
    {
        BSTree tree = new BSTree();
        tree.add("BBB-1234");
        tree.add("AAA-1234");

        BSTreeNode node = tree.search("AAA-1234");
        node.addOccurrence("log1.txt", 5);

        ReportWriter writer = new ReportWriter();
        String report = writer.createReport(tree, "-pl");

        assertTrue(report.contains("AAA-1234"));
        assertTrue(report.contains("log1.txt"));
        assertTrue(report.contains("Line Numbers: 5"));
    }

    @Test
    public void testPostorderReport()
    {
        BSTree tree = new BSTree();
        tree.add("BBB-1234");
        tree.add("AAA-1234");

        BSTreeNode node = tree.search("AAA-1234");
        node.addOccurrence("log1.txt", 5);
        node.addOccurrence("log1.txt", 8);

        ReportWriter writer = new ReportWriter();
        String report = writer.createReport(tree, "-po");

        assertTrue(report.contains("AAA-1234"));
        assertTrue(report.contains("log1.txt"));
        assertTrue(report.contains("Line Numbers: 5, 8"));
        assertTrue(report.contains("Frequency: 2"));
    }

    @Test
    public void testInvalidReportOption()
    {
        BSTree tree = new BSTree();
        tree.add("AAA-1234");

        ReportWriter writer = new ReportWriter();

        try
        {
            writer.createReport(tree, "-px");
            fail("Expected an exception.");
        }
        catch (IllegalArgumentException e)
        {
            assertEquals("Invalid report option.", e.getMessage());
        }
    }
}