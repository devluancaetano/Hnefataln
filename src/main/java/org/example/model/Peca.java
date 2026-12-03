package org.example.model;

public enum Peca {
    REI, DEFENSORES, ATACANTES;

    public boolean eLadoDefensor() {
        return this == REI || this == DEFENSORES;
    }
}
