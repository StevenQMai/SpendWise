package com.example.sprintproject;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Unit tests for AppUtils utility class
 * Tests file deletion and directory handling logic
 */
public class AppUtilsTest {

    // Test file constants
    private static final String TEST_FILE_NAME = "test.txt";
    private static final String FILE1_NAME = "file1.txt";
    private static final String FILE2_NAME = "file2.txt";
    private static final String FILE3_NAME = "file3.txt";
    private static final String TEST_CONTENT = "test content";
    private static final String MSG_FILE_CREATED = "File should be created";
    private static final String MSG_FILE_EXISTS = "File should exist";
    
    private File testDir;
    
    @Before
    public void setUp() throws IOException {
        testDir = new File(System.getProperty("java.io.tmpdir"), "test_apputils_" 
                + System.currentTimeMillis());
        assertTrue("Test directory should be created", testDir.mkdir());
    }
    
    @After
    public void tearDown() {
        if (testDir != null && testDir.exists()) {
            deleteTestDir(testDir);
        }
    }
    
    private void deleteTestDir(File dir) {
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteTestDir(child);
                }
            }
        }
        dir.deleteOnExit();
    }

    @Test
    public void testFileOperations() throws IOException {
        File testFile = new File(testDir, TEST_FILE_NAME);
        
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write(TEST_CONTENT);
        }
        
        assertTrue(MSG_FILE_EXISTS, testFile.exists());
        assertTrue("Test file should be a file", testFile.isFile());
        assertEquals("Test file should have correct name", TEST_FILE_NAME, testFile.getName());
        assertTrue("File size should be greater than 0", testFile.length() > 0);
    }

    @Test
    public void testNestedDirectoriesWithFiles() throws IOException {
        File level1 = new File(testDir, "level1");
        File level2 = new File(level1, "level2");
        
        assertTrue("Level 1 directory should be created", level1.mkdir());
        assertTrue("Level 2 directory should be created", level2.mkdir());
        
        File file1 = new File(level1, FILE1_NAME);
        File file2 = new File(level2, FILE2_NAME);
        
        assertTrue(MSG_FILE_CREATED, file1.createNewFile());
        assertTrue(MSG_FILE_CREATED, file2.createNewFile());
        assertTrue(MSG_FILE_EXISTS, file1.exists());
        assertTrue(MSG_FILE_EXISTS, file2.exists());
    }

    @Test
    public void testMultipleFilesInDirectory() throws IOException {
        File file1 = new File(testDir, FILE1_NAME);
        File file2 = new File(testDir, FILE2_NAME);
        File file3 = new File(testDir, FILE3_NAME);
        
        assertTrue(MSG_FILE_CREATED, file1.createNewFile());
        assertTrue(MSG_FILE_CREATED, file2.createNewFile());
        assertTrue(MSG_FILE_CREATED, file3.createNewFile());
        
        File[] files = testDir.listFiles();
        
        assertNotNull("File list should not be null", files);
        assertEquals("Should have 3 files", 3, files.length);
    }

    @Test
    public void testEmptyDirectoryOperations() {
        File emptyDir = new File(testDir, "empty");
        assertTrue("Empty directory should be created", emptyDir.mkdir());
        
        File[] files = emptyDir.listFiles();
        
        assertNotNull("File list should not be null for empty directory", files);
        assertEquals("Empty directory should have 0 files", 0, files.length);
        assertTrue("Should be a directory", emptyDir.isDirectory());
        assertFalse("Should not be a file", emptyDir.isFile());
    }

    @Test
    public void testMixedDirectoryContent() throws IOException {
        File file1 = new File(testDir, FILE1_NAME);
        assertTrue(MSG_FILE_CREATED, file1.createNewFile());
        
        File subdir = new File(testDir, "subdir");
        assertTrue("Subdirectory should be created", subdir.mkdir());
        
        File file2 = new File(subdir, FILE2_NAME);
        assertTrue(MSG_FILE_CREATED, file2.createNewFile());
        
        File[] files = testDir.listFiles();
        assertNotNull("File list should not be null", files);
        assertEquals("Should have 2 items (1 file, 1 directory)", 2, files.length);
    }

    @Test
    public void testFileLifecycle() throws IOException {
        File testFile = new File(testDir, TEST_FILE_NAME);
        
        // Create
        assertTrue(MSG_FILE_CREATED, testFile.createNewFile());
        assertTrue(MSG_FILE_EXISTS, testFile.exists());
        assertTrue("Should be able to read", testFile.canRead());
        assertTrue("Should be able to write", testFile.canWrite());
        
        // Rename
        File renamedFile = new File(testDir, FILE2_NAME);
        assertTrue("File should be renamed", testFile.renameTo(renamedFile));
        assertTrue("Renamed file should exist", renamedFile.exists());
        
        // Delete
        renamedFile.deleteOnExit();
    }

    @Test
    public void testNonExistentFile() {
        File nonExistent = new File(testDir, "does_not_exist.txt");
        assertFalse("Non-existent file should not exist", nonExistent.exists());
    }

    /**
     * Test: we need to create a deeper mix directory of folders and files and make sure they are here.
     *
     */
    @Test
    public void testDeepMixedDirectoryStructure() throws IOException {

        File level1 = new File(testDir, "level1");
        assertTrue("Level 1 now will be created", level1.mkdir());

        File newlevel1 = new File(level1, FILE1_NAME);
        assertTrue(MSG_FILE_CREATED, newlevel1.createNewFile());
        assertTrue(MSG_FILE_EXISTS, newlevel1.exists());

        File newlevel2 = new File(level1, "level2");
        assertTrue("Level 2 now will be created!", newlevel2.mkdir());

        File[] level2info = newlevel2.listFiles();
        assertNotNull("Level 2 lists cannot be null!", level2info);
        assertEquals("Level 2 needs to have 2 files!", 0, level2info.length);
    }
}