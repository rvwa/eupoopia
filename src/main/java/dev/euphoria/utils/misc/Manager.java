package dev.euphoria.utils.misc;

import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Manager<T> {

    @Setter
    protected List<T> elements;

    public Manager(List<T> elements) {
        this.elements = elements;
    }

    public Manager() {
        this.elements = new ArrayList<>();
    }

    public List<T> getElements() {
        return elements;
    }
}
