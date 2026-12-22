package com.example.myapplication;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.*;

public class StudentCounterUnitTest {

    @Test
    public void testSequentialDocumentIdFormatting() {
        assertEquals("Student-01", formatDocumentId(1));
        assertEquals("Student-02", formatDocumentId(2));
        assertEquals("Student-03", formatDocumentId(3));
        assertEquals("Student-04", formatDocumentId(4));
        assertEquals("Student-10", formatDocumentId(10));
    }

    @Test
    public void testValidationLogic() {
        assertTrue(isValidInput("John Doe", "7W"));
        assertFalse(isValidInput("", "7W"));
        assertFalse(isValidInput("John Doe", ""));
        assertFalse(isValidInput("   ", "7W"));
        assertFalse(isValidInput("John Doe", "   "));
    }

    @Test
    public void testCounterContinuation() {
        int initialCounter = 3; // Simulating 3 existing records (Student-01, Student-02, Student-03)
        int nextCounter = initialCounter + 1;
        String nextDocId = formatDocumentId(nextCounter);

        assertEquals(4, nextCounter);
        assertEquals("Student-04", nextDocId);
    }

    private String formatDocumentId(int counter) {
        return String.format(Locale.US, "Student-%02d", counter);
    }

    private boolean isValidInput(String name, String section) {
        return name != null && !name.trim().isEmpty() && section != null && !section.trim().isEmpty();
    }
}
