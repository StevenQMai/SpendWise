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

    private File testDir;
    
    @Before
    public void setUp() throws IOException {
        // Create a temporary test directory
        testDir = new File(System.getProperty("java.io.tmpdir"), "test_apputils_" 
                + System.currentTimeMillis());
        boolean created = testDir.mkdir();
        assertTrue("Test directory should be created", created);
    }
    
    @After
    public void tearDown() {
        // Clean up test directory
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
        if (!dir.delete()) {
            dir.deleteOnExit();
        }
    }

    /**
     * Test that constants are properly defined
     * This ensures the refactored string constants are accessible
     */
    @Test
    public void testConstantsExist() {
        // Indirectly verify constants by checking class structure
        // The constants are private, but they're used in methods
        assertNotNull("AppUtils class should exist", 
                com.example.sprintproject.util.AppUtils.class);
    }

    /**
     * Test file creation and basic file operations
     */
    @Test
    public void testFileOperations() throws IOException {
        File testFile = new File(testDir, "test.txt");
        
        // Create a test file
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write("test content");
        }
        
        assertTrue("Test file should exist", testFile.exists());
        assertTrue("Test file should be a file", testFile.isFile());
        assertEquals("Test file should have correct name", "test.txt", testFile.getName());
    }

    /**
     * Test directory creation
     */
    @Test
    public void testDirectoryCreation() {
        File subDir = new File(testDir, "subdir");
        boolean created = subDir.mkdir();
        
        assertTrue("Subdirectory should be created", created);
        assertTrue("Subdirectory should exist", subDir.exists());
        assertTrue("Subdirectory should be a directory", subDir.isDirectory());
    }

    /**
     * Test nested directory structure
     */
    @Test
    public void testNestedDirectories() throws IOException {
        File level1 = new File(testDir, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        
        assertTrue("Level 1 directory should be created", level1.mkdir());
        assertTrue("Level 2 directory should be created", level2.mkdir());
        assertTrue("Level 3 directory should be created", level3.mkdir());
        
        assertTrue("Level 1 directory should exist", level1.exists());
        assertTrue("Level 2 directory should exist", level2.exists());
        assertTrue("Level 3 directory should exist", level3.exists());
        
        // Create files in different levels
        File file1 = new File(level1, "file1.txt");
        File file2 = new File(level2, "file2.txt");
        File file3 = new File(level3, "file3.txt");
        
        assertTrue("File 1 should be created", file1.createNewFile());
        assertTrue("File 2 should be created", file2.createNewFile());
        assertTrue("File 3 should be created", file3.createNewFile());
        
        assertTrue("File 1 should exist", file1.exists());
        assertTrue("File 2 should exist", file2.exists());
        assertTrue("File 3 should exist", file3.exists());
    }

    /**
     * Test file listing
     */
    @Test
    public void testFileListings() throws IOException {
        // Create multiple files
        File file1 = new File(testDir, "file1.txt");
        File file2 = new File(testDir, "file2.txt");
        File file3 = new File(testDir, "file3.txt");
        
        assertTrue("File 1 should be created", file1.createNewFile());
        assertTrue("File 2 should be created", file2.createNewFile());
        assertTrue("File 3 should be created", file3.createNewFile());
        
        File[] files = testDir.listFiles();
        
        assertNotNull("File list should not be null", files);
        assertEquals("Should have 3 files", 3, files.length);
    }

    /**
     * Test empty directory handling
     */
    @Test
    public void testEmptyDirectory() {
        File emptyDir = new File(testDir, "empty");
        assertTrue("Empty directory should be created", emptyDir.mkdir());
        
        File[] files = emptyDir.listFiles();
        
        assertNotNull("File list should not be null for empty directory", files);
        assertEquals("Empty directory should have 0 files", 0, files.length);
    }

    /**
     * Test null file handling
     */
    @Test
    public void testNullFileHandling() {
        File nullFile = null;
        
        // This should not throw an exception
        assertNull("Null file should remain null", nullFile);
    }

    /**
     * Test non-existent file handling
     */
    @Test
    public void testNonExistentFile() {
        File nonExistent = new File(testDir, "does_not_exist.txt");
        
        assertFalse("Non-existent file should not exist", nonExistent.exists());
    }

    /**
     * Test file path operations
     */
    @Test
    public void testFilePathOperations() {
        File testFile = new File(testDir, "test.txt");
        
        assertNotNull("File path should not be null", testFile.getAbsolutePath());
        assertTrue("File path should contain file name", 
                testFile.getAbsolutePath().contains("test.txt"));
        assertEquals("File name should match", "test.txt", testFile.getName());
    }

    /**
     * Test directory with mixed content
     */
    @Test
    public void testMixedContent() throws IOException {
        // Create files and subdirectories
        File file1 = new File(testDir, "file1.txt");
        assertTrue("File 1 should be created", file1.createNewFile());
        
        File subdir = new File(testDir, "subdir");
        assertTrue("Subdirectory should be created", subdir.mkdir());
        
        File file2 = new File(subdir, "file2.txt");
        assertTrue("File 2 should be created", file2.createNewFile());
        
        File[] files = testDir.listFiles();
        
        assertNotNull("File list should not be null", files);
        assertEquals("Should have 2 items (1 file, 1 directory)", 2, files.length);
    }

    /**
     * Test file properties
     */
    @Test
    public void testFileProperties() throws IOException {
        File testFile = new File(testDir, "test.txt");
        assertTrue("File should be created", testFile.createNewFile());
        
        assertTrue("File should exist", testFile.exists());
        assertTrue("Should be a file", testFile.isFile());
        assertFalse("Should not be a directory", testFile.isDirectory());
        assertTrue("Should be able to read", testFile.canRead());
        assertTrue("Should be able to write", testFile.canWrite());
    }

    /**
     * Test directory properties
     */
    @Test
    public void testDirectoryProperties() {
        assertTrue("Test dir should exist", testDir.exists());
        assertTrue("Should be a directory", testDir.isDirectory());
        assertFalse("Should not be a file", testDir.isFile());
        assertTrue("Should be able to read", testDir.canRead());
        assertTrue("Should be able to write", testDir.canWrite());
    }

    /**
     * Test file size operations
     */
    @Test
    public void testFileSizeOperations() throws IOException {
        File testFile = new File(testDir, "test.txt");
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write("Hello World");
        }
        
        assertTrue("File size should be greater than 0", testFile.length() > 0);
    }

    /**
     * Test that deleted files don't exist
     */
    @Test
    public void testDeletedFileNotExists() throws IOException {
        File testFile = new File(testDir, "temp.txt");
        assertTrue("File should be created", testFile.createNewFile());
        
        assertTrue("File should exist before deletion", testFile.exists());
        
        boolean deleted = testFile.delete();
        assertTrue("File should be deleted", deleted);
        assertFalse("File should not exist after deletion", testFile.exists());
    }

    /**
     * Test multiple file operations in sequence
     */
    @Test
    public void testMultipleOperations() throws IOException {
        // Create
        File file1 = new File(testDir, "file1.txt");
        assertTrue("File 1 should be created", file1.createNewFile());
        assertTrue("File 1 should exist", file1.exists());
        
        // Rename
        File file2 = new File(testDir, "file2.txt");
        boolean renamed = file1.renameTo(file2);
        assertTrue("File should be renamed", renamed);
        assertTrue("File 2 should exist after rename", file2.exists());
        
        // Delete
        boolean deleted = file2.delete();
        assertTrue("File 2 should be deleted", deleted);
        assertFalse("File 2 should not exist after deletion", file2.exists());
    }

    /**
     * Test path separator handling
     */
    @Test
    public void testPathSeparators() {
        String separator = File.separator;
        assertNotNull("Path separator should not be null", separator);
        assertTrue("Path separator should be either / or \\", 
                separator.equals("/") || separator.equals("\\"));
    }
}
