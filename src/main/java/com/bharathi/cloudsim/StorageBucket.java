package com.bharathi.cloudsim;

/** Simulated object-storage bucket (like an S3 bucket). */
public class StorageBucket extends Resource {
    private final int sizeGb;

    public StorageBucket(String id, String name, int sizeGb) {
        super(id, name);
        if (sizeGb < 1) {
            throw new IllegalArgumentException("sizeGb must be at least 1");
        }
        this.sizeGb = sizeGb;
    }

    @Override public String type() { return "bucket"; }

    @Override public double hourlyCost() { return sizeGb * 0.0001; }

    @Override protected String extraJson() { return ",\"sizeGb\":" + sizeGb; }
}
