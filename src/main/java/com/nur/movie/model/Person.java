package com.nur.movie.model;

import java.util.Objects;

// My "POJO" for a Person. This person can be an actor or a director.
// Uniquely identified by their name.
public class Person {
    private String name;
    private String nationality;

    // Constructor
    public Person(String name, String nationality) {
        this.name = name;
        this.nationality = nationality;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getNationality() {
        return nationality;
    }

    // I need to override equals() and hashCode() so I can
    // check if a person is in a list, etc.
    // The check is *only* based on the name, as required.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(name, person.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Person{" +
                "name='" + name + '\'' +
                ", nationality='" + nationality + '\'' +
                '}';
    }
}