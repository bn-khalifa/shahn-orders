package com.shahn.orders;

/** Illegal status move, e.g. "Cannot move SO-1001 from DELIVERED to PAID". Owner: M2 (SHAHN-10). */
public class InvalidTransitionException extends Exception {
    // TODO SHAHN-10: shell only; M2 decides the constructor(s) and checked vs unchecked
}
