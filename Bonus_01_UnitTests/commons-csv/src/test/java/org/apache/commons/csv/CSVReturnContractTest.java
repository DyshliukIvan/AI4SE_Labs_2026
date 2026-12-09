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
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;
import java.io.StringReader;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Verifies that alternate return paths honor the specified object identity.
 */
class CSVReturnContractTest {

    @Test
    void testCommentMarkerAtEofReturnsTheSuppliedToken() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        try (Lexer lexer = new Lexer(format, new ExtendedBufferedReader(new StringReader("#")))) {
            final Token token = new Token();
            assertSame(token, lexer.nextToken(token));
            assertEquals(Token.Type.EOF, token.type);
            assertFalse(token.isReady);
        }
    }

    @Test
    void testPutInReturnsTheSuppliedMapWithoutHeaderMapping() throws IOException {
        try (CSVParser parser = CSVParser.parse("value\n", CSVFormat.DEFAULT)) {
            final Map<String, String> target = new LinkedHashMap<>();
            target.put("existing", "kept");
            assertSame(target, parser.nextRecord().putIn(target));
            assertEquals(Collections.singletonMap("existing", "kept"), target);
        }
    }

    @Test
    void testUnchangedTrimReturnsTheOriginalCharSequence() {
        final StringBuilder input = new StringBuilder("value");
        assertSame(input, CSVFormat.trim(input));
    }
}
