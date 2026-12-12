package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import utilities.Iterator;

/**
 * An {@link Iterator} that visits a binary search tree in
 * <strong>in-order</strong> order (left, root, right).
 * <p>
 * The iterator saves a copy of all elements when it is created, so later
 * changes to the tree do not affect it.
 * </p>
 */
public class InorderIterator implements Iterator
{
    /** The saved elements. */
    private List<String> elements = new ArrayList<String>();

    /** Position of the next element. */
    private int position = 0;

    /**
     * Creates an iterator for the tree that starts at the given node.
     *
     * @param root the root node of the tree; {@code null} means an empty tree
     */
    public InorderIterator( BSTreeNode root )
    {
        saveElements( root );
    }

    /**
     * Saves the elements of a (sub)tree into the list.
     *
     * @param node the root of the (sub)tree; can be {@code null}
     */
    private void saveElements( BSTreeNode node )
    {
        if ( node == null )
        {
            return;
        }

        saveElements( node.getLeft() );
        elements.add( node.getElement() );
        saveElements( node.getRight() );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasNext()
    {
        return position < elements.size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String next() throws NoSuchElementException
    {
        if ( !hasNext() )
        {
            throw new NoSuchElementException( "There are no more elements." );
        }
        String element = elements.get( position );
        position++;
        return element;
    }
}
