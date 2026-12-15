package com.shahn.orders;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Optional;

/** Generic store of items by ID, backed by a LinkedHashMap (keeps insertion order). */
public class Repository<ID, T> {
    private final Map<ID, T> items = new LinkedHashMap<>();

    public void save(ID id, T item){
        Objects.requireNonNull(id, "ID must not be null");
        Objects.requireNonNull(item, "Item must not be null");
        items.put(id, item);
    }

    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id, "ID must not be null");
        return Optional.ofNullable(items.get(id));
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }
}
