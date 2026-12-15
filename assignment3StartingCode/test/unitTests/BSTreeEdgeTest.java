package unitTests;

import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.NoSuchElementException;

import org.junit.Before;
import org.junit.Test;

import implementations.BSTree;
import implementations.BSTreeNode;
import utilities.Iterator;

/**
 * Extra edge-case tests for {@link BSTree}, written by Member 2 on top of the
 * supplied {@code BSTreeTest}. They focus on lopsided trees, removal of nodes
 * that have a child, duplicate handling, preserved node metadata,
 * serialization and iterator independence
 */
public class BSTreeEdgeTest
{
    /** The tree under test, re-created before every test */
    private BSTree tree;

    /** Creates a fresh empty tree */
    @Before
    public void setUp()
    {
        tree = new BSTree();
    }

    /**
     * Reads every remaining element of an iterator into one string
     *
     * @param it the iterator to read
     * @return the elements joined by commas
     */
    private String drain( Iterator it )
    {
        StringBuilder sb = new StringBuilder();
        while ( it.hasNext() )
        {
            if ( sb.length() > 0 )
            {
                sb.append( ',' );
            }
            sb.append( it.next() );
        }
        return sb.toString();
    }

    // -----------------------------------------------------------------------
    // Lopsided trees
    // -----------------------------------------------------------------------

    /** Ascending inserts make a right-leaning chain whose height equals its size */
    @Test
    public void testAdd_ascendingOrder_heightEqualsSize()
    {
        for ( char c = 'A'; c <= 'J'; c++ )
        {
            assertTrue( tree.add( String.valueOf( c ) ) );
        }
        assertEquals( 10, tree.size() );
        assertEquals( 10, tree.getHeight() );
        assertEquals( "A,B,C,D,E,F,G,H,I,J", drain( tree.inorderIterator() ) );
    }

    /** Descending inserts make a left-leaning chain whose height equals its size */
    @Test
    public void testAdd_descendingOrder_heightEqualsSize()
    {
        for ( char c = 'J'; c >= 'A'; c-- )
        {
            tree.add( String.valueOf( c ) );
        }
        assertEquals( 10, tree.getHeight() );
        assertEquals( "A", tree.findMin().getElement() );
        assertEquals( "J", tree.findMax().getElement() );
    }

    /** A very deep chain does not overflow the stack */
    @Test
    public void testLargeAscendingChain_doesNotOverflow()
    {
        for ( int i = 0; i < 20000; i++ )
        {
            tree.add( String.format( "%06d", i ) );
        }
        assertEquals( 20000, tree.size() );
        assertEquals( 20000, tree.getHeight() );
        assertEquals( "000000", tree.removeMin().getElement() );
        assertEquals( "019999", tree.removeMax().getElement() );
        assertEquals( 19998, tree.size() );
    }

    // -----------------------------------------------------------------------
    // Duplicates and ordering
    // -----------------------------------------------------------------------

    /** Adding a duplicate returns false and leaves the size alone */
    @Test
    public void testAdd_duplicate_returnsFalseAndSizeUnchanged()
    {
        assertTrue( tree.add( "ABC-0001" ) );
        assertFalse( tree.add( "ABC-0001" ) );
        assertEquals( 1, tree.size() );
    }

    /** A duplicate add does not replace the existing node or lose its metadata */
    @Test
    public void testAdd_duplicate_keepsExistingNodeAndMetadata()
    {
        tree.add( "ABC-0001" );
        BSTreeNode before = tree.search( "ABC-0001" );
        before.addOccurrence( "log1.txt", 4 );

        tree.add( "ABC-0001" );

        BSTreeNode after = tree.search( "ABC-0001" );
        assertSame( before, after );
        assertEquals( 1, after.getFrequency() );
        assertEquals( 1, after.getLineNumbers( "log1.txt" ).length );
    }

    /** The empty string is a valid element and sorts first */
    @Test
    public void testAdd_emptyString_sortsFirst()
    {
        tree.add( "B" );
        tree.add( "" );
        assertEquals( "", tree.findMin().getElement() );
        assertTrue( tree.contains( "" ) );
    }

    /** Ordering is lexicographic and case-sensitive, so upper case sorts before lower case */
    @Test
    public void testOrdering_isCaseSensitive()
    {
        tree.add( "b" );
        tree.add( "B" );
        tree.add( "a" );
        assertEquals( "B,a,b", drain( tree.inorderIterator() ) );
    }

    /** Error codes with the same prefix are ordered by their digits */
    @Test
    public void testOrdering_errorCodes()
    {
        tree.add( "ZLD-1934" );
        tree.add( "ABC-0001" );
        tree.add( "ABC-9999" );
        tree.add( "ZLD-0002" );
        assertEquals( "ABC-0001,ABC-9999,ZLD-0002,ZLD-1934", drain( tree.inorderIterator() ) );
    }

    // -----------------------------------------------------------------------
    // Search
    // -----------------------------------------------------------------------

    /** Search on an empty tree returns null rather than failing */
    @Test
    public void testSearch_emptyTree_returnsNull()
    {
        assertNull( tree.search( "X" ) );
        assertFalse( tree.contains( "X" ) );
    }

    /** Search returns the very node stored in the tree, so metadata added to it sticks */
    @Test
    public void testSearch_returnsLiveNode()
    {
        tree.add( "M" );
        tree.search( "M" ).addOccurrence( "a.txt", 1 );
        tree.search( "M" ).addOccurrence( "b.txt", 2 );
        assertEquals( 2, tree.search( "M" ).getFrequency() );
        assertEquals( 2, tree.search( "M" ).getFileNames().length );
    }

    /** Searching for something that sorts below, above or between elements finds nothing */
    @Test
    public void testSearch_missingValues_returnNull()
    {
        tree.add( "M" );
        tree.add( "F" );
        tree.add( "T" );
        assertNull( tree.search( "A" ) );
        assertNull( tree.search( "Z" ) );
        assertNull( tree.search( "G" ) );
    }

    // -----------------------------------------------------------------------
    // Removing the minimum and maximum
    // -----------------------------------------------------------------------

    /** Removing the min keeps the min's right subtree in the tree */
    @Test
    public void testRemoveMin_minHasRightChild_childIsKept()
    {
        tree.add( "M" );
        tree.add( "F" );
        tree.add( "C" );
        tree.add( "D" );
        BSTreeNode removed = tree.removeMin();
        assertEquals( "C", removed.getElement() );
        assertNull( removed.getRight() );
        assertEquals( 3, tree.size() );
        assertEquals( "D,F,M", drain( tree.inorderIterator() ) );
        assertEquals( "D", tree.findMin().getElement() );
    }

    /** Removing the min when it is the root promotes the root's right child */
    @Test
    public void testRemoveMin_rootIsMin_rightChildBecomesRoot()
    {
        tree.add( "A" );
        tree.add( "B" );
        tree.add( "C" );
        BSTreeNode removed = tree.removeMin();
        assertEquals( "A", removed.getElement() );
        assertEquals( "B", tree.getRoot().getElement() );
        assertEquals( 2, tree.size() );
    }

    /** Removing the max keeps the max's left subtree in the tree */
    @Test
    public void testRemoveMax_maxHasLeftChild_childIsKept()
    {
        tree.add( "M" );
        tree.add( "T" );
        tree.add( "W" );
        tree.add( "U" );
        BSTreeNode removed = tree.removeMax();
        assertEquals( "W", removed.getElement() );
        assertNull( removed.getLeft() );
        assertEquals( "M,T,U", drain( tree.inorderIterator() ) );
        assertEquals( "U", tree.findMax().getElement() );
    }

    /** Removing the max when it is the root promotes the root's left child */
    @Test
    public void testRemoveMax_rootIsMax_leftChildBecomesRoot()
    {
        tree.add( "C" );
        tree.add( "B" );
        tree.add( "A" );
        BSTreeNode removed = tree.removeMax();
        assertEquals( "C", removed.getElement() );
        assertEquals( "B", tree.getRoot().getElement() );
    }

    /** The removed node keeps its recorded metadata so the caller can still read it */
    @Test
    public void testRemoveMin_returnedNodeKeepsMetadata()
    {
        tree.add( "B" );
        tree.add( "A" );
        tree.search( "A" ).addOccurrence( "x.txt", 7 );
        BSTreeNode removed = tree.removeMin();
        assertEquals( 1, removed.getFrequency() );
        assertEquals( 7, removed.getLineNumbers( "x.txt" )[0] );
    }

    /** Repeated removeMin drains the tree in ascending order and ends empty */
    @Test
    public void testRemoveMin_untilEmpty_returnsAscendingOrder()
    {
        String[] input = { "M", "F", "T", "C", "I", "P", "W", "A", "Z" };
        for ( String s : input )
        {
            tree.add( s );
        }
        StringBuilder sb = new StringBuilder();
        while ( !tree.isEmpty() )
        {
            sb.append( tree.removeMin().getElement() );
        }
        assertEquals( "ACFIMPTWZ", sb.toString() );
        assertEquals( 0, tree.size() );
        assertEquals( 0, tree.getHeight() );
        assertNull( tree.removeMin() );
    }

    /** Repeated removeMax drains the tree in descending order and ends empty */
    @Test
    public void testRemoveMax_untilEmpty_returnsDescendingOrder()
    {
        String[] input = { "M", "F", "T", "C", "I", "P", "W", "A", "Z" };
        for ( String s : input )
        {
            tree.add( s );
        }
        StringBuilder sb = new StringBuilder();
        while ( !tree.isEmpty() )
        {
            sb.append( tree.removeMax().getElement() );
        }
        assertEquals( "ZWTPMIFCA", sb.toString() );
        assertNull( tree.removeMax() );
    }

    /** After removing both ends, the other elements are still reachable */
    @Test
    public void testRemoveMinAndMax_middleElementsRemain()
    {
        for ( String s : new String[] { "M", "F", "T", "C", "W" } )
        {
            tree.add( s );
        }
        tree.removeMin();
        tree.removeMax();
        assertEquals( "F,M,T", drain( tree.inorderIterator() ) );
        assertTrue( tree.contains( "M" ) );
        assertFalse( tree.contains( "C" ) );
        assertFalse( tree.contains( "W" ) );
    }

    // -----------------------------------------------------------------------
    // Clear and reuse
    // -----------------------------------------------------------------------

    /** A cleared tree can be filled again */
    @Test
    public void testClear_thenAdd_treeWorksAgain()
    {
        tree.add( "A" );
        tree.add( "B" );
        tree.clear();
        assertTrue( tree.isEmpty() );
        assertNull( tree.findMin() );
        assertNull( tree.findMax() );
        assertTrue( tree.add( "A" ) );
        assertEquals( 1, tree.size() );
        assertEquals( "A", tree.getRoot().getElement() );
    }

    // -----------------------------------------------------------------------
    // Iterators
    // -----------------------------------------------------------------------

    /** An exhausted iterator throws NoSuchElementException */
    @Test( expected = NoSuchElementException.class )
    public void testIterator_exhausted_throwsNoSuchElementException()
    {
        tree.add( "A" );
        Iterator it = tree.inorderIterator();
        it.next();
        it.next();
    }

    /** An iterator of an empty tree throws NoSuchElementException on next() */
    @Test( expected = NoSuchElementException.class )
    public void testIterator_emptyTree_nextThrows()
    {
        tree.preorderIterator().next();
    }

    /** Changes made to the tree after an iterator is created do not affect that iterator */
    @Test
    public void testIterator_isIndependentOfLaterChanges()
    {
        tree.add( "M" );
        tree.add( "F" );
        tree.add( "T" );
        Iterator it = tree.inorderIterator();

        tree.add( "A" );
        tree.removeMax();
        tree.clear();

        assertEquals( "F,M,T", drain( it ) );
    }

    /** Two iterators of the same tree move independently */
    @Test
    public void testIterator_twoIteratorsAreIndependent()
    {
        tree.add( "B" );
        tree.add( "A" );
        tree.add( "C" );
        Iterator first = tree.inorderIterator();
        Iterator second = tree.inorderIterator();
        assertEquals( "A", first.next() );
        assertEquals( "B", first.next() );
        assertEquals( "A", second.next() );
    }

    /** Asking for the same iterator again starts a new full pass */
    @Test
    public void testIterator_canBeRequestedRepeatedly()
    {
        tree.add( "B" );
        tree.add( "A" );
        assertEquals( drain( tree.inorderIterator() ), drain( tree.inorderIterator() ) );
    }

    /** Pre-order and post-order work on a lopsided tree */
    @Test
    public void testIterators_lopsidedTree_orders()
    {
        tree.add( "C" );
        tree.add( "B" );
        tree.add( "A" );
        tree.add( "D" );
        assertEquals( "C,B,A,D", drain( tree.preorderIterator() ) );
        assertEquals( "A,B,D,C", drain( tree.postorderIterator() ) );
        assertEquals( "A,B,C,D", drain( tree.inorderIterator() ) );
    }

    // -----------------------------------------------------------------------
    // Serialization
    // -----------------------------------------------------------------------

    /**
     * Writes the tree to memory and reads it back
     *
     * @param original the tree to copy
     * @return the restored tree
     * @throws Exception if serialization fails
     */
    private BSTree roundTrip( BSTree original ) throws Exception
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try ( ObjectOutputStream out = new ObjectOutputStream( bytes ) )
        {
            out.writeObject( original );
        }
        try ( ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream( bytes.toByteArray() ) ) )
        {
            return (BSTree) in.readObject();
        }
    }

    /**
     * A serialized tree comes back with the same elements, size and height
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void testSerialization_preservesStructure() throws Exception
    {
        for ( String s : new String[] { "M", "F", "T", "C", "I", "P", "W" } )
        {
            tree.add( s );
        }
        BSTree copy = roundTrip( tree );
        assertEquals( tree.size(), copy.size() );
        assertEquals( tree.getHeight(), copy.getHeight() );
        assertEquals( drain( tree.preorderIterator() ), drain( copy.preorderIterator() ) );
    }

    /**
     * Node metadata survives serialization
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void testSerialization_preservesMetadata() throws Exception
    {
        tree.add( "ZLD-1934" );
        tree.search( "ZLD-1934" ).addOccurrence( "log1.txt", 3 );
        tree.search( "ZLD-1934" ).addOccurrence( "log1.txt", 9 );
        tree.search( "ZLD-1934" ).addOccurrence( "one.txt", 1 );

        BSTree copy = roundTrip( tree );
        BSTreeNode node = copy.search( "ZLD-1934" );
        assertNotNull( node );
        assertEquals( 3, node.getFrequency() );
        assertEquals( 2, node.getFileNames().length );
        assertEquals( 2, node.getLineNumbers( "log1.txt" ).length );
    }

    /**
     * An empty tree can be serialized and restored
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void testSerialization_emptyTree() throws Exception
    {
        BSTree copy = roundTrip( tree );
        assertTrue( copy.isEmpty() );
        assertEquals( 0, copy.getHeight() );
    }

    /**
     * A restored tree keeps working: new elements can be added to it
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void testSerialization_restoredTreeAcceptsNewElements() throws Exception
    {
        tree.add( "B" );
        BSTree copy = roundTrip( tree );
        assertFalse( copy.add( "B" ) );
        assertTrue( copy.add( "A" ) );
        assertEquals( 2, copy.size() );
    }

    /** Checks all snapshots handle a deep chain without recursive calls */
    @Test
    public void deepIteratorSnapshotsStayIndependent()
    {
        BSTreeNode root = new BSTreeNode("0");
        BSTreeNode current = root;
        for (int i = 1; i < 30000; i++)
        {
            BSTreeNode next = new BSTreeNode(Integer.toString(i));
            current.setRight(next);
            current = next;
        }
        Iterator[] snapshots = {
                new implementations.InorderIterator(root),
                new implementations.PreorderIterator(root),
                new implementations.PostorderIterator(root)};
        root.setRight(null);
        root.setElement("changed");
        for (int order = 0; order < snapshots.length; order++)
        {
            int count = 0;
            while (snapshots[order].hasNext())
            {
                int expected = order == 2 ? 29999 - count : count;
                assertEquals(Integer.toString(expected), snapshots[order].next());
                count++;
            }
            assertEquals(30000, count);
        }
    }
}
