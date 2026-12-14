package implementations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Stack;

import utilities.BSTreeADT;
import utilities.Iterator;

/**
 * A concrete Binary Search Tree (BST) implementation for use in CPRG 304
 * at SAIT.
 * <p>
 * This class implements {@link BSTreeADT} and provides full functionality
 * for all standard BST operations, including insertion, search, removal of
 * minimum and maximum nodes, and three styles of tree traversal via
 * iterators. Elements are ordered using the natural lexicographic ordering
 * of {@link String} via {@link String#compareTo(String)}.
 * </p>
 * <p>
 * Each unique element is stored in exactly one {@link BSTreeNode}. Adding an
 * element that already exists leaves the tree unchanged, so the metadata
 * kept by the existing node (file names and line numbers) is never lost.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTree<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the tree. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its implementations.
 * </p>
 */
public class BSTree implements BSTreeADT, Serializable
{
    /** Keeps old repository.ser files readable if this class changes. */
    private static final long serialVersionUID = 1L;

    /** The top node of the tree, or {@code null} when the tree is empty. */
    private BSTreeNode root;

    /** The number of elements currently stored in the tree. */
    private int size;

    /**
     * Creates an empty binary search tree.
     */
    public BSTree()
    {
        root = null;
        size = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BSTreeNode getRoot() throws NullPointerException
    {
        if ( root == null )
        {
            throw new NullPointerException( "The tree is empty and has no root." );
        }
        return root;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The height counts nodes along the longest path from the root: an empty
     * tree is 0, a tree with only a root is 1, and so on. This is the
     * definition the supplied unit tests expect.
     * </p>
     */
    @Override
    public int getHeight()
    {
        if ( root == null )
        {
            return 0;
        }

        // Walk the tree level by level
        int height = 0;
        ArrayList<BSTreeNode> level = new ArrayList<BSTreeNode>();
        level.add( root );

        while ( !level.isEmpty() )
        {
            height++;
            ArrayList<BSTreeNode> nextLevel = new ArrayList<BSTreeNode>();
            for ( BSTreeNode node : level )
            {
                if ( node.getLeft() != null )
                {
                    nextLevel.add( node.getLeft() );
                }
                if ( node.getRight() != null )
                {
                    nextLevel.add( node.getRight() );
                }
            }
            level = nextLevel;
        }
        return height;
    }

    @Override
    public int size()
    {
        return size;
    }

    @Override
    public boolean isEmpty()
    {
        return size == 0;
    }

    @Override
    public void clear()
    {
        root = null;
        size = 0;
    }

    @Override
    public boolean contains( String entry ) throws NullPointerException
    {
        return search( entry ) != null;
    }

    @Override
    public BSTreeNode search( String entry ) throws NullPointerException
    {
        if ( entry == null )
        {
            throw new NullPointerException( "The entry must not be null." );
        }

        BSTreeNode current = root;
        while ( current != null )
        {
            int comparison = entry.compareTo( current.getElement() );
            if ( comparison == 0 )
            {
                return current;
            }
            current = ( comparison < 0 ) ? current.getLeft() : current.getRight();
        }
        return null;
    }

    @Override
    public boolean add( String newEntry ) throws NullPointerException
    {
        if ( newEntry == null )
        {
            throw new NullPointerException( "The new entry must not be null." );
        }

        if ( root == null )
        {
            root = new BSTreeNode( newEntry );
            size++;
            return true;
        }

        BSTreeNode current = root;
        while ( true )
        {
            int comparison = newEntry.compareTo( current.getElement() );
            if ( comparison == 0 )
            {
                // Duplicates are not allowed; the existing node is untouched.
                return false;
            }

            if ( comparison < 0 )
            {
                if ( current.getLeft() == null )
                {
                    current.setLeft( new BSTreeNode( newEntry ) );
                    size++;
                    return true;
                }
                current = current.getLeft();
            }
            else
            {
                if ( current.getRight() == null )
                {
                    current.setRight( new BSTreeNode( newEntry ) );
                    size++;
                    return true;
                }
                current = current.getRight();
            }
        }
    }

    @Override
    public BSTreeNode findMin()
    {
        if ( root == null )
        {
            return null;
        }

        BSTreeNode current = root;
        while ( current.getLeft() != null )
        {
            current = current.getLeft();
        }
        return current;
    }

    @Override
    public BSTreeNode findMax()
    {
        if ( root == null )
        {
            return null;
        }

        BSTreeNode current = root;
        while ( current.getRight() != null )
        {
            current = current.getRight();
        }
        return current;
    }

    /**
     * <p>
     * The smallest node has no left child, so its right subtree (if any) takes
     * its place. The returned node is removed from the tree.
     * </p>
     */
    @Override
    public BSTreeNode removeMin()
    {
        if ( root == null )
        {
            return null;
        }

        BSTreeNode removed;
        if ( root.getLeft() == null )
        {
            removed = root;
            root = root.getRight();
        }
        else
        {
            BSTreeNode parent = root;
            while ( parent.getLeft().getLeft() != null )
            {
                parent = parent.getLeft();
            }
            removed = parent.getLeft();
            parent.setLeft( removed.getRight() );
        }

        removed.setRight( null );
        size--;
        return removed;
    }

    /**
     * <p>
     * The largest node has no right child, so its left subtree (if any) takes
     * its place. The returned node is removed from the tree.
     * </p>
     */
    @Override
    public BSTreeNode removeMax()
    {
        if ( root == null )
        {
            return null;
        }

        BSTreeNode removed;
        if ( root.getRight() == null )
        {
            removed = root;
            root = root.getLeft();
        }
        else
        {
            BSTreeNode parent = root;
            while ( parent.getRight().getRight() != null )
            {
                parent = parent.getRight();
            }
            removed = parent.getRight();
            parent.setRight( removed.getLeft() );
        }

        removed.setLeft( null );
        size--;
        return removed;
    }

    @Override
    public Iterator inorderIterator()
    {
        // TODO: replace with Sebastian's InorderIterator
        return new TempIterator( collect( 0 ) );
    }

    public Iterator preorderIterator()
    {
        // TODO: replace with Sebastian's PreorderIterator
        return new TempIterator( collect( 1 ) );
    }

    @Override
    public Iterator postorderIterator()
    {
        // TODO: replace with Sebastian's PostorderIterator
        return new TempIterator( collect( 2 ) );
    }

    // -----------------------------------------------------------------------
    // TEMPORARY placeholder – will be replaced with Sebastian's iterator code
    // -----------------------------------------------------------------------

    /**
     * Collects the elements in the requested order (0 = in-order,
     * 1 = pre-order, 2 = post-order).
     *
     * @param order the traversal order
     * @return a new list holding the elements in that order
     */
    private ArrayList<String> collect( int order )
    {
        ArrayList<String> result = new ArrayList<String>();
        if ( root == null )
        {
            return result;
        }

        if ( order == 1 )
        {
            Stack<BSTreeNode> stack = new Stack<BSTreeNode>();
            stack.push( root );
            while ( !stack.isEmpty() )
            {
                BSTreeNode node = stack.pop();
                result.add( node.getElement() );
                if ( node.getRight() != null )
                {
                    stack.push( node.getRight() );
                }
                if ( node.getLeft() != null )
                {
                    stack.push( node.getLeft() );
                }
            }
        }
        else if ( order == 0 )
        {
            Stack<BSTreeNode> stack = new Stack<BSTreeNode>();
            BSTreeNode current = root;
            while ( current != null || !stack.isEmpty() )
            {
                while ( current != null )
                {
                    stack.push( current );
                    current = current.getLeft();
                }
                current = stack.pop();
                result.add( current.getElement() );
                current = current.getRight();
            }
        }
        else
        {
            // Reverse of "root, right, left" is "left, right, root".
            Stack<BSTreeNode> stack = new Stack<BSTreeNode>();
            stack.push( root );
            while ( !stack.isEmpty() )
            {
                BSTreeNode node = stack.pop();
                result.add( 0, node.getElement() );
                if ( node.getLeft() != null )
                {
                    stack.push( node.getLeft() );
                }
                if ( node.getRight() != null )
                {
                    stack.push( node.getRight() );
                }
            }
        }
        return result;
    }

    /**
     * Temporary iterator over a private snapshot of the elements.
     */
    private static class TempIterator implements Iterator
    {
        /** The snapshot of the elements. */
        private final ArrayList<String> items;

        /** The position of the next element. */
        private int position = 0;

        /**
         * Creates the iterator.
         *
         * @param items the snapshot to walk through
         */
        TempIterator( ArrayList<String> items )
        {
            this.items = items;
        }

        @Override
        public boolean hasNext()
        {
            return position < items.size();
        }

        @Override
        public String next() throws NoSuchElementException
        {
            if ( !hasNext() )
            {
                throw new NoSuchElementException( "No more elements." );
            }
            return items.get( position++ );
        }
    }
}
