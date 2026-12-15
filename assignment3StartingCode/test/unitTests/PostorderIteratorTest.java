package unitTests;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.NoSuchElementException;

import org.junit.Before;
import org.junit.Test;

import implementations.PostorderIterator;
import implementations.BSTreeNode;
import utilities.Iterator;

/**
 * Tests for {@link PostorderIterator}. The tree is built by hand:
 * <pre>
 *       M
 *      / \
 *     F   T
 *    / \ / \
 *   C  I P  W
 * </pre>
 * Expected order: C, I, F, P, W, T, M
 */
public class PostorderIteratorTest
{
    private static final String[] EXPECTED = { "C", "I", "F", "P", "W", "T", "M" };

    private BSTreeNode root;

    /**
     * Creates a fresh test fixture
     */
    @Before
    public void setUp()
    {
        root = new BSTreeNode( "M" );
        BSTreeNode f = new BSTreeNode( "F" );
        BSTreeNode t = new BSTreeNode( "T" );
        f.setLeft( new BSTreeNode( "C" ) );
        f.setRight( new BSTreeNode( "I" ) );
        t.setLeft( new BSTreeNode( "P" ) );
        t.setRight( new BSTreeNode( "W" ) );
        root.setLeft( f );
        root.setRight( t );
    }

    /**
     * Collects the remaining snapshot values
     * @param it iterator to read
     * @return remaining snapshot values
     */
    private static String[] drain(Iterator it)
    {
        String[] out = new String[8];
        int size = 0;
        while (it.hasNext())
        {
            if (size == out.length)
            {
                out = Arrays.copyOf(out, out.length * 2);
            }
            out[size++] = it.next();
        }
        return Arrays.copyOf(out, size);
    }

    /**
     * Checks empty tree has next false
     */
    @Test
    public void testEmptyTree_hasNextFalse()
    {
        assertFalse( new PostorderIterator( null ).hasNext() );
    }

    /**
     * Checks empty tree next throws no such element exception
     */
    @Test( expected = NoSuchElementException.class )
    public void testEmptyTree_next_throwsNoSuchElementException()
    {
        new PostorderIterator( null ).next();
    }

    /**
     * Checks single node returns that element once
     */
    @Test
    public void testSingleNode_returnsThatElementOnce()
    {
        Iterator it = new PostorderIterator( new BSTreeNode( "A" ) );
        assertTrue( it.hasNext() );
        assertEquals( "A", it.next() );
        assertFalse( it.hasNext() );
    }

    /**
     * Checks populated tree correct order
     */
    @Test
    public void testPopulatedTree_correctOrder()
    {
        assertArrayEquals( EXPECTED, drain( new PostorderIterator( root ) ) );
    }

    /**
     * Checks has next does not advance
     */
    @Test
    public void testHasNext_doesNotAdvance()
    {
        Iterator it = new PostorderIterator( root );
        assertTrue( it.hasNext() );
        assertTrue( it.hasNext() );
        assertEquals( EXPECTED[0], it.next() );
    }

    /**
     * Checks exhausted next throws no such element exception
     */
    @Test( expected = NoSuchElementException.class )
    public void testExhausted_next_throwsNoSuchElementException()
    {
        Iterator it = new PostorderIterator( root );
        drain( it );
        it.next();
    }

    /**
     * Checks exhausted has next stays false
     */
    @Test
    public void testExhausted_hasNextStaysFalse()
    {
        Iterator it = new PostorderIterator( root );
        drain( it );
        assertFalse( it.hasNext() );
        assertFalse( it.hasNext() );
    }

    /**
     * Checks two iterators are independent
     */
    @Test
    public void testTwoIterators_areIndependent()
    {
        Iterator a = new PostorderIterator( root );
        Iterator b = new PostorderIterator( root );
        a.next();
        a.next();
        assertEquals( EXPECTED[0], b.next() );
        assertEquals( EXPECTED[2], a.next() );
    }

    /**
     * Checks iterator unaffected by later tree changes
     */
    @Test
    public void testIterator_unaffectedByLaterTreeChanges()
    {
        Iterator it = new PostorderIterator( root );
        root.getLeft().setLeft( null );  // remove C
        root.getRight().setRight( null ); // remove W
        root.getLeft().setRight( new BSTreeNode( "Z" ) ); // replace I with Z
        root.setElement( "Q" );
        assertArrayEquals( EXPECTED, drain( it ) );
    }

    /**
     * Checks new iterator sees current tree
     */
    @Test
    public void testNewIterator_seesCurrentTree()
    {
        root.getRight().setRight( null ); // remove W
        String[] expected = {"C", "I", "F", "P", "T", "M"};
        assertArrayEquals( expected, drain( new PostorderIterator( root ) ) );
    }

    /**
     * Checks skewed tree returns all elements
     */
    @Test
    public void testSkewedTree_returnsAllElements()
    {
        BSTreeNode a = new BSTreeNode( "A" );
        BSTreeNode b = new BSTreeNode( "B" );
        BSTreeNode c = new BSTreeNode( "C" );
        a.setRight( b );
        b.setRight( c );
        String[] got = drain( new PostorderIterator( a ) );
        assertEquals( 3, got.length );
        Arrays.sort(got);
        assertArrayEquals(new String[] {"A", "B", "C"}, got);
    }
}
