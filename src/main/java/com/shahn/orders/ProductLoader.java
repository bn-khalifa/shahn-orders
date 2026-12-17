package com.shahn.orders;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ProductLoader {
    /** Loads products.csv into a Repository keyed by sku. Owner: M3 (SHAHN-16). */
    public static Repository<String, Product> load(Path path) throws IOException {
        Repository<String, Product> repo = new Repository<>();

        try(BufferedReader reader = Files.newBufferedReader(path)){
            reader.readLine();

            String line;
            while((line = reader.readLine()) != null){
                if(line.isBlank()) continue;

                String[] parts = line.split(",");

                if(parts.length != 5){
                    throw new IllegalArgumentException("Expected 5 fields but got " + parts.length + ": " + line);
                }

                String sku = parts[0].trim();
                String name = parts[1].trim();
                Category category = Category.valueOf(parts[2].trim().toUpperCase());
                long price = Long.parseLong(parts[3].trim());
                int stock = Integer.parseInt(parts[4].trim());

                Product product = new Product(sku, name, category, price, stock);

                repo.save(sku, product);
            }
        }

        return repo;
    }
}
