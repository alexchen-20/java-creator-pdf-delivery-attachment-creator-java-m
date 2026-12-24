package com.example.delivery;

public record Subscriber(String id, String email, Status status) {
    public enum Status { ACTIVE, PAUSED }
}
