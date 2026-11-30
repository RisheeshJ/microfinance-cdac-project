package com.microfinance.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrieTest {

    private Trie names() {
        Trie t = new Trie();
        for (String n : new String[]{"Rahul Sharma", "Ravi Kumar", "Priya Verma", "Raman Singh"}) {
            t.insert(n, n);                              // full name
            for (String word : n.split("\\s+")) {
                t.insert(word, n);                       // each word
            }
        }
        return t;
    }

    @Test
    void suggests_names_by_prefix_in_alphabetical_order() {
        List<String> r = names().suggest("ra", 10);
        assertEquals(List.of("Rahul Sharma", "Raman Singh", "Ravi Kumar"), r);
    }

    @Test
    void matches_the_second_word_and_ignores_case() {
        assertEquals(List.of("Rahul Sharma"), names().suggest("SHA", 10));
    }

    @Test
    void respects_the_limit() {
        assertEquals(2, names().suggest("r", 2).size());
    }

    @Test
    void unknown_prefix_gives_empty_list() {
        assertEquals(0, names().suggest("zzz", 10).size());
    }
}
