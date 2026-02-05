package knapsack.util;

import knapsack.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class InstanceLoader {
    public static Instance load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path).stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !s.startsWith("#"))
                .collect(Collectors.toList());
        if (lines.size() < 2) throw new IOException("Bad instance format: " + path);
        String[] header = lines.get(0).split("\\s+");
        int n = Integer.parseInt(header[0]);
        int capacity = Integer.parseInt(header[1]);
        Item[] items = new Item[n];
        for (int i = 0; i < n; i++) {
            String[] part = lines.get(1 + i).split("\\s+");
            int v = Integer.parseInt(part[0]);
            int w = Integer.parseInt(part[1]);
            items[i] = new Item(v, w);
        }
        return new Instance(path.getFileName().toString(), n, capacity, items);
    }
}