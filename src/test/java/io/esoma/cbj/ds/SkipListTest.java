package io.esoma.cbj.ds;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.Map.Entry;
import org.junit.jupiter.api.Test;

class SkipListTest {

    @Test
    void testAdd() {
        SkipList<Integer> sl = new SkipList<>();
        sl.add(3);
        sl.add(-900);
        sl.add(800);
        assertTrue(sl.contains(-900));
        assertTrue(sl.contains(800));
        assertFalse(sl.contains(-800));
        sl.clear();
        sl.add(5);
        assertEquals(1, sl.size());
        sl.add(4);
        sl.add(8);
        sl.add(8);
        sl.add(8);
        sl.add(-2);
        sl.add(-1);
        sl.add(89);
        sl.add(0);
        sl.add(0);
        sl.add(9999);
        sl.add(54);
        sl.add(25);
        sl.add(-7);
        sl.add(-7);
        assertEquals(15, sl.size());
        assertTrue(sl.contains(8));
        assertTrue(sl.contains(-7));
        assertTrue(sl.contains(0));
        assertFalse(sl.contains(3));
        assertFalse(sl.contains(-900));
        assertFalse(sl.contains(800));
        sl.add(67);
        sl.add(-2);
        sl.add(-11);
        sl.add(-777);
        sl.add(900);
        sl.add(877);
        sl.add(4);
        sl.add(2);
        sl.add(10);
        sl.add(0);
        sl.add(1);
        assertEquals(26, sl.size());
        assertEquals(
                List.of(
                        -777, -11, -7, -7, -2, -2, -1, 0, 0, 0, 1, 2, 4, 4, 5, 8, 8, 8, 10, 25, 54, 67, 89, 877, 900,
                        9999),
                sl.toList());
    }

    @Test
    void testRemove() {
        SkipList<Integer> sl = new SkipList<>();
        List<Integer> list = List.of(-1, -2, -3, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, -4, -5, -6, -6, -7);
        for (int e : list) {
            sl.add(e);
        }
        assertEquals(19, sl.size());
        assertTrue(sl.contains(0));
        assertFalse(sl.contains(-9));
        assertTrue(sl.contains(-7));
        assertTrue(sl.remove(-7));
        assertFalse(sl.remove(-7));
        assertTrue(sl.remove(-6));
        assertTrue(sl.remove(-6));
        assertFalse(sl.remove(-6));
        assertTrue(sl.remove(0));
        assertFalse(sl.remove(0));
        assertFalse(sl.remove(-8));
        assertFalse(sl.remove(122));
        assertFalse(sl.remove(Integer.MAX_VALUE));

        sl.add(0);
        sl.add(0);
        sl.add(-1);
        sl.add(2);
        sl.add(-7);
        sl.add(-6);
        sl.add(11);
        sl.add(Integer.MIN_VALUE);
        assertEquals(23, sl.size());
        assertEquals(
                List.of(Integer.MIN_VALUE, -7, -6, -5, -4, -3, -2, -1, -1, 0, 0, 1, 2, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
                sl.toList());
    }

    @Test
    void testLargeCase() {
        SkipList<Integer> sl = new SkipList<>();
        TreeMap<Integer, Integer> map = new TreeMap<>();
        for (int i = 1; i <= 19999; ++i) {
            map.compute(i * -1, (k, v) -> v == null ? 1 : v + 1);
            sl.add(i * -1);
            map.compute(i * 10, (k, v) -> v == null ? 1 : v + 1);
            sl.add(i * 10);
            map.compute(i, (k, v) -> v == null ? 1 : v + 1);
            sl.add(i);
        }
        for (int e = -6666; e <= 10000; ++e) {
            map.compute(e, (k, v) -> (v == null || v == 1) ? null : v - 1);
            assertEquals(e != 0, sl.remove(e));
        }

        List<Integer> list = new ArrayList<>(20000 * 3);
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            int key = entry.getKey();
            int value = entry.getValue();
            while (value > 0) {
                list.add(key);
                --value;
            }
        }
        assertEquals(list, sl.toList());
    }
}
