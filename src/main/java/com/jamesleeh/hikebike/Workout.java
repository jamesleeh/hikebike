package com.jamesleeh.hikebike;

public record Workout(String year, String id, String type, String date, String miles,
                      String elevationGain, String minutes, String location,
                      String comments, String imageKey, String createdAt) { }
