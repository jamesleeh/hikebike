package com.jamesleeh.hikebike;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;

public final class WorkoutStore {
    private final DynamoDbClient dynamo;
    private final String table;

    public WorkoutStore(DynamoDbClient dynamo, String table) { this.dynamo = dynamo; this.table = table; }

    public void save(Workout w) {
        dynamo.putItem(PutItemRequest.builder().tableName(table).item(Map.ofEntries(
            Map.entry("year", s(w.year())),
            Map.entry("id", s(w.id())),
            Map.entry("type", s(w.type())),
            Map.entry("date", s(w.date())),
            Map.entry("miles", s(w.miles())),
            Map.entry("elevationGain", s(w.elevationGain())),
            Map.entry("minutes", s(w.minutes())),
            Map.entry("location", s(w.location())),
            Map.entry("comments", s(w.comments())),
            Map.entry("imageKey", s(w.imageKey())),
            Map.entry("createdAt", s(w.createdAt())))).build());
    }

    public Workout find(String year, String id) {
        Map<String, AttributeValue> item = dynamo.getItem(GetItemRequest.builder().tableName(table)
            .key(Map.of("year", s(year), "id", s(id))).consistentRead(true).build()).item();
        return item == null || item.isEmpty() ? null : from(item);
    }

    public List<Workout> forYear(String year) {
        List<Workout> rows = new ArrayList<>();
        Map<String, AttributeValue> key = Map.of(":year", s(year));
        Map<String, AttributeValue> start = null;
        do {
            var builder = QueryRequest.builder().tableName(table)
                .keyConditionExpression("#yr = :year").expressionAttributeNames(Map.of("#yr", "year"))
                .expressionAttributeValues(key);
            if (start != null && !start.isEmpty()) builder.exclusiveStartKey(start);
            var response = dynamo.query(builder.build());
            response.items().stream().map(WorkoutStore::from).forEach(rows::add);
            start = response.lastEvaluatedKey();
        } while (start != null && !start.isEmpty());
        rows.sort(Comparator.comparing(Workout::date).thenComparing(Workout::createdAt).reversed());
        return rows;
    }

    private static Workout from(Map<String, AttributeValue> m) {
        return new Workout(v(m,"year"),v(m,"id"),v(m,"type"),v(m,"date"),v(m,"miles"),
            v(m,"elevationGain"),v(m,"minutes"),v(m,"location"),v(m,"comments"),v(m,"imageKey"),v(m,"createdAt"));
    }
    private static AttributeValue s(String value) { return AttributeValue.builder().s(value == null ? "" : value).build(); }
    private static String v(Map<String, AttributeValue> m, String key) { return m.getOrDefault(key, s("")).s(); }
}
