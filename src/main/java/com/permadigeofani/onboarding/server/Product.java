package com.permadigeofani.onboarding.server;

import java.util.LinkedHashMap;
import java.util.Map;

class Product {
    final int id;
    Status status = Status.DRAFT;
    String rejectReason;
    /** The values being worked on. */
    Map<String, Object> data = new LinkedHashMap<>();
    /** The values that customers see. Null until the first approval. */
    Map<String, Object> published;

    Product(int id) {
        this.id = id;
    }

    Map<String, Object> toJson() {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", id);
        json.put("status", status.name());
        json.put("rejectReason", rejectReason);
        json.putAll(data);
        return json;
    }
}
