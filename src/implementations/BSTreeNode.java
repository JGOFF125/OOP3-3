package implementations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
 * <p>
 * For the error-code Tracker, a node also remembers where its error code was
 * found: the name of each log file and the line numbers inside that file.
 * The total number of times the code was found is its frequency.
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
    /** Keeps old repository.ser files readable if this class changes. */
    private static final long serialVersionUID = 1L;

    /** The error code. */
    private String element;

    /** The smaller child. */
    private BSTreeNode left;

    /** The larger child. */
    private BSTreeNode right;

    /** Log file name -> line numbers where the error code was found. */
    private Map<String, List<Integer>> occurrences = new LinkedHashMap<String, List<Integer>>();

    /** Total times the error code was found. */
    private int frequency = 0;

    /**
     * Creates a node with the given element, no children and no occurrences.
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
     * Returns the element stored in this node.
     *
     * @return the element
     */
    public String getElement()
    {
        return element;
    }

    /**
     * Replaces the element stored in this node. The recorded occurrences
     * are not changed.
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
     * Returns the left child.
     *
     * @return the left child, or {@code null} if there is none
     */
    public BSTreeNode getLeft()
    {
        return left;
    }

    /**
     * Sets the left child.
     *
     * @param left the new left child; may be {@code null}
     */
    public void setLeft( BSTreeNode left )
    {
        this.left = left;
    }

    /**
     * Returns the right child.
     *
     * @return the right child, or {@code null} if there is none
     */
    public BSTreeNode getRight()
    {
        return right;
    }

    /**
     * Sets the right child.
     *
     * @param right the new right child; may be {@code null}
     */
    public void setRight( BSTreeNode right )
    {
        this.right = right;
    }

    /**
     * Tells whether this node has no children.
     *
     * @return {@code true} if both children are {@code null}
     */
    public boolean isLeaf()
    {
        return left == null && right == null;
    }

    /**
     * Records that this node's error code was found on a line of a log file.
     * Every call counts, so adding the same file and line twice counts twice.
     *
     * @param fileName   the name of the log file; must not be {@code null}
     * @param lineNumber the line number in that file; must be 1 or more
     * @throws NullPointerException     if {@code fileName} is {@code null}
     * @throws IllegalArgumentException if {@code lineNumber} is less than 1
     */
    public void addOccurrence( String fileName, int lineNumber )
        throws NullPointerException, IllegalArgumentException
    {
        if ( fileName == null )
        {
            throw new NullPointerException( "The file name must not be null." );
        }
        if ( lineNumber < 1 )
        {
            throw new IllegalArgumentException( "The line number must be 1 or more." );
        }

        // Make a new list the first time we see this file.
        List<Integer> lines = occurrences.get( fileName );
        if ( lines == null )
        {
            lines = new ArrayList<Integer>();
            occurrences.put( fileName, lines );
        }

        lines.add( lineNumber );
        frequency++;
    }

    /**
     * Returns the names of the files where this error code was found.
     *
     * @return a new list of file names in the order they were first added;
     *         empty if nothing was recorded
     */
    public List<String> getFileNames()
    {
        // Return a copy so other classes cannot change our data.
        return new ArrayList<String>( occurrences.keySet() );
    }

    /**
     * Returns the line numbers where this error code was found in one file.
     *
     * @param fileName the name of the log file
     * @return a new list of line numbers; empty if the file is unknown
     */
    public List<Integer> getLineNumbers( String fileName )
    {
        List<Integer> lines = occurrences.get( fileName );
        if ( lines == null )
        {
            return new ArrayList<Integer>();
        }
        return new ArrayList<Integer>( lines );
    }

    /**
     * Returns how many times this error code was found in all files together.
     *
     * @return the frequency; {@code 0} if nothing was recorded
     */
    public int getFrequency()
    {
        return frequency;
    }

    /**
     * Returns the element stored in this node.
     *
     * @return the element as a string
     */
    @Override
    public String toString()
    {
        return element;
    }
}
