package com.shahn.orders;

import java.util.List;
import java.util.Optional;

/** Generic repository backed by a Map<ID, T>. Owner: M3 (SHAHN-14). */
public class Repository<ID, T> {

    // TODO SHAHN-14: M3 decides the backing Map and the save(...) signature

    public Optional<T> findById(ID id) {
        // TODO SHAHN-14
        throw new UnsupportedOperationException("TODO SHAHN-14");
    }

    /** Returns a list nobody can change. */
    public List<T> findAll() {
        // TODO SHAHN-14
        throw new UnsupportedOperationException("TODO SHAHN-14");
    }
}
