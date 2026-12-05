package com.bharathi.cloudsim;

/** Simulated virtual machine (like an EC2 instance). */
public class VirtualMachine extends Resource {
    private final int vCpus;
    private final int memoryGb;

    public VirtualMachine(String id, String name, int vCpus, int memoryGb) {
        super(id, name);
        if (vCpus < 1 || memoryGb < 1) {
            throw new IllegalArgumentException("vCpus and memoryGb must be at least 1");
        }
        this.vCpus = vCpus;
        this.memoryGb = memoryGb;
    }

    @Override public String type() { return "vm"; }

    @Override public double hourlyCost() { return vCpus * 0.02 + memoryGb * 0.005; }

    @Override protected String extraJson() {
        return ",\"vCpus\":" + vCpus + ",\"memoryGb\":" + memoryGb;
    }
}
