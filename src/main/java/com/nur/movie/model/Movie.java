package com.nur.movie.model;

import java.util.List;

// This is my "POJO" (Plain Old Java Object) for a Movie.
// It's just a data holder.
public class Movie {
    private int id;
    private String title;
    private int lengthSeconds;
    private Person director;
    private List<Person> actors;

    // Constructor
    public Movie(int id, String title, int lengthSeconds, Person director, List<Person> actors) {
        this.id = id;
        this.title = title;
        this.lengthSeconds = lengthSeconds;
        this.director = director;
        this.actors = actors;
    }

    // Just a bunch of getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getLengthSeconds() {
        return lengthSeconds;
    }

    public Person getDirector() {
        return director;
    }

    public List<Person> getActors() {
        return actors;
    }

    // A helper for debugging, just to print movie info
    @Override
    public String toString() {
        return "Movie{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", lengthSeconds=" + lengthSeconds +
                ", director=" + director.getName() +
                ", actors=" + actors.size() +
                '}';
    }
}