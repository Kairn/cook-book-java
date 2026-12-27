package io.esoma.cbj.ds;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * This class implements the classic skip list data structure that supports search, add, and removal
 * of elements with an average O(log n) complexity. Skip list is an alternative to self-balancing
 * binary trees for maintaining a sorted set; it is a popular choice for Memtable implementation in
 * LSM tree backed database systems. This particular implementation also allows duplicate primitive
 * values to be inserted.
 */
public class SkipList<E extends Comparable<E>> {

    public static final int LEVELS = 11;
    public static final double PASS_RATE = 0.45;

    private final Random random = new Random();

    private SkipNode sentinel = new SkipNode(null);
    private int size = 0;

    public int size() {
        return size;
    }

    public boolean contains(E element) {
        return search(element, null) != null;
    }

    public void add(E element) {
        Object[] pointers = new Object[LEVELS];
        SkipNode sn = search(element, pointers);
        if (sn != null) {
            int prevCount = sn.count;
            sn.setElement(element);
            this.size += (sn.count - prevCount);
            return;
        }

        // Make a new node for the new element.
        SkipNode nn = new SkipNode(element);
        this.size++;
        for (int level = LEVELS - 1; level >= 0; --level) {
            if (level < (LEVELS - 1) && !pass()) {
                break;
            }
            SkipNode preNode = (SkipNode) pointers[level]; // Guaranteed to be safe.
            preNode.link(nn, level);
        }
    }

    public boolean remove(E element) {
        Object[] pointers = new Object[LEVELS];
        SkipNode sn = search(element, pointers);
        if (sn == null) {
            return false;
        }

        this.size--;
        if (sn.count > 1) {
            sn.count--;
            return true;
        }

        // Remove the node.
        for (int level = 0; level < LEVELS; ++level) {
            ((SkipNode) pointers[level]).unlink(sn, level); // Guaranteed to be safe.
        }
        return true;
    }

    public void clear() {
        this.sentinel = new SkipNode(null);
        this.size = 0;
    }

    public List<E> toList() {
        List<E> list = new ArrayList<>(this.size);
        int level = LEVELS - 1;
        SkipNode curNode = sentinel.next(level);
        while (curNode != null) {
            for (int i = 0; i < curNode.count; ++i) {
                list.add(curNode.element);
            }
            curNode = curNode.next(level);
        }
        return list;
    }

    private SkipNode search(E element, Object[] pointers) {
        SkipNode found = null;
        SkipNode curNode = this.sentinel;
        for (int level = 0; level < LEVELS; ++level) {
            while (curNode.next(level) != null && curNode.next(level).element.compareTo(element) < 0) {
                curNode = curNode.next(level);
            }
            if (curNode.next(level) != null && curNode.next(level).element.compareTo(element) == 0) {
                found = curNode.next(level);
            }
            if (pointers != null) {
                pointers[level] = curNode;
            } else if (found != null) {
                return found;
            }
        }
        return found;
    }

    private boolean pass() {
        return this.random.nextDouble() <= PASS_RATE;
    }

    private class SkipNode implements Comparable<SkipNode> {

        private E element;
        private final Object[] pointers; // Arrays of SkipNode.
        private int count;

        public SkipNode(E element) {
            this.element = element;
            this.pointers = new Object[SkipList.LEVELS];
            this.count = 1;
        }

        public SkipNode next(int level) {
            return (SkipNode) this.pointers[level]; // Guaranteed to be safe.
        }

        public void setElement(E element) {
            if (this.element.equals(element)) {
                this.count++;
            } else {
                this.element = element;
                this.count = 1;
            }
        }

        public void link(SkipNode sn, int level) {
            Object next = this.pointers[level];
            this.pointers[level] = sn;
            sn.pointers[level] = next;
        }

        public void unlink(SkipNode sn, int level) {
            if (this.pointers[level] == sn) {
                this.pointers[level] = sn.pointers[level];
            }
        }

        @Override
        public int compareTo(SkipNode o) {
            if (this.element == null) {
                return o.element == null ? 0 : -1;
            } else if (o.element == null) {
                return 1;
            }
            return this.element.compareTo(o.element);
        }

        @Override
        public int hashCode() {
            return super.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return super.equals(obj);
        }
    }
}
