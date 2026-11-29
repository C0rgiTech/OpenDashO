package com.preemptive.dasho.support.json;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamException;
import java.io.Serializable;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

public final class LinkedTreeMap<K, V>
extends AbstractMap<K, V>
implements Serializable {
    private static final Comparator<Object> NATURAL_ORDER = new Comparator<Object>(){

        @Override
        public int compare(Object param1, Object param2) {
            return ((Comparable)param1).compareTo(param2);
        }
    };
    public Comparator<? super K> comparator;
    public Node<K, V> root;
    public int size = 0;
    public int modCount = 0;
    public final Node<K, V> header = new Node();
    private KeySet keySet;
    private EntrySet entrySet;

    public LinkedTreeMap() {
        this(NATURAL_ORDER);
    }

    public LinkedTreeMap(Comparator<? super K> param1) {
        this.comparator = param1 != null ? param1 : NATURAL_ORDER;
    }

    @Override
    public int size() {
        return this.size;
    }

    public V get(Object param1) {
        Node<K, V> v2 = this.put(param1);
        return v2 != null ? (V)v2.value : null;
    }

    @Override
    public boolean containsKey(Object param1) {
        if (this.put(param1) == null) return false;
        return true;
    }

    public V put(K param1, V param2) {
        if (param1 == null) {
            throw new NullPointerException("key == null");
        }
        Node<K, V> v3 = this.getNode(param1, true);
        var v4 = v3.value;
        v3.value = param2;
        return v4;
    }

    @Override
    public void clear() {
        this.root = null;
        this.size = 0;
        ++this.modCount;
        Node<K, V> v1 = this.header;
        v1.prev = v1;
        v1.next = v1;
    }

    @Override
    public V remove(Object param1) {
        V v;
        Node<K, V> v2 = this.removeInternalByKey(param1);
        if (v2 != null) {
            v = v2.value;
            return v;
        }
        v = null;
        return v;
    }

    public final Node<K, V> getNode(K param1, boolean param2) {
        Node<K, V> v7;
        Comparator<? super K> v3 = this.comparator;
        Node<K, V> v4 = this.root;
        int v5 = 0;
        if (v4 != null) {
            Comparable<Object> v10 = v3 == NATURAL_ORDER ? (Comparable<Object>)param1 : null;
            while (true) {
                if ((v5 = v10 != null ? v10.compareTo(v4.key) : v3.compare(param1, v4.key)) == 0) {
                    return v4;
                }
                v7 = v5 < 0 ? v4.left : v4.right;
                if (v7 == null) break;
                v4 = v7;
            }
        }
        if (!param2) {
            return null;
        }
        Node<K, V> v6 = this.header;
        if (v4 != null) {
            v7 = new Node<K, V>(v4, param1, v6, v6.prev);
            if (v5 < 0) {
                v4.left = v7;
            } else {
                v4.right = v7;
            }
            this.rebalance(v4, true);
        } else {
            if (v3 == NATURAL_ORDER && !(param1 instanceof Comparable)) {
                throw new ClassCastException(param1.getClass().getName() + " is not Comparable");
            }
            v7 = new Node<K, V>(v4, param1, v6, v6.prev);
            this.root = v7;
        }
        ++this.size;
        ++this.modCount;
        return v7;
    }

    public final Node<K, V> put(Object param1) {
        Node<K, V> node;
        try {
            node = param1 == null ? null : this.getNode((K)param1, false);
        }
        catch (ClassCastException classCastException) {
            return null;
        }
        return node;
    }

    public final Node<K, V> findByEntry(Map.Entry<?, ?> param1) {
        Node<K, V> v2 = this.put(param1.getKey());
        if (v2 == null) return null;
        if (!this.equal(v2.value, param1.getValue())) return null;
        boolean bl = true;
        boolean v3 = bl;
        if (!v3) return null;
        Node<K, V> node = v2;
        return node;
    }

    private final boolean equal(Object param1, Object param2) {
        if (param1 == param2) return true;
        if (param1 == null) return false;
        if (!param1.equals(param2)) return false;
        return true;
    }

    public final void removeInternal(Node<K, V> param1, boolean param2) {
        Node v5;
        Node v4;
        Node v3;
        if (param2) {
            param1.prev.next = param1.next;
            param1.next.prev = param1.prev;
        }
        v3 = param1.left;
        v4 = param1.right;
        v5 = param1.parent;
        if (v3 != null && v4 != null) {
            Node v6 = v3.height > v4.height ? v3.last() : v4.first();
            this.removeInternal(v6, false);
            int v7 = 0;
            v3 = param1.left;
            if (v3 != null) {
                v7 = v3.height;
                v6.left = v3;
                v3.parent = v6;
                param1.left = null;
            }
            int v8 = 0;
            v4 = param1.right;
            if (v4 != null) {
                v8 = v4.height;
                v6.right = v4;
                v4.parent = v6;
                param1.right = null;
            }
            v6.height = Math.max(v7, v8) + 1;
            this.replaceInParent(param1, v6);
            return;
        }
        if (v3 != null) {
            this.replaceInParent(param1, v3);
            param1.left = null;
        } else if (v4 != null) {
            this.replaceInParent(param1, v4);
            param1.right = null;
        } else {
            this.replaceInParent(param1, null);
        }
        this.rebalance(v5, false);
        --this.size;
        ++this.modCount;
    }

    public final Node<K, V> removeInternalByKey(Object param1) {
        Node<K, V> v2 = this.put(param1);
        if (v2 != null) {
            this.removeInternal(v2, true);
        }
        return v2;
    }

    private final void replaceInParent(Node<K, V> param1, Node<K, V> param2) {
        Node v3 = param1.parent;
        param1.parent = null;
        if (param2 != null) {
            param2.parent = v3;
        }
        if (v3 != null) {
            if (v3.left == param1) {
                v3.left = param2;
            } else {
                assert (v3.right == param1);
                v3.right = param2;
            }
        } else {
            this.root = param2;
        }
    }

    private final void rebalance(Node<K, V> param1, boolean param2) {
        Node<K, V> v3 = param1;
        while (v3 != null) {
            block15: {
                int v13;
                Node v10;
                int v11;
                int v12;
                Node v9;
                Node v4;
                block16: {
                    block11: {
                        int v8;
                        int v7;
                        int v6;
                        block14: {
                            Node v5;
                            block12: {
                                block13: {
                                    block10: {
                                        v4 = v3.left;
                                        v5 = v3.right;
                                        v6 = v4 != null ? v4.height : 0;
                                        v7 = v5 != null ? v5.height : 0;
                                        v8 = v6 - v7;
                                        if (v8 != -2) break block10;
                                        v9 = v5.left;
                                        v12 = v9 != null ? v9.height : 0;
                                        v13 = v12 - (v11 = (v10 = v5.right) != null ? v10.height : 0);
                                        if (v13 == -1 || v13 == 0 && !param2) break block11;
                                        assert (v13 == 1);
                                        break block12;
                                    }
                                    if (v8 == 2) {
                                        v9 = v4.left;
                                        v12 = v9 != null ? v9.height : 0;
                                        v13 = v12 - (v11 = (v10 = v4.right) != null ? v10.height : 0);
                                        if (v13 == 1 || v13 == 0 && !param2) {
                                            this.rotateRight(v3);
                                        } else {
                                            assert (v13 == -1);
                                            this.rotateLeft(v4);
                                            this.rotateRight(v3);
                                        }
                                        if (param2) {
                                            return;
                                        }
                                        break block15;
                                    }
                                }
                                if (v8 != 0) break block14;
                                v3.height = v6 + 1;
                                if (param2) {
                                    return;
                                }
                                break block15;
                            }
                            this.rotateRight(v5);
                            this.rotateLeft(v3);
                            break block16;
                        }
                        assert (v8 == -1 || v8 == 1);
                        v3.height = Math.max(v6, v7) + 1;
                        if (!param2) {
                            return;
                        }
                        break block15;
                    }
                    this.rotateLeft(v3);
                }
                if (param2) {
                    return;
                }
                break block15;
            }
            v3 = v3.parent;
        }
    }

    private final void rotateLeft(Node<K, V> param1) {
        Node v2 = param1.left;
        Node v3 = param1.right;
        Node v4 = v3.left;
        Node v5 = v3.right;
        param1.right = v4;
        if (v4 != null) {
            v4.parent = param1;
        }
        this.replaceInParent(param1, v3);
        v3.left = param1;
        param1.parent = v3;
        param1.height = Math.max(v2 != null ? v2.height : 0, v4 != null ? v4.height : 0) + 1;
        v3.height = Math.max(param1.height, v5 != null ? v5.height : 0) + 1;
    }

    private final void rotateRight(Node<K, V> param1) {
        Node v2 = param1.left;
        Node v3 = param1.right;
        Node v4 = v2.left;
        Node v5 = v2.right;
        param1.left = v5;
        if (v5 != null) {
            v5.parent = param1;
        }
        this.replaceInParent(param1, v2);
        v2.right = param1;
        param1.parent = v2;
        param1.height = Math.max(v3 != null ? v3.height : 0, v5 != null ? v5.height : 0) + 1;
        v2.height = Math.max(param1.height, v4 != null ? v4.height : 0) + 1;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        KeySet v1 = this.keySet;
        return v1 != null ? v1 : (this.keySet = new KeySet());
    }

    @Override
    public Set<K> keySet() {
        EntrySet entrySet;
        EntrySet v1 = this.entrySet;
        if (v1 != null) {
            entrySet = v1;
            return entrySet;
        }
        entrySet = this.entrySet = new EntrySet();
        return entrySet;
    }

    private final Object writeReplace() throws ObjectStreamException {
        return new LinkedHashMap(this);
    }

    private final void readObject(ObjectInputStream param1) throws IOException {
        throw new InvalidObjectException("Deserialization is unsupported");
    }

    public final class EntrySet
    extends AbstractSet<K> {
        @Override
        public int size() {
            return LinkedTreeMap.this.size;
        }

        @Override
        public java.util.Iterator<K> iterator() {
            return new Iterator<K>(){

                @Override
                public K next() {
                    return this.nextNode().key;
                }
            };
        }

        @Override
        public boolean contains(Object param1) {
            return LinkedTreeMap.this.containsKey(param1);
        }

        @Override
        public boolean remove(Object param1) {
            if (LinkedTreeMap.this.removeInternalByKey(param1) == null) return false;
            return true;
        }

        @Override
        public void clear() {
            LinkedTreeMap.this.clear();
        }
    }

    public class KeySet
    extends AbstractSet<Map.Entry<K, V>> {
        @Override
        public int size() {
            return LinkedTreeMap.this.size;
        }

        @Override
        public java.util.Iterator<Map.Entry<K, V>> iterator() {
            return new Iterator<Map.Entry<K, V>>(){

                @Override
                public Map.Entry<K, V> next() {
                    return this.nextNode();
                }
            };
        }

        @Override
        public boolean contains(Object param1) {
            if (!(param1 instanceof Map.Entry)) return false;
            if (LinkedTreeMap.this.findByEntry((Map.Entry)param1) == null) return false;
            return true;
        }

        @Override
        public boolean remove(Object param1) {
            if (!(param1 instanceof Map.Entry)) {
                return false;
            }
            Node v2 = LinkedTreeMap.this.findByEntry((Map.Entry)param1);
            if (v2 == null) {
                return false;
            }
            LinkedTreeMap.this.removeInternal(v2, true);
            return true;
        }

        @Override
        public void clear() {
            LinkedTreeMap.this.clear();
        }
    }

    private abstract class Iterator<T>
    implements java.util.Iterator<T> {
        public Node<K, V> next;
        public Node<K, V> lastReturned;
        public int expectedModCount;

        public Iterator() {
            this.next = LinkedTreeMap.this.header.next;
            this.lastReturned = null;
            this.expectedModCount = LinkedTreeMap.this.modCount;
        }

        @Override
        public final boolean hasNext() {
            if (this.next == LinkedTreeMap.this.header) return false;
            return true;
        }

        public final Node<K, V> nextNode() {
            Node v1 = this.next;
            if (v1 == LinkedTreeMap.this.header) {
                throw new NoSuchElementException();
            }
            if (LinkedTreeMap.this.modCount == this.expectedModCount) {
                this.next = v1.next;
                this.lastReturned = v1;
                return v1;
            }
            throw new ConcurrentModificationException();
        }

        @Override
        public final void remove() {
            if (this.lastReturned == null) {
                throw new IllegalStateException();
            }
            LinkedTreeMap.this.removeInternal(this.lastReturned, true);
            this.lastReturned = null;
            this.expectedModCount = LinkedTreeMap.this.modCount;
        }
    }

    public static final class Node<K, V>
    implements Map.Entry<K, V> {
        public Node<K, V> parent;
        public Node<K, V> left;
        public Node<K, V> right;
        public Node<K, V> next;
        public Node<K, V> prev;
        public final K key;
        public V value;
        public int height;

        public Node() {
            this.key = null;
            this.prev = this;
            this.next = this;
        }

        public Node(Node<K, V> param1, K param2, Node<K, V> param3, Node<K, V> param4) {
            this.parent = param1;
            this.key = param2;
            this.height = 1;
            this.next = param3;
            this.prev = param4;
            param4.next = this;
            param3.prev = this;
        }

        @Override
        public K getKey() {
            return this.key;
        }

        @Override
        public V getValue() {
            return this.value;
        }

        @Override
        public V setValue(V param1) {
            V v2 = this.value;
            this.value = param1;
            return v2;
        }

        @Override
        public boolean equals(Object param1) {
            if (!(param1 instanceof Map.Entry)) return false;
            Map.Entry v2 = (Map.Entry)param1;
            if (this.key == null) {
                if (v2.getKey() != null) return false;
            } else if (!this.key.equals(v2.getKey())) return false;
            if (this.value == null) {
                if (v2.getValue() != null) return false;
                return true;
            } else if (!this.value.equals(v2.getValue())) return false;
            return true;
        }

        @Override
        public int hashCode() {
            int n;
            int n2 = this.key == null ? 0 : this.key.hashCode();
            if (this.value == null) {
                n = 0;
                return n2 ^ n;
            }
            n = this.value.hashCode();
            return n2 ^ n;
        }

        public String toString() {
            return this.key + "=" + this.value;
        }

        public Node<K, V> first() {
            Node<K, V> v1 = this;
            Node<K, V> v2 = v1.left;
            while (v2 != null) {
                v1 = v2;
                v2 = v1.left;
            }
            return v1;
        }

        public Node<K, V> last() {
            Node<K, V> v1 = this;
            Node<K, V> v2 = v1.right;
            while (v2 != null) {
                v1 = v2;
                v2 = v1.right;
            }
            return v1;
        }
    }
}
