package implementations;

import java.util.Arrays;
import java.util.NoSuchElementException;
import utilities.Iterator;

/**
 * An {@link Iterator} that visits a binary search tree in
 * <strong>post-order</strong> order (left, right, root)
 * <p>
 * The iterator saves a copy of all elements when it is created, so later
 * changes to the tree do not affect it
 * </p>
 */
public class PostorderIterator implements Iterator
{
    private String[] elements = new String[16];
    private int count;
    private int position;

    /**
     * Saves the traversal before any later tree changes
     * @param root starting node, or null for an empty tree
     */
    public PostorderIterator(BSTreeNode root)
    {
        BSTreeNode[] stack = new BSTreeNode[16];
        int top = 0;
        if (root != null)
        {
            stack[top++] = root;
        }
        while (top > 0)
        {
            BSTreeNode current = stack[--top];
            save(current.getElement());
            if (top + 2 > stack.length)
            {
                stack = Arrays.copyOf(stack, stack.length * 2);
            }
            if (current.getLeft() != null)
            {
                stack[top++] = current.getLeft();
            }
            if (current.getRight() != null)
            {
                stack[top++] = current.getRight();
            }
        }
        for (int i = 0; i < count / 2; i++)
        {
            String swap = elements[i];
            elements[i] = elements[count - 1 - i];
            elements[count - 1 - i] = swap;
        }
    }

    /**
     * Adds a value to the private snapshot
     * @param element value to save
     */
    private void save(String element)
    {
        if (count == elements.length)
        {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        elements[count++] = element;
    }

    /** {@inheritDoc} */
    @Override
    public boolean hasNext()
    {
        return position < count;
    }

    /** {@inheritDoc} */
    @Override
    public String next() throws NoSuchElementException
    {
        if (!hasNext())
        {
            throw new NoSuchElementException("There are no more elements");
        }
        return elements[position++];
    }
}
