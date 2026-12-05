package com.bharathi.cloudsim;

/** Dependency-free unit tests. Exit code 1 if any test fails (so CI fails). */
public class TestRunner {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        run("VM hourly cost is calculated from vCPUs and memory", () ->
            assertEq(0.045, new VirtualMachine("vm-1", "web", 2, 1).hourlyCost(), 1e-9));
        run("new resource starts in STOPPED state", () ->
            assertTrue(new VirtualMachine("vm-1", "web", 1, 1).getState() == ResourceState.STOPPED));
        run("start then stop changes state", () -> {
            Resource r = new VirtualMachine("vm-1", "web", 1, 1);
            r.start(); assertTrue(r.getState() == ResourceState.RUNNING);
            r.stop(); assertTrue(r.getState() == ResourceState.STOPPED);
        });
        run("starting a running resource throws", () ->
            assertThrows(IllegalStateException.class, () -> {
                Resource r = new VirtualMachine("vm-1", "web", 1, 1);
                r.start(); r.start();
            }));
        run("blank name is rejected", () ->
            assertThrows(IllegalArgumentException.class, () -> new StorageBucket("b-1", "  ", 5)));
        run("invalid VM size is rejected", () ->
            assertThrows(IllegalArgumentException.class, () -> new VirtualMachine("vm-1", "web", 0, 4)));
        run("service cost counts only running resources", () -> {
            SimulationService s = new SimulationService();
            Resource a = s.createVm("a", 2, 4);
            s.createVm("b", 4, 8);
            a.start();
            assertEq(a.hourlyCost(), s.runningHourlyCost(), 1e-9);
        });
        run("delete returns false for unknown id", () ->
            assertTrue(!new SimulationService().delete("nope")));
        run("JSON output contains type and state", () -> {
            String j = new StorageBucket("bucket-1", "logs", 10).toJson();
            assertTrue(j.contains("\"type\":\"bucket\"") && j.contains("\"state\":\"STOPPED\""));
        });

        System.out.println("\nTests passed: " + passed + ", failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    interface Check { void run() throws Exception; }

    private static void run(String name, Check c) {
        try { c.run(); passed++; System.out.println("PASS  " + name); }
        catch (Throwable t) { failed++; System.out.println("FAIL  " + name + " -> " + t); }
    }

    private static void assertTrue(boolean cond) { if (!cond) throw new AssertionError("condition was false"); }

    private static void assertEq(double expected, double actual, double eps) {
        if (Math.abs(expected - actual) > eps) throw new AssertionError("expected " + expected + " but was " + actual);
    }

    private static void assertThrows(Class<? extends Throwable> type, Check c) {
        try { c.run(); } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
