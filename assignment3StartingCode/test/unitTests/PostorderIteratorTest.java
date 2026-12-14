package unitTests;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
    private static final List<String> EXPECTED = Arrays.asList( "C", "I", "F", "P", "W", "T", "M" );

    private BSTreeNode root;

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

    private static List<String> drain( Iterator it )
    {
        List<String> out = new ArrayList<String>();
        while ( it.hasNext() )
        {
            out.add( it.next() );
        }
        return out;
    }

    @Test
    public void testEmptyTree_hasNextFalse()
    {
        assertFalse( new PostorderIterator( null ).hasNext() );
    }

    @Test( expected = NoSuchElementException.class )
    public void testEmptyTree_next_throwsNoSuchElementException()
    {
        new PostorderIterator( null ).next();
    }

    @Test
    public void testSingleNode_returnsThatElementOnce()
    {
        Iterator it = new PostorderIterator( new BSTreeNode( "A" ) );
        assertTrue( it.hasNext() );
        assertEquals( "A", it.next() );
        assertFalse( it.hasNext() );
    }

    @Test
    public void testPopulatedTree_correctOrder()
    {
        assertEquals( EXPECTED, drain( new PostorderIterator( root ) ) );
    }

    @Test
    public void testHasNext_doesNotAdvance()
    {
        Iterator it = new PostorderIterator( root );
        assertTrue( it.hasNext() );
        assertTrue( it.hasNext() );
        assertEquals( EXPECTED.get( 0 ), it.next() );
    }

    @Test( expected = NoSuchElementException.class )
    public void testExhausted_next_throwsNoSuchElementException()
    {
        Iterator it = new PostorderIterator( root );
        drain( it );
        it.next();
    }

    @Test
    public void testExhausted_hasNextStaysFalse()
    {
        Iterator it = new PostorderIterator( root );
        drain( it );
        assertFalse( it.hasNext() );
        assertFalse( it.hasNext() );
    }

    @Test
    public void testTwoIterators_areIndependent()
    {
        Iterator a = new PostorderIterator( root );
        Iterator b = new PostorderIterator( root );
        a.next();
        a.next();
        assertEquals( EXPECTED.get( 0 ), b.next() );
        assertEquals( EXPECTED.get( 2 ), a.next() );
    }

    @Test
    public void testIterator_unaffectedByLaterTreeChanges()
    {
        Iterator it = new PostorderIterator( root );
        root.getLeft().setLeft( null );  // remove C
        root.getRight().setRight( null ); // remove W
        root.getLeft().setRight( new BSTreeNode( "Z" ) ); // replace I with Z
        root.setElement( "Q" );
        assertEquals( EXPECTED, drain( it ) );
    }

    @Test
    public void testNewIterator_seesCurrentTree()
    {
        root.getRight().setRight( null ); // remove W
        List<String> expected = new ArrayList<String>( EXPECTED );
        expected.remove( "W" );
        assertEquals( expected, drain( new PostorderIterator( root ) ) );
    }

    @Test
    public void testSkewedTree_returnsAllElements()
    {
        BSTreeNode a = new BSTreeNode( "A" );
        BSTreeNode b = new BSTreeNode( "B" );
        BSTreeNode c = new BSTreeNode( "C" );
        a.setRight( b );
        b.setRight( c );
        List<String> got = drain( new PostorderIterator( a ) );
        assertEquals( 3, got.size() );
        assertTrue( got.containsAll( Arrays.asList( "A", "B", "C" ) ) );
    }
}
