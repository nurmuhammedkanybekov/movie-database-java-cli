package com.nur.movie.model;

// This is a simple helper class I made to store all the
// options the user types after the 'l' command.
public class ListCommandOptions {

    // An enum for my sort options. This is cleaner than strings.
    public enum SortOrder {
        TITLE_ASC,
        LENGTH_ASC,
        LENGTH_DESC
    }

    private boolean verbose = false;
    private String titleRegex = null;
    private String directorRegex = null;
    private String actorRegex = null;
    private SortOrder sortOrder = SortOrder.TITLE_ASC; // This is the default

    // Just getters and setters
    public boolean isVerbose() {
        return verbose;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    public String getTitleRegex() {
        return titleRegex;
    }

    public void setTitleRegex(String titleRegex) {
        this.titleRegex = titleRegex;
    }

    public String getDirectorRegex() {
        return directorRegex;
    }

    public void setDirectorRegex(String directorRegex) {
        this.directorRegex = directorRegex;
    }

    public String getActorRegex() {
        return actorRegex;
    }

    public void setActorRegex(String actorRegex) {
        this.actorRegex = actorRegex;
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
    }
}