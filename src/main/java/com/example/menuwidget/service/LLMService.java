package com.example.menuwidget.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LLMService {

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private static final int LIMIT = 30; // 30 requests per 15 minutes
    private static final long WINDOW_MS = 15 * 60 * 1000;

    record Window(AtomicInteger count, long start) {}

    public boolean allowRequest(String clientId) {
        String key = clientId == null ? "anon" : clientId;
        Window w = windows.computeIfAbsent(key, k -> new Window(new AtomicInteger(0), System.currentTimeMillis()));
        long now = System.currentTimeMillis();
        if (now - w.start > WINDOW_MS) {
            windows.put(key, new Window(new AtomicInteger(1), now));
            return true;
        }
        return w.count.incrementAndGet() <= LIMIT;
    }

    public Map<String, Object> generate(String rawItemName, String model) {
        String item = sanitize(rawItemName);
        String chosenModel = (model == null || model.isBlank()) ? "gpt-3.5" : model;

        List<Map<String, String>> options = new ArrayList<>();

        // simulate different menu item suggestions like Python code
        String lower = item.toLowerCase();
        String style = chosenModel.contains("4") ? "elegant" : "lively";

        if (lower.contains("paneer") || lower.contains("tikka")) {
            options.add(option(limitWords("Smoky, spiced " + item + " with charred edges and creamy notes, crafted in a " + style + " style.", 30),
                    "Pair it with a chilled Mango Lassi."));
            options.add(option(limitWords("Grilled " + item + " served with tangy chutney and aromatic herbs for a rich, flavorful bite.", 30),
                    "Pair it with mint lemonade."));
            options.add(option(limitWords("Char-grilled " + item + " infused with Indian spices, offering a bold and creamy taste.", 30),
                    "Pair it with sweet lassi."));
        } else if (lower.contains("pizza")) {
            options.add(option(limitWords("Hand-tossed " + item + " with bubbling cheese and vibrant toppings, baked for a perfect bite.", 30),
                    "Pair it with garlic breadsticks."));
            options.add(option(limitWords("Crispy crust " + item + " layered with tangy sauce, melted cheese, and fresh veggies.", 30),
                    "Pair it with cola."));
            options.add(option(limitWords(item + " topped with premium cheese blend and sun-dried tomatoes for a gourmet twist.", 30),
                    "Pair it with sparkling water."));
        } else if (lower.contains("burger")) {
            options.add(option(limitWords("Juicy " + item + " stacked with crisp veggies and a soft bun, delivering bold, satisfying flavor.", 30),
                    "Pair it with crispy fries."));
            options.add(option(limitWords(item + " grilled to perfection with smoky barbecue sauce and cheddar cheese.", 30),
                    "Pair it with onion rings."));
            options.add(option(limitWords("Double-stacked " + item + " with lettuce, tomato, and creamy aioli for a hearty bite.", 30),
                    "Pair it with cold coffee."));
        } else if (lower.contains("biryani")) {
            options.add(option(limitWords("Aromatic " + item + " with layered spices and tender grains, finished with fragrant herbs.", 30),
                    "Pair it with raita."));
            options.add(option(limitWords("Slow-cooked " + item + " infused with saffron and garnished with caramelized onions.", 30),
                    "Pair it with cucumber salad."));
            options.add(option(limitWords("Richly spiced " + item + " served with boiled eggs and fresh coriander.", 30),
                    "Pair it with yogurt drink."));
        } else {
            options.add(option(limitWords("Tasty " + item + " made with quality ingredients and balanced flavors, perfect for quick cravings.", 30),
                    "Pair it with a refreshing iced tea."));
            options.add(option(limitWords(item + " prepared with seasonal produce and chef’s signature spices.", 30),
                    "Pair it with lemonade."));
            options.add(option(limitWords("Light and flavorful " + item + " ideal for a healthy snack or meal.", 30),
                    "Pair it with herbal tea."));
        }

        return Map.of(
                "options", options,
                "model", chosenModel
        );
    }

    private Map<String, String> option(String description, String upsell) {
        return Map.of("description", description, "upsell", upsell);
    }

    private String sanitize(String s) {
        if (s == null) return "Item";
        return s.trim().replaceAll("\\s+", " ");
    }

    private String limitWords(String s, int maxWords) {
        String[] parts = s.split("\\s+");
        if (parts.length <= maxWords) return s;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxWords; i++) {
            if (i > 0) sb.append(" ");
            sb.append(parts[i]);
        }
        sb.append(".");
        return sb.toString();
    }
}
