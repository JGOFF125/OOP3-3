package implementations;

import java.io.Serializable;
import java.util.Arrays;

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
    /**
 * A concrete Binary Search Tree (BST) implementation for use in CPRG 304
 * at SAIT
 * <p>
 * This class implements {@link BSTreeADT} and provides full functionality
 * for all standard BST operations, including insertion, search, removal of
 * minimum and maximum nodes, and three styles of tree traversal via
 * iterators. Elements are ordered using the natural lexicographic ordering
 * of {@link String} via {@link String#compareTo(String)}
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTree<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the tree. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its implementations
 * </p>
 */
    private static final long serialVersionUID = 1L;

    /** The top node of the tree, or {@code null} when the tree is empty */
    private BSTreeNode root;

    /** The number of elements currently stored in the tree */
    private int size;

    /**
     * Creates an empty binary search tree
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
     * definition the supplied unit tests expect
     * </p>
     */
    @Override
    public int getHeight()
    {
        if ( root == null )
        {
            return 0;
        }

        // Count levels without recursive calls
        int height = 0;
        BSTreeNode[] level = new BSTreeNode[] {root};
        int levelSize = 1;
        while (levelSize > 0)
        {
            height++;
            BSTreeNode[] nextLevel = new BSTreeNode[Math.max(2, levelSize)];
            int nextSize = 0;
            for (int i = 0; i < levelSize; i++)
            {
                BSTreeNode node = level[i];
                if (nextSize + 2 > nextLevel.length)
                {
                    nextLevel = Arrays.copyOf(nextLevel, nextLevel.length * 2);
                }
                if (node.getLeft() != null)
                {
                    nextLevel[nextSize++] = node.getLeft();
                }
                if (node.getRight() != null)
                {
                    nextLevel[nextSize++] = node.getRight();
                }
            }
            level = nextLevel;
            levelSize = nextSize;
        }
        return height;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size()
    {
        return size;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear()
    {
        root = null;
        size = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains( String entry ) throws NullPointerException
    {
        return search( entry ) != null;
    }

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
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
                // Duplicates are not allowed; the existing node is untouched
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

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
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
     * {@inheritDoc}
     * <p>
     * The smallest node has no left child, so its right subtree (if any) takes
     * its place. The returned node is removed from the tree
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
     * {@inheritDoc}
     * <p>
     * The largest node has no right child, so its left subtree (if any) takes
     * its place. The returned node is removed from the tree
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

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator inorderIterator()
    {
        return new InorderIterator(root);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator preorderIterator()
    {
        return new PreorderIterator(root);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator postorderIterator()
    {
        return new PostorderIterator(root);
    }

}
