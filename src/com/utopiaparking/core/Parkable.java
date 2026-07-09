package com.utopiaparking.core;

public interface Parkable {
    void park(String location);
    void unpark();
    boolean isParked();
}
