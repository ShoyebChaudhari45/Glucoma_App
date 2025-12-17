package com.example.glucoma.network.model;

public class HistoryResponse {

    public String prediction;
    public String confidence;
    public Timestamp timestamp;
    public String image_base64;

    public static class Timestamp {
        public String $date;
    }
}
