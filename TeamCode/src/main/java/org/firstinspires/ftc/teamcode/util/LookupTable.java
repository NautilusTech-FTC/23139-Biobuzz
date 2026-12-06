package org.firstinspires.ftc.teamcode.util;

import java.util.Map;
import java.util.TreeMap;

public class LookupTable {
    private final TreeMap<Double, Double> table = new TreeMap<>();

    public void put(double key, double value) {
        table.put(key, value);
    }

    public double getNearest(double value) {
        if (table.isEmpty()) return 0;

        Map.Entry<Double, Double> floor = table.floorEntry(value);
        Map.Entry<Double, Double> ceil = table.ceilingEntry(value);

        if (floor == null) return ceil.getValue();
        if (ceil == null) return floor.getValue();

        return (Math.abs(value - floor.getKey()) <= Math.abs(ceil.getKey() - value) ? floor.getValue() : ceil.getValue());
    }
}
