package comp371.finalproject;

import java.time.Instant;

public record Comment(String author, String text, Instant createdAt) {
}
