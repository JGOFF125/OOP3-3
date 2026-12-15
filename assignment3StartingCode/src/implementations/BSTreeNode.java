package implementations;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.Arrays;

/**
 * A single node in a Binary Search Tree (BST), used as the building block
 * for BST implementations in CPRG 304 at SAIT.
 * <p>
 * Each node stores a {@link String} element and maintains references to its
 * left and right child nodes. The left child holds a value that is
 * lexicographically less than this node's element, and the right child holds
 * a value that is lexicographically greater, consistent with BST ordering
 * via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTreeNode<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the node. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its usages.
 * </p>
 */
public class BSTreeNode implements Serializable
{
    private static final long serialVersionUID = 1L;
    private String element;
    private BSTreeNode left;
    private BSTreeNode right;
    private String[] fileNames = new String[4];
    private int[][] lineNumbers = new int[4][];
    private int[] lineCounts = new int[4];
    private int fileCount;
    private int frequency;
    private Object occurrences;

    /**
     * Creates a node with the given element, no children and no occurrences
     *
     * @param element the error code to store; must not be {@code null}
     * @throws NullPointerException if {@code element} is {@code null}
     */
    public BSTreeNode( String element ) throws NullPointerException
    {
        if ( element == null )
        {
            throw new NullPointerException( "The element must not be null." );
        }
        this.element = element;
    }

    /**
     * Returns the element stored in this node
     *
     * @return the element
     */
    public String getElement()
    {
        return element;
    }

    /**
     * Replaces the element stored in this node. The recorded occurrences
     * are not changed
     *
     * @param element the new element; must not be {@code null}
     * @throws NullPointerException if {@code element} is {@code null}
     */
    public void setElement( String element ) throws NullPointerException
    {
        if ( element == null )
        {
            throw new NullPointerException( "The element must not be null." );
        }
        this.element = element;
    }

    /**
     * Returns the left child
     *
     * @return the left child, or {@code null} if there is none
     */
    public BSTreeNode getLeft()
    {
        return left;
    }

    /**
     * Sets the left child
     *
     * @param left the new left child; may be {@code null}
     */
    public void setLeft( BSTreeNode left )
    {
        this.left = left;
    }

    /**
     * Returns the right child
     *
     * @return the right child, or {@code null} if there is none
     */
    public BSTreeNode getRight()
    {
        return right;
    }

    /**
     * Sets the right child
     *
     * @param right the new right child; may be {@code null}
     */
    public void setRight( BSTreeNode right )
    {
        this.right = right;
    }

    /**
     * Tells whether this node has no children
     *
     * @return {@code true} if both children are {@code null}
     */
    public boolean isLeaf()
    {
        return left == null && right == null;
    }

    /**
     * Records one occurrence and keeps each file's lines together
     * @param fileName log filename
     * @param lineNumber original line number starting at one
     * @throws NullPointerException if the filename is null
     * @throws IllegalArgumentException if the line number is below one
     */
    public void addOccurrence(String fileName, int lineNumber)
    {
        if (fileName == null)
        {
            throw new NullPointerException("Filename is missing");
        }
        if (lineNumber < 1)
        {
            throw new IllegalArgumentException("Line number must start at one");
        }
        int index = findFile(fileName);
        if (index < 0)
        {
            if (fileCount == fileNames.length)
            {
                int capacity = fileNames.length * 2;
                fileNames = Arrays.copyOf(fileNames, capacity);
                lineNumbers = Arrays.copyOf(lineNumbers, capacity);
                lineCounts = Arrays.copyOf(lineCounts, capacity);
            }
            index = fileCount++;
            fileNames[index] = fileName;
            lineNumbers[index] = new int[4];
        }
        if (lineCounts[index] == lineNumbers[index].length)
        {
            lineNumbers[index] = Arrays.copyOf(lineNumbers[index], lineNumbers[index].length * 2);
        }
        lineNumbers[index][lineCounts[index]++] = lineNumber;
        frequency++;
    }

    /**
     * Returns a copy of filenames in their first-seen order
     * @return recorded filenames
     */
    public String[] getFileNames()
    {
        return Arrays.copyOf(fileNames, fileCount);
    }

    /**
     * Returns a copy of the original line numbers for a file
     * @param fileName filename to look up
     * @return recorded lines, or an empty array for an unknown file
     */
    public int[] getLineNumbers(String fileName)
    {
        int index = findFile(fileName);
        return index < 0 ? new int[0] : Arrays.copyOf(lineNumbers[index], lineCounts[index]);
    }

    /**
     * Returns the number of occurrences across all files
     * @return total recorded occurrences
     */
    public int getFrequency()
    {
        return frequency;
    }

    /**
     * Finds a filename without exposing the stored arrays
     * @param fileName filename to look up
     * @return matching index, or minus one when missing
     */
    private int findFile(String fileName)
    {
        for (int i = 0; i < fileCount; i++)
        {
            if (fileNames[i].equals(fileName))
            {
                return i;
            }
        }
        return -1;
    }

    /**
     * Restores array storage or converts metadata from older repositories
     * @param input stored node data
     * @throws IOException if the stored metadata is invalid
     * @throws ClassNotFoundException if a stored class is unavailable
     */
    @SuppressWarnings("rawtypes")
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException
    {
        input.defaultReadObject();
        if (fileNames == null)
        {
            fileNames = new String[4];
            lineNumbers = new int[4][];
            lineCounts = new int[4];
            fileCount = 0;
            frequency = 0;
            // Convert old metadata once, then keep only arrays
            if (!(occurrences instanceof java.util.Map))
            {
                throw new InvalidObjectException("Stored occurrence metadata is missing");
            }
            java.util.Map old = (java.util.Map) occurrences;
            for (Object key : old.keySet())
            {
                Object value = old.get(key);
                if (!(key instanceof String) || !(value instanceof java.util.List))
                {
                    throw new InvalidObjectException("Stored occurrence metadata is invalid");
                }
                for (Object line : (java.util.List) value)
                {
                    if (!(line instanceof Integer) || ((Integer) line).intValue() < 1)
                    {
                        throw new InvalidObjectException("Stored line number is invalid");
                    }
                    addOccurrence((String) key, ((Integer) line).intValue());
                }
            }
            occurrences = null;
        }
    }

    /**
     * Returns the stored error code
     * @return error code
     */
    @Override
    public String toString()
    {
        return element;
    }
}
