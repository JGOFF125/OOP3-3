package appDomain;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

import implementations.BSTree;

/** Loads and saves the tree without replacing it when loading fails */
public class RepositoryStore
{
    /** Default repository path in the current working directory */
    public static final Path DEFAULT_PATH = Path.of("repository.ser");

    /** Creates a repository store */
    public RepositoryStore()
    {
    }

    /**
     * Restores the tree or creates an empty one when the file is absent
     * Invalid or incompatible repositories are reported to the caller
     *
     * @param file repository path
     * @return restored tree, or a new tree for a missing file
     * @throws IOException if the repository is unreadable or invalid
     * @throws ClassNotFoundException if a stored class is unavailable
     * @throws NullPointerException if the path is null
     */
    public BSTree load(Path file) throws IOException, ClassNotFoundException
    {
        Objects.requireNonNull(file, "Repository path is missing");
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS))
        {
            return new BSTree();
        }

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file)))
        {
            Object stored = input.readObject();
            if (!(stored instanceof BSTree))
            {
                throw new InvalidObjectException("Repository does not contain a BSTree");
            }
            return (BSTree) stored;
        }
    }

    /**
     * Serializes the complete tree before replacing the previous repository
     * The caller should stop after a failed load instead of saving an empty tree
     *
     * @param file repository path
     * @param tree tree and metadata to save
     * @throws IOException if serialization or replacement fails
     * @throws NullPointerException if either argument is null
     */
    public void save(Path file, BSTree tree) throws IOException
    {
        Objects.requireNonNull(file, "Repository path is missing");
        Objects.requireNonNull(tree, "Tree is missing");
        Path target = file.toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), "tracker-", ".tmp");
        try
        {
            // Finish writing before replacing the old file
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temporary)))
            {
                output.writeObject(tree);
            }
            try
            {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException exception)
            {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally
        {
            Files.deleteIfExists(temporary);
        }
    }
}
