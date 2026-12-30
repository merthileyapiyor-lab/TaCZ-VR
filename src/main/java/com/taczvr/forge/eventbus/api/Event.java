package com.taczvr.forge.eventbus.api;

public class Event {
    public enum Result {
        DENY,
        DEFAULT,
        ALLOW
    }

    private boolean canceled = false;
    private Result result = Result.DEFAULT;

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    public Result getResult() {
        return this.result;
    }

    public void setResult(Result result) {
        this.result = result;
    }
}
