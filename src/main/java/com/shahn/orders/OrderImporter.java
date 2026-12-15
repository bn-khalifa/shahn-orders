package com.shahn.orders;

import java.nio.file.Path;

// TODO M5 (note from M1): what the merged records expect from the importer
//  1. Compute the total yourself: product.pricePiastres() * quantity, as long (hub M1(5): total = price x quantity).
//     Order only checks that the total is above 0; it has no price, so it cannot check the multiplication.
//  2. Every order starts NEW (pass OrderStatus.NEW), then walks step by step with moveTo (M2) to the file's status.
//  3. Build Customer from the trimmed phone and name; Customer throws "Phone must be 11 digits: <phone>" itself.
//  4. See the note on ImportResult: Main also needs the products and the Inventory.
/** Imports the day's orders. Owner: M5 (SHAHN-22, SHAHN-23). */
public class OrderImporter {

    public ImportResult importDay(Path products, Path orders) {
        // TODO SHAHN-22
        throw new UnsupportedOperationException("TODO SHAHN-22");
    }
}
