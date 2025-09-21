package com.hoglin.obscureswap.game;

public class TaskProgress {
    private boolean completed;

    public boolean isCompleted(){ return completed; }
    public void complete(){ this.completed = true; }
}