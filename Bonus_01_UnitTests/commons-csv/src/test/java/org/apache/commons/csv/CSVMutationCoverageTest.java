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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.sql.Types;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetMetaDataImpl;
import javax.sql.rowset.RowSetProvider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Checks exact boundaries and observable effects of parsing and printing.
 */
class CSVMutationCoverageTest {

    @Test
    void testDelimiterPrefixAtEofRemainsPartOfTheField() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("|\0").get();
        try (CSVParser parser = CSVParser.parse("left|\0right|", format)) {
            final List<CSVRecord> records = parser.getRecords();
            assertEquals(1, records.size());
            assertEquals(Arrays.asList("left", "right|"), records.get(0).toList());
        }
    }

    @Test
    void testEofTokenReturnsTheSuppliedToken() throws IOException {
        try (Lexer lexer = new Lexer(CSVFormat.DEFAULT, new ExtendedBufferedReader(new StringReader("\n")))) {
            final Token token = new Token();
            assertSame(token, lexer.nextToken(token));
            assertEquals(Token.Type.EOF, token.type);
            assertFalse(token.isReady);
        }
    }

    @Test
    void testEscapedMultiCharacterDelimiterKeepsControlEscapeLettersLiteral() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("anb").setEscape('!').get();
        // The !n and !b in an escaped delimiter stand for letters, not control characters.
        try (CSVParser parser = CSVParser.parse("left!a!n!banbright", format)) {
            final List<CSVRecord> records = parser.getRecords();
            assertEquals(1, records.size());
            assertEquals(Arrays.asList("leftanb", "right"), records.get(0).toList());
        }
    }

    @Test
    void testFirstEndOfLineIsPreservedAfterDifferentLineEnding() throws IOException {
        try (CSVParser parser = CSVParser.parse("first\nsecond\r\n", CSVFormat.DEFAULT)) {
            assertEquals("first", parser.nextRecord().get(0));
            assertEquals("\n", parser.getFirstEndOfLine());
            assertEquals("second", parser.nextRecord().get(0));
            assertEquals("\n", parser.getFirstEndOfLine());
        }
    }

    @Test
    void testFormatsWithDifferentLeniencySettingsAreUnequal() {
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().setLenientEof(true).get());
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().setTrailingData(true).get());
    }

    @Test
    void testHasCommentDistinguishesAdjacentRecords() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        try (CSVParser parser = CSVParser.parse("# note\nfirst\nsecond\n", format)) {
            final List<CSVRecord> records = parser.getRecords();
            assertEquals(2, records.size());
            assertTrue(records.get(0).hasComment());
            assertEquals("note", records.get(0).getComment());
            assertFalse(records.get(1).hasComment());
        }
    }

    @Test
    void testMinimalQuotingAtDefaultCommentCharacterBoundary() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote('\'').get();
        assertEquals("'\"','#',$", format.format("\"", "#", "$"));
    }

    @Test
    void testPrinterCanBeUsedByAnotherCallerAfterPrinting() throws Exception {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setCommentMarker('#').setRecordSeparator('\n').get();
        final StringBuilder output = new StringBuilder();
        final RowSetMetaDataImpl metadata = new RowSetMetaDataImpl();
        metadata.setColumnCount(1);
        metadata.setColumnType(1, Types.VARCHAR);
        metadata.setColumnLabel(1, "header");
        try (CSVPrinter printer = format.print(output);
                CachedRowSet rows = RowSetProvider.newFactory().createCachedRowSet();
                Stream<String> fields = Stream.of("stream")) {
            rows.setMetaData(metadata);
            printer.printComment("note");
            printer.printHeaders(rows);
            printer.printRecord(Collections.singletonList("list"));
            printer.printRecord(fields);
            printer.println();

            final FutureTask<Void> task = new FutureTask<>(() -> {
                printer.printRecord("next");
                return null;
            });
            final Thread worker = new Thread(task, "csv-printer-test");
            worker.setDaemon(true);
            worker.start();
            try {
                task.get(3, TimeUnit.SECONDS);
            } finally {
                task.cancel(true);
            }
        }
        assertEquals("# note\nheader\nlist\nstream\n\nnext\n", output.toString());
    }

    @Test
    void testPutInReturnsTheSuppliedMapWithItsExistingEntries() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeader("name").get();
        try (CSVParser parser = CSVParser.parse("value\n", format)) {
            final Map<String, String> target = new LinkedHashMap<>();
            target.put("existing", "kept");
            assertSame(target, parser.nextRecord().putIn(target));
            assertEquals(2, target.size());
            assertEquals("kept", target.get("existing"));
            assertEquals("value", target.get("name"));
        }
    }

    @Test
    void testQuoteValueThatIsEntirelyADelimiterPrefix() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals("\"|\"||right", format.format("|", "right"));
        assertEquals("plain||right", format.format("plain", "right"));
    }

    @Test
    void testTrailingEscapeDoesNotMatchTheNulDelimiterAtEof() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter('\0').setEscape('!').get();
        try (CSVParser parser = CSVParser.parse("value!", format)) {
            assertThrows(CSVException.class, parser::nextRecord);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " \t " })
    void testTrimEmptyOrAllWhitespaceCharSequence(final String input) {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setTrim(true).get();
        assertEquals("\"\",next", format.format(new StringBuilder(input), "next"));
    }

    @Test
    void testUtf16SupplementaryCharacterExcludesByteOrderMark() throws IOException {
        try (ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("\uD83D\uDE00"), StandardCharsets.UTF_16, true)) {
            assertEquals('\uD83D', reader.read());
            assertEquals(0, reader.getBytesRead());
            assertEquals('\uDE00', reader.read());
            assertEquals(4, reader.getBytesRead());
        }
    }
}
