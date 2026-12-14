package com.aqu.coding.auth.cp;

import java.util.*;

/**
 * Extensible Competitive Programming curriculum catalog (Levels 0..4, 68 modules).
 * New levels or modules can be registered via constructor without modifying service or UI code.
 */
public final class CpCatalog {
    private final List<CpTopic> topics;
    private final Map<String, CpTopic> byId;

    public CpCatalog(List<CpTopic> modules) {
        Objects.requireNonNull(modules);
        Map<String, CpTopic> index = new LinkedHashMap<>();
        for (CpTopic t : modules) {
            if (index.putIfAbsent(t.id(), t) != null) {
                throw new IllegalArgumentException("Duplicate CP topic id: " + t.id());
            }
        }
        // Validate referential integrity of all prerequisites
        for (CpTopic t : modules) {
            for (String pre : t.prerequisites()) {
                if (!index.containsKey(pre)) {
                    throw new IllegalArgumentException("Topic " + t.id() + " references unknown prerequisite: " + pre);
                }
            }
        }
        // Validate DAG acyclicity via 3-color DFS
        Map<String, Integer> state = new HashMap<>();
        for (CpTopic t : modules) {
            if (state.getOrDefault(t.id(), 0) == 0 && hasCycle(t.id(), index, state)) {
                throw new IllegalArgumentException("Cycle detected in CP prerequisite graph at: " + t.id());
            }
        }
        this.topics = List.copyOf(modules);
        this.byId = Collections.unmodifiableMap(index);
    }

    private static boolean hasCycle(String id, Map<String, CpTopic> index, Map<String, Integer> state) {
        state.put(id, 1);
        for (String pre : index.get(id).prerequisites()) {
            int s = state.getOrDefault(pre, 0);
            if (s == 1) return true;
            if (s == 0 && hasCycle(pre, index, state)) return true;
        }
        state.put(id, 2);
        return false;
    }

    public static CpCatalog defaultCatalog() {
        List<CpTopic> all = new ArrayList<>();
        all.addAll(Level0Catalog.topics());
        all.addAll(Level1Catalog.topics());
        all.addAll(Level2Catalog.topics());
        all.addAll(Level3Catalog.topics());
        all.addAll(Level4Catalog.topics());
        return new CpCatalog(all);
    }

    public List<CpTopic> topics() { return topics; }

    public Optional<CpTopic> find(String id) { return Optional.ofNullable(byId.get(id)); }
}
