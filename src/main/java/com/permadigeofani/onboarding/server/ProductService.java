package com.permadigeofani.onboarding.server;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The business rules of the demo: statuses, validation and bulk upload. */
class ProductService {
    private static final List<String> FIELDS = List.of("name", "description", "price", "startDate", "endDate");
    private static final List<String> CSV_HEADER = List.of("name", "price", "startDate", "endDate");

    private final Map<Integer, Product> products = new HashMap<>();
    private final boolean withBug;
    private int nextId = 1;

    ProductService(boolean withBug) {
        this.withBug = withBug;
    }

    Product create(Map<String, Object> values) {
        Product product = new Product(nextId++);
        merge(product, values);
        products.put(product.id, product);
        return product;
    }

    Product find(int id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ApiException(404, "Product " + id + " was not found");
        }
        return product;
    }

    Map<String, Object> findInCatalog(int id) {
        Product product = find(id);
        if (product.published == null) {
            throw new ApiException(404, "Product " + id + " is not published");
        }
        return product.published;
    }

    Product perform(int id, String action, Map<String, Object> values) {
        Product product = find(id);
        if (!product.status.allows(action)) {
            throw new ApiException(409, "Action '" + action + "' is not allowed for status " + product.status);
        }
        switch (action) {
            case "edit" -> merge(product, values);
            case "submit" -> {
                validate(product.data);
                product.rejectReason = null;
                product.status = Status.WAITING_FOR_APPROVAL;
            }
            case "approve" -> {
                product.published = new LinkedHashMap<>(product.data);
                product.status = Status.PUBLISHED;
            }
            case "reject" -> {
                Object reason = values.get("reason");
                if (isEmpty(reason)) {
                    throw new ApiException(422, "Reason is required", "reason");
                }
                product.rejectReason = reason.toString();
                product.status = Status.REJECTED;
            }
            case "revise" -> {
                Map<String, Object> revised = new LinkedHashMap<>(product.data);
                revised.putAll(onlyKnownFields(values));
                if (withBug && !values.containsKey("description")) {
                    revised.put("description", null); // the defect from the case study
                }
                validate(revised);
                product.data = revised;
                product.status = Status.WAITING_FOR_APPROVAL;
            }
            case "delete" -> products.remove(id);
            default -> throw new ApiException(404, "Unknown action " + action);
        }
        return product;
    }

    /** Creates a draft for each valid row and reports every invalid row. */
    Map<String, Object> upload(String csv) {
        String[] lines = csv.strip().split("\\R");
        checkHeader(lines[0]);

        List<Map<String, Object>> errors = new ArrayList<>();
        List<Integer> createdIds = new ArrayList<>();
        Set<String> names = new HashSet<>();
        for (int row = 1; row < lines.length; row++) {
            try {
                Map<String, Object> values = parseRow(lines[row]);
                validate(values);
                if (!names.add(values.get("name").toString())) {
                    throw new ApiException(422, "Name is already used in this file", "name");
                }
                createdIds.add(create(values).id);
            } catch (ApiException e) {
                Map<String, Object> error = new LinkedHashMap<>();
                error.put("row", row);
                error.put("field", e.field);
                error.put("message", e.getMessage());
                errors.add(error);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("result", errors.isEmpty() ? "SUCCESS" : createdIds.isEmpty() ? "FAILED" : "PARTIAL");
        result.put("createdIds", createdIds);
        result.put("errors", errors);
        return result;
    }

    private static void checkHeader(String line) {
        List<String> header = List.of(line.split(",", -1));
        for (String column : CSV_HEADER) {
            if (!header.contains(column)) {
                throw new ApiException(422, "Column '" + column + "' is missing", column);
            }
        }
        if (!header.equals(CSV_HEADER)) {
            throw new ApiException(422, "Columns must be " + String.join(",", CSV_HEADER));
        }
    }

    private static Map<String, Object> parseRow(String line) {
        String[] cells = line.split(",", -1);
        if (cells.length != CSV_HEADER.size()) {
            throw new ApiException(422, "Row must have " + CSV_HEADER.size() + " cells");
        }
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < cells.length; i++) {
            values.put(CSV_HEADER.get(i), cells[i].strip());
        }
        String price = values.get("price").toString();
        if (!price.isEmpty()) {
            try {
                values.put("price", Integer.valueOf(price));
            } catch (NumberFormatException e) {
                throw new ApiException(422, "Price must be a whole number", "price");
            }
        }
        return values;
    }

    private static void validate(Map<String, Object> values) {
        for (String field : CSV_HEADER) {
            if (isEmpty(values.get(field))) {
                throw new ApiException(422, "Field '" + field + "' is required", field);
            }
        }
        if (!(values.get("price") instanceof Integer price) || price <= 0) {
            throw new ApiException(422, "Price must be a whole number above 0", "price");
        }
        LocalDate start = parseDate(values, "startDate");
        LocalDate end = parseDate(values, "endDate");
        if (end.isBefore(start)) {
            throw new ApiException(422, "End date must not be before start date", "endDate");
        }
    }

    private static LocalDate parseDate(Map<String, Object> values, String field) {
        try {
            return LocalDate.parse(values.get(field).toString());
        } catch (DateTimeParseException e) {
            throw new ApiException(422, "Date must look like 2030-01-31", field);
        }
    }

    private static void merge(Product product, Map<String, Object> values) {
        product.data.putAll(onlyKnownFields(values));
    }

    private static Map<String, Object> onlyKnownFields(Map<String, Object> values) {
        Map<String, Object> known = new LinkedHashMap<>(values);
        known.keySet().retainAll(FIELDS);
        return known;
    }

    private static boolean isEmpty(Object value) {
        return value == null || value.toString().isBlank();
    }
}
