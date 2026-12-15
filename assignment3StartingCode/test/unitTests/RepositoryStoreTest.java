package unitTests;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import appDomain.LogProcessor;
import appDomain.RepositoryStore;
import implementations.BSTree;

/** Checks repository round trips and failed writes */
public class RepositoryStoreTest
{
    private Path directory;
    private Path repository;
    private RepositoryStore store;

    /**
     * Creates an isolated repository location
     * @throws IOException if setup fails
     */
    @Before
    public void setUp() throws IOException
    {
        directory = Files.createTempDirectory("tracker-store-test-");
        repository = directory.resolve("repository.ser");
        store = new RepositoryStore();
    }

    /** Removes temporary files */
    @After
    public void tearDown()
    {
        for (File file : directory.toFile().listFiles())
        {
            assertTrue(file.delete());
        }
        assertTrue(directory.toFile().delete());
    }

    /**
     * Checks missing repositories create empty trees without writing files
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void missingRepositoryStartsEmpty() throws Exception
    {
        assertTrue(store.load(repository).isEmpty());
        assertFalse(Files.exists(repository));
    }

    /**
     * Checks empty trees survive serialization
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void emptyTreeRoundTrip() throws Exception
    {
        store.save(repository, new BSTree());
        assertTrue(store.load(repository).isEmpty());
    }

    /**
     * Checks tree shape and occurrence metadata survive serialization
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void treeAndMetadataRoundTrip() throws Exception
    {
        BSTree tree = new BSTree();
        tree.add("MID-0001");
        tree.add("ABC-0002");
        tree.add("XYZ-0003");
        tree.search("ABC-0002").addOccurrence("one.txt", 2);
        tree.search("ABC-0002").addOccurrence("two.txt", 8);
        store.save(repository, tree);
        BSTree restored = store.load(repository);
        assertEquals(3, restored.size());
        assertEquals("MID-0001", restored.getRoot().getElement());
        assertEquals(2, restored.search("ABC-0002").getFrequency());
        assertArrayEquals(new int[] {8}, restored.search("ABC-0002").getLineNumbers("two.txt"));
        assertNotSame(tree, restored);
    }

    /**
     * Checks scanning after a reload preserves earlier files
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void nextRunAddsToPreviousRecords() throws Exception
    {
        Path first = Files.writeString(directory.resolve("one.txt"), "ABC-0001\n");
        Path second = Files.writeString(directory.resolve("two.txt"), "ABC-0001\nXYZ-0002\n");
        LogProcessor processor = new LogProcessor();
        BSTree tree = store.load(repository);
        processor.scan(first, tree);
        store.save(repository, tree);
        tree = new RepositoryStore().load(repository);
        processor.scan(second, tree);
        store.save(repository, tree);
        BSTree restored = new RepositoryStore().load(repository);
        assertEquals(2, restored.size());
        assertEquals(2, restored.search("ABC-0001").getFrequency());
        assertArrayEquals(new int[] {1}, restored.search("ABC-0001").getLineNumbers(first.toString()));
        assertTrue(restored.contains("XYZ-0002"));
    }

    /**
     * Checks corrupt files are reported and left unchanged
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void corruptRepositoryIsPreserved() throws Exception
    {
        byte[] original = new byte[] {1, 2, 3, 4, 5};
        Files.write(repository, original);
        assertThrows(IOException.class, () -> store.load(repository));
        assertArrayEquals(original, Files.readAllBytes(repository));
    }

    /**
     * Checks empty files are not treated as missing repositories
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = IOException.class)
    public void emptyRepositoryIsReported() throws Exception
    {
        Files.createFile(repository);
        store.load(repository);
    }

    /**
     * Checks serialized values of the wrong type are rejected
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = InvalidObjectException.class)
    public void wrongObjectTypeIsRejected() throws Exception
    {
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(repository)))
        {
            output.writeObject("wrong object");
        }
        store.load(repository);
    }

    /**
     * Checks a serialized null is not accepted as a tree
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = InvalidObjectException.class)
    public void nullStoredObjectIsRejected() throws Exception
    {
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(repository)))
        {
            output.writeObject(null);
        }
        store.load(repository);
    }

    /**
     * Checks failed serialization leaves the previous repository intact
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void failedSavePreservesPreviousRepository() throws Exception
    {
        BSTree original = new BSTree();
        original.add("OLD-0001");
        store.save(repository, original);
        byte[] before = Files.readAllBytes(repository);
        assertThrows(NotSerializableException.class, () -> store.save(repository, new BrokenTree()));
        assertArrayEquals(before, Files.readAllBytes(repository));
        assertTrue(store.load(repository).contains("OLD-0001"));
        assertEquals(1, directory.toFile().listFiles().length);
    }

    /**
     * Checks successful saves replace earlier repository contents
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void successfulSaveReplacesPreviousTree() throws Exception
    {
        BSTree first = new BSTree();
        first.add("OLD-0001");
        store.save(repository, first);
        BSTree second = new BSTree();
        second.add("NEW-0002");
        store.save(repository, second);
        assertTrue(store.load(repository).contains("NEW-0002"));
        assertFalse(store.load(repository).contains("OLD-0001"));
        assertEquals(1, directory.toFile().listFiles().length);
    }

    /**
     * Checks repository filenames can contain spaces
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void repositoryPathCanContainSpaces() throws Exception
    {
        Path spaced = directory.resolve("saved records.ser");
        store.save(spaced, new BSTree());
        assertTrue(store.load(spaced).isEmpty());
    }

    /**
     * Checks missing parent directories are reported
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = IOException.class)
    public void missingParentIsReported() throws Exception
    {
        store.save(directory.resolve("missing/repository.ser"), new BSTree());
    }

    /**
     * Checks directories are rejected as repository input
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = IOException.class)
    public void directoryCannotBeLoaded() throws Exception
    {
        store.load(directory);
    }

    /**
     * Checks null load paths are rejected
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = NullPointerException.class)
    public void nullLoadPathIsRejected() throws Exception
    {
        store.load(null);
    }

    /**
     * Checks null save paths are rejected
     * @throws Exception if test setup or file access fails
     */
    @Test(expected = NullPointerException.class)
    public void nullSavePathIsRejected() throws Exception
    {
        store.save(null, new BSTree());
    }

    /**
     * Checks null trees are rejected before creating files
     * @throws Exception if test setup or file access fails
     */
    @Test
    public void nullTreeDoesNotCreateRepository() throws Exception
    {
        assertThrows(NullPointerException.class, () -> store.save(repository, null));
        assertFalse(Files.exists(repository));
        assertEquals(0, directory.toFile().listFiles().length);
    }

    /** Supplies a nonserializable field to exercise failed writes */
    private static class BrokenTree extends BSTree
    {
        private static final long serialVersionUID = 1L;
        @SuppressWarnings("unused")
        private final Object unsupported = new Object();
    }
}
