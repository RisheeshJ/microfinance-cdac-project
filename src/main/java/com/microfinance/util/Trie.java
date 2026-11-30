package com.microfinance.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * A TRIE (prefix tree) used for customer-name autocomplete.
 * Every letter is a step down the tree, so finding all names that start with "ra"
 * takes only as many steps as the letters typed, no matter how many customers exist.
 *
 *            (root)
 *             / \
 *            r   s ...
 *            |
 *            a --- v --- i   (Ravi)
 *            |
 *            h --- u --- l   (Rahul)
 */
public class Trie {

    private static class Node {
        final Map<Character, Node> children = new TreeMap<>();   // TreeMap keeps letters in A-Z order
        final Set<String> words = new TreeSet<>();               // names that end exactly at this node
    }

    private final Node root = new Node();

    // 'key' is what is searched (lower-cased), 'display' is the name shown to the user.
    public void insert(String key, String display) {
        Node node = root;
        for (char ch : key.toLowerCase().toCharArray()) {
            node = node.children.computeIfAbsent(ch, c -> new Node());
        }
        node.words.add(display);
    }

    public List<String> suggest(String prefix, int limit) {
        Node node = root;
        for (char ch : prefix.toLowerCase().toCharArray()) {
            node = node.children.get(ch);
            if (node == null) {
                return new ArrayList<>();       // nobody starts with this prefix
            }
        }
        Set<String> found = new LinkedHashSet<>();
        collect(node, found, limit);
        return new ArrayList<>(found);
    }

    // walk down the tree below 'node' collecting names, stop when we have enough
    private void collect(Node node, Set<String> found, int limit) {
        for (String w : node.words) {
            if (found.size() >= limit) return;
            found.add(w);
        }
        for (Node child : node.children.values()) {
            if (found.size() >= limit) return;
            collect(child, found, limit);
        }
    }
}
