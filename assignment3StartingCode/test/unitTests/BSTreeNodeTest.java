package unitTests;

import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import implementations.BSTreeNode;

/** Tests for {@link BSTreeNode}: children, file/line records and serialization. */
public class BSTreeNodeTest
{
    private BSTreeNode node;

    @Before
    public void setUp()
    {
        node = new BSTreeNode( "QTR-4821" );
    }

    @Test
    public void testConstructor_storesElement()
    {
        assertEquals( "QTR-4821", node.getElement() );
    }

    @Test( expected = NullPointerException.class )
    public void testConstructor_null_throwsNullPointerException()
    {
        new BSTreeNode( null );
    }

    @Test
    public void testNewNode_hasNoChildren_isLeaf()
    {
        assertNull( node.getLeft() );
        assertNull( node.getRight() );
        assertTrue( node.isLeaf() );
    }

    @Test
    public void testSetLeftAndRight_areReturned()
    {
        BSTreeNode l = new BSTreeNode( "A" );
        BSTreeNode r = new BSTreeNode( "Z" );
        node.setLeft( l );
        node.setRight( r );
        assertSame( l, node.getLeft() );
        assertSame( r, node.getRight() );
        assertFalse( node.isLeaf() );
    }

    @Test
    public void testSetChild_null_clearsChild()
    {
        node.setLeft( new BSTreeNode( "A" ) );
        node.setLeft( null );
        assertNull( node.getLeft() );
    }

    @Test
    public void testSetElement_replacesElement()
    {
        node.setElement( "ZLD-1934" );
        assertEquals( "ZLD-1934", node.getElement() );
    }

    @Test( expected = NullPointerException.class )
    public void testSetElement_null_throwsNullPointerException()
    {
        node.setElement( null );
    }

    @Test
    public void testToString_returnsElement()
    {
        assertEquals( "QTR-4821", node.toString() );
    }

    @Test
    public void testNewNode_noOccurrences()
    {
        assertEquals( 0, node.getFrequency() );
        assertTrue( node.getFileNames().isEmpty() );
        assertTrue( node.getLineNumbers( "log1.txt" ).isEmpty() );
    }

    @Test
    public void testAddOccurrence_singleRecord()
    {
        node.addOccurrence( "log1.txt", 1 );
        assertEquals( 1, node.getFrequency() );
        assertEquals( Arrays.asList( "log1.txt" ), node.getFileNames() );
        assertEquals( Arrays.asList( 1 ), node.getLineNumbers( "log1.txt" ) );
    }

    @Test
    public void testAddOccurrence_sameFile_groupsLinesInOrder()
    {
        node.addOccurrence( "log1.txt", 1 );
        node.addOccurrence( "log1.txt", 8 );
        assertEquals( 2, node.getFrequency() );
        assertEquals( Arrays.asList( "log1.txt" ), node.getFileNames() );
        assertEquals( Arrays.asList( 1, 8 ), node.getLineNumbers( "log1.txt" ) );
    }

    @Test
    public void testAddOccurrence_multipleFiles_keepsFirstSeenOrder()
    {
        node.addOccurrence( "log1.txt", 2 );
        node.addOccurrence( "log1.txt", 10 );
        node.addOccurrence( "one.txt", 1 );
        node.addOccurrence( "log1.txt", 12 ); // back to an earlier file
        assertEquals( 4, node.getFrequency() );
        assertEquals( Arrays.asList( "log1.txt", "one.txt" ), node.getFileNames() );
        assertEquals( Arrays.asList( 2, 10, 12 ), node.getLineNumbers( "log1.txt" ) );
        assertEquals( Arrays.asList( 1 ), node.getLineNumbers( "one.txt" ) );
    }

    @Test
    public void testGetLineNumbers_unknownOrNullFile_returnsEmptyList()
    {
        node.addOccurrence( "log1.txt", 1 );
        assertTrue( node.getLineNumbers( "other.txt" ).isEmpty() );
        assertTrue( node.getLineNumbers( null ).isEmpty() );
    }

    @Test( expected = NullPointerException.class )
    public void testAddOccurrence_nullFile_throwsNullPointerException()
    {
        node.addOccurrence( null, 1 );
    }

    @Test( expected = IllegalArgumentException.class )
    public void testAddOccurrence_zeroLine_throwsIllegalArgumentException()
    {
        node.addOccurrence( "log1.txt", 0 );
    }

    @Test
    public void testReturnedLists_areCopies_internalStateProtected()
    {
        node.addOccurrence( "log1.txt", 1 );
        node.getFileNames().clear();
        node.getLineNumbers( "log1.txt" ).add( 99 );
        assertEquals( Arrays.asList( "log1.txt" ), node.getFileNames() );
        assertEquals( Arrays.asList( 1 ), node.getLineNumbers( "log1.txt" ) );
        assertEquals( 1, node.getFrequency() );
    }

    @Test
    public void testSetElement_keepsOccurrences()
    {
        node.addOccurrence( "log1.txt", 1 );
        node.setElement( "ZLD-1934" );
        assertEquals( 1, node.getFrequency() );
    }

    @Test
    public void testSerialization_preservesElementChildrenAndMetadata() throws Exception
    {
        BSTreeNode left = new BSTreeNode( "KXP-7752" );
        left.addOccurrence( "log1.txt", 3 );
        node.setLeft( left );
        node.addOccurrence( "log1.txt", 1 );
        node.addOccurrence( "log1.txt", 8 );
        node.addOccurrence( "one.txt", 5 );

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try ( ObjectOutputStream out = new ObjectOutputStream( bytes ) )
        {
            out.writeObject( node );
        }
        BSTreeNode copy;
        try ( ObjectInputStream in = new ObjectInputStream( new ByteArrayInputStream( bytes.toByteArray() ) ) )
        {
            copy = (BSTreeNode) in.readObject();
        }

        assertNotSame( node, copy );
        assertEquals( "QTR-4821", copy.getElement() );
        assertEquals( 3, copy.getFrequency() );
        assertEquals( Arrays.asList( "log1.txt", "one.txt" ), copy.getFileNames() );
        assertEquals( Arrays.asList( 1, 8 ), copy.getLineNumbers( "log1.txt" ) );
        assertEquals( "KXP-7752", copy.getLeft().getElement() );
        assertEquals( Arrays.asList( 3 ), copy.getLeft().getLineNumbers( "log1.txt" ) );
        assertNull( copy.getRight() );
    }

    @Test
    public void testSerialization_restoredNodeAcceptsMoreOccurrences() throws Exception
    {
        node.addOccurrence( "log1.txt", 1 );
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try ( ObjectOutputStream out = new ObjectOutputStream( bytes ) )
        {
            out.writeObject( node );
        }
        BSTreeNode copy;
        try ( ObjectInputStream in = new ObjectInputStream( new ByteArrayInputStream( bytes.toByteArray() ) ) )
        {
            copy = (BSTreeNode) in.readObject();
        }
        copy.addOccurrence( "two.txt", 4 );
        assertEquals( 2, copy.getFrequency() );
        assertEquals( Arrays.asList( "log1.txt", "two.txt" ), copy.getFileNames() );
    }
}
