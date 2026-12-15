package com.shahn.orders;

// TODO M4 (note from M1): what the merged records expect from the parser
//  1. Trim every value before it reaches a record (brief: "Trim every value").
//     Customer rejects an untrimmed phone: line 10 (SO-1008) is " 01234567890 " and must still be imported.
//  2. Only reject a quantity that is not a whole number: "Quantity is not a number: two" (line 11).
//     Do NOT reject 0 or negatives here: the brief says "Quantity must be positive: 0" (line 20)
//     comes from the Order record, which already throws it with that exact text.
//  3. The phone check ("Phone must be 11 digits: 0101234567", line 15) also comes from Customer, not the parser.
/** Owner: M4 (SHAHN-19, SHAHN-20). */
public class OrderLineParser {

    /** Throws IllegalArgumentException with the reason. */
    public ParsedLine parse(String line) {
        // TODO SHAHN-19
        throw new UnsupportedOperationException("TODO SHAHN-19");
    }
}
