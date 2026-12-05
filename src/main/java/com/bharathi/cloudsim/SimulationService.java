package com.bharathi.cloudsim;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Business logic: create, control and price simulated cloud resources. */
public class SimulationService {
    private final Map<String, Resource> resources = new ConcurrentHashMap<>();
    private final AtomicInteger counter = new AtomicInteger();

    private String nextId(String prefix) { return prefix + "-" + counter.incrementAndGet(); }

    public Resource createVm(String name, int vCpus, int memoryGb) {
        Resource r = new VirtualMachine(nextId("vm"), name, vCpus, memoryGb);
        resources.put(r.getId(), r);
        return r;
    }

    public Resource createBucket(String name, int sizeGb) {
        Resource r = new StorageBucket(nextId("bucket"), name, sizeGb);
        resources.put(r.getId(), r);
        return r;
    }

    public List<Resource> list() {
        List<Resource> all = new ArrayList<>(resources.values());
        all.sort((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()));
        return all;
    }

    public Resource get(String id) { return resources.get(id); }

    public boolean delete(String id) { return resources.remove(id) != null; }

    /** Total hourly cost of resources that are currently running. */
    public double runningHourlyCost() {
        return resources.values().stream()
                .filter(r -> r.getState() == ResourceState.RUNNING)
                .mapToDouble(Resource::hourlyCost)
                .sum();
    }
}
