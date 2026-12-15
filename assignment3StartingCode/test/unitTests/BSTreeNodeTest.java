package unitTests;

import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.junit.Before;
import org.junit.Test;

import implementations.BSTreeNode;

/** Tests for {@link BSTreeNode}: children, file/line records and serialization */
public class BSTreeNodeTest
{
    private BSTreeNode node;

    /**
     * Creates a fresh test fixture
     */
    @Before
    public void setUp()
    {
        node = new BSTreeNode( "QTR-4821" );
    }

    /**
     * Checks constructor stores element
     */
    @Test
    public void testConstructor_storesElement()
    {
        assertEquals( "QTR-4821", node.getElement() );
    }

    /**
     * Checks constructor null throws null pointer exception
     */
    @Test( expected = NullPointerException.class )
    public void testConstructor_null_throwsNullPointerException()
    {
        new BSTreeNode( null );
    }

    /**
     * Checks new node has no children is leaf
     */
    @Test
    public void testNewNode_hasNoChildren_isLeaf()
    {
        assertNull( node.getLeft() );
        assertNull( node.getRight() );
        assertTrue( node.isLeaf() );
    }

    /**
     * Checks set left and right are returned
     */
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

    /**
     * Checks set child null clears child
     */
    @Test
    public void testSetChild_null_clearsChild()
    {
        node.setLeft( new BSTreeNode( "A" ) );
        node.setLeft( null );
        assertNull( node.getLeft() );
    }

    /**
     * Checks set element replaces element
     */
    @Test
    public void testSetElement_replacesElement()
    {
        node.setElement( "ZLD-1934" );
        assertEquals( "ZLD-1934", node.getElement() );
    }

    /**
     * Checks set element null throws null pointer exception
     */
    @Test( expected = NullPointerException.class )
    public void testSetElement_null_throwsNullPointerException()
    {
        node.setElement( null );
    }

    /**
     * Checks to string returns element
     */
    @Test
    public void testToString_returnsElement()
    {
        assertEquals( "QTR-4821", node.toString() );
    }

    /**
     * Checks new node no occurrences
     */
    @Test
    public void testNewNode_noOccurrences()
    {
        assertEquals( 0, node.getFrequency() );
        assertTrue( node.getFileNames().length == 0 );
        assertTrue( node.getLineNumbers( "log1.txt" ).length == 0 );
    }

    /**
     * Checks add occurrence single record
     */
    @Test
    public void testAddOccurrence_singleRecord()
    {
        node.addOccurrence( "log1.txt", 1 );
        assertEquals( 1, node.getFrequency() );
        assertArrayEquals( new String[] { "log1.txt" }, node.getFileNames() );
        assertArrayEquals( new int[] { 1 }, node.getLineNumbers( "log1.txt" ) );
    }

    /**
     * Checks add occurrence same file groups lines in order
     */
    @Test
    public void testAddOccurrence_sameFile_groupsLinesInOrder()
    {
        node.addOccurrence( "log1.txt", 1 );
        node.addOccurrence( "log1.txt", 8 );
        assertEquals( 2, node.getFrequency() );
        assertArrayEquals( new String[] { "log1.txt" }, node.getFileNames() );
        assertArrayEquals( new int[] { 1, 8 }, node.getLineNumbers( "log1.txt" ) );
    }

    /**
     * Checks add occurrence multiple files keeps first seen order
     */
    @Test
    public void testAddOccurrence_multipleFiles_keepsFirstSeenOrder()
    {
        node.addOccurrence( "log1.txt", 2 );
        node.addOccurrence( "log1.txt", 10 );
        node.addOccurrence( "one.txt", 1 );
        node.addOccurrence( "log1.txt", 12 ); // back to an earlier file
        assertEquals( 4, node.getFrequency() );
        assertArrayEquals( new String[] { "log1.txt", "one.txt" }, node.getFileNames() );
        assertArrayEquals( new int[] { 2, 10, 12 }, node.getLineNumbers( "log1.txt" ) );
        assertArrayEquals( new int[] { 1 }, node.getLineNumbers( "one.txt" ) );
    }

    /**
     * Checks get line numbers unknown or null file returns empty array
     */
    @Test
    public void testGetLineNumbers_unknownOrNullFile_returnsEmptyArray()
    {
        node.addOccurrence( "log1.txt", 1 );
        assertTrue( node.getLineNumbers( "other.txt" ).length == 0 );
        assertTrue( node.getLineNumbers( null ).length == 0 );
    }

    /**
     * Checks add occurrence null file throws null pointer exception
     */
    @Test( expected = NullPointerException.class )
    public void testAddOccurrence_nullFile_throwsNullPointerException()
    {
        node.addOccurrence( null, 1 );
    }

    /**
     * Checks add occurrence zero line throws illegal argument exception
     */
    @Test( expected = IllegalArgumentException.class )
    public void testAddOccurrence_zeroLine_throwsIllegalArgumentException()
    {
        node.addOccurrence( "log1.txt", 0 );
    }

    /**
     * Checks returned arrays are copies internal state protected
     */
    @Test
    public void testReturnedArrays_areCopies_internalStateProtected()
    {
        node.addOccurrence( "log1.txt", 1 );
        node.getFileNames()[0] = "changed.txt";
        node.getLineNumbers( "log1.txt" )[0] = 99;
        assertArrayEquals( new String[] { "log1.txt" }, node.getFileNames() );
        assertArrayEquals( new int[] { 1 }, node.getLineNumbers( "log1.txt" ) );
        assertEquals( 1, node.getFrequency() );
    }

    /**
     * Checks set element keeps occurrences
     */
    @Test
    public void testSetElement_keepsOccurrences()
    {
        node.addOccurrence( "log1.txt", 1 );
        node.setElement( "ZLD-1934" );
        assertEquals( 1, node.getFrequency() );
    }

    /**
     * Checks serialization preserves element children and metadata
     * @throws Exception if test setup or file access fails
     */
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
        assertArrayEquals( new String[] { "log1.txt", "one.txt" }, copy.getFileNames() );
        assertArrayEquals( new int[] { 1, 8 }, copy.getLineNumbers( "log1.txt" ) );
        assertEquals( "KXP-7752", copy.getLeft().getElement() );
        assertArrayEquals( new int[] { 3 }, copy.getLeft().getLineNumbers( "log1.txt" ) );
        assertNull( copy.getRight() );
    }

    /**
     * Checks serialization restored node accepts more occurrences
     * @throws Exception if test setup or file access fails
     */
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
        assertArrayEquals( new String[] { "log1.txt", "two.txt" }, copy.getFileNames() );
    }

    /** Checks file and line arrays grow without losing records */
    @Test
    public void metadataArraysGrow()
    {
        for (int file = 0; file < 40; file++)
        {
            for (int line = 1; line <= 100; line++)
            {
                node.addOccurrence("log" + file + ".txt", line);
            }
        }
        assertEquals(4000, node.getFrequency());
        assertEquals(40, node.getFileNames().length);
        for (String file : node.getFileNames())
        {
            int[] lines = node.getLineNumbers(file);
            assertEquals(100, lines.length);
            for (int i = 0; i < lines.length; i++)
            {
                assertEquals(i + 1, lines[i]);
            }
        }
    }
}
