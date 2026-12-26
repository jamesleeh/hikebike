package com.jamesleeh.hikebike;

import java.time.Duration;
import java.util.UUID;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

public final class AppContext {
    private final WorkoutStore store;
    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucket;
    public AppContext() {
        Region region = Region.of(env("AWS_REGION", "us-east-1"));
        String table = env("DYNAMODB_TABLE", "HikeBikeWorkouts");
        bucket = env("S3_BUCKET", "");
        if (bucket.isBlank()) throw new IllegalStateException("S3_BUCKET must be configured");
        store = new WorkoutStore(DynamoDbClient.builder().region(region).build(), table);
        s3 = S3Client.builder().region(region).build();
        presigner = S3Presigner.builder().region(region).build();
    }
    public WorkoutStore store() { return store; }
    public String upload(String originalName, String contentType, byte[] bytes) {
        String ext = "";
        if (originalName != null && originalName.lastIndexOf('.') >= 0) ext = originalName.substring(originalName.lastIndexOf('.')).replaceAll("[^a-zA-Z0-9.]", "");
        String key = "workouts/" + UUID.randomUUID() + ext;
        s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key)
            .contentType(contentType == null || contentType.isBlank() ? "application/octet-stream" : contentType).build(), RequestBody.fromBytes(bytes));
        return key;
    }
    public String imageUrl(String key) {
        if (key == null || key.isBlank()) return "";
        var request = GetObjectRequest.builder().bucket(bucket).key(key).build();
        return presigner.presignGetObject(GetObjectPresignRequest.builder().signatureDuration(Duration.ofMinutes(30)).getObjectRequest(request).build()).url().toString();
    }
    public void close() { presigner.close(); s3.close(); }
    private static String env(String key, String fallback) { String value = System.getenv(key); return value == null || value.isBlank() ? fallback : value; }
}
