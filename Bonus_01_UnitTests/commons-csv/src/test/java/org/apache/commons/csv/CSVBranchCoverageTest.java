/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package org.apache.commons.csv;

import static org.apache.commons.io.IOUtils.EOF;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import org.junit.jupiter.api.Test;

/**
 * Exercises optional format settings, end-of-input handling, and encoding error paths.
 */
class CSVBranchCoverageTest {

    @Test
    void testBulkEofDoesNotAddBytes() throws IOException {
        try (ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("\u00e9"), StandardCharsets.UTF_8, true)) {
            final char[] chars = { 'x', 'y' };
            assertEquals(1, reader.read(chars, 1, 1));
            assertEquals(2, reader.getBytesRead());
            assertEquals(EOF, reader.read(chars, 0, chars.length));
            assertArrayEquals(new char[] { 'x', '\u00e9' }, chars);
            assertEquals(2, reader.getBytesRead());
            assertEquals(EOF, reader.getLastChar());
        }
    }

    @Test
    void testEofAfterCarriageReturnDoesNotAddLine() throws IOException {
        try (ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("\r"))) {
            assertEquals('\r', reader.read());
            assertEquals(1, reader.getLineNumber());
            assertEquals(EOF, reader.read());
            assertEquals(1, reader.getLineNumber());
        }
    }

    @Test
    void testEscapingStreamedValueWithEmbeddedMultiCharacterDelimiter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('!')
                .setQuoteMode(QuoteMode.NONE).setRecordSeparator('\n').get();
        final StringBuilder output = new StringBuilder();
        try (StringReader field = new StringReader("a||b");
                CSVPrinter printer = format.print(output)) {
            printer.printRecord(field, "tail");
        }
        assertEquals("a!|!|b||tail\n", output.toString());
    }

    @Test
    void testExplicitHeaderAndSkipRecordWithEmptyInput() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeader("name").setSkipHeaderRecord(true).get();
        try (CSVParser parser = CSVParser.parse("", format)) {
            assertEquals(Collections.singletonList("name"), parser.getHeaderNames());
            assertEquals(Collections.singletonMap("name", 0), parser.getHeaderMap());
            assertNull(parser.getHeaderComment());
            assertTrue(parser.getRecords().isEmpty());
        }
    }

    @Test
    void testFormatsWithDifferentHeaderCommentsAreUnequal() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeaderComments("first").get();
        assertNotEquals(format, format.builder().setHeaderComments("second").get());
    }

    @Test
    void testFormatsWithDifferentRecordSeparatorsAreUnequal() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setRecordSeparator('\n').get();
        assertNotEquals(format, format.builder().setRecordSeparator('\r').get());
    }

    @Test
    void testQuoteOnlyTrailingUnicodeWhitespace() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).setRecordSeparator('\n').get();
        assertEquals("\"a\u3000\",b", format.format("a\u3000", "b"));
    }

    @Test
    void testTrackingRejectsAnUnpairedLowSurrogate() throws IOException {
        try (ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("\uDC00"), StandardCharsets.UTF_8, true)) {
            assertThrows(CharacterCodingException.class, () -> reader.read());
            assertEquals(0, reader.getBytesRead());
        }
    }

    @Test
    void testUnsetEscapeReturnsZero() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape(null).get();
        assertEquals(0, format.getEscapeChar());
    }

    @Test
    void testUnsetQuoteIsOmittedFromDescription() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote(null).get();
        assertFalse(format.toString().contains("QuoteChar="));
    }
}
