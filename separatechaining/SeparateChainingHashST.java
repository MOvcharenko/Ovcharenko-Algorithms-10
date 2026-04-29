package separatechaining;

public class SeparateChainingHashST<Key, Value> {
    private int N;  // number of key-value pairs
    private int M;  // hash table size
    private Node<Key, Value>[] st;  // array of Node objects (single array)
    
    // Changed from private to public static for accessibility
    public static class Node<Key, Value> {
        public Key key;
        public Value val;
        public Node<Key, Value> next;
        
        Node(Key key, Value val, Node<Key, Value> next) {
            this.key = key;
            this.val = val;
            this.next = next;
        }
        
        public Key getKey() { return key; }
        public Value getVal() { return val; }
        public Node<Key, Value> getNext() { return next; }
    }
    
    public SeparateChainingHashST() {
        this(997);
    }
    
    public SeparateChainingHashST(int M) {
        this.M = M;
        st = (Node<Key, Value>[]) new Node[M];
    }
    
    private int hash(Key key) {
        return (key.hashCode() & 0x7fffffff) % M;
    }
    
    public Value get(Key key) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        int i = hash(key);
        for (Node<Key, Value> x = st[i]; x != null; x = x.next) {
            if (key.equals(x.key))
                return x.val;
        }
        return null;
    }
    
    public void put(Key key, Value val) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        if (val == null) {
            delete(key);
            return;
        }
        
        int i = hash(key);
        st[i] = new Node<>(key, val, st[i]);
        N++;
    }
    
    public void delete(Key key) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        int i = hash(key);
        st[i] = delete(st[i], key);
    }
    
    private Node<Key, Value> delete(Node<Key, Value> x, Key key) {
        if (x == null) return null;
        if (key.equals(x.key)) {
            N--;
            return x.next;
        }
        x.next = delete(x.next, key);
        return x;
    }
    
    public boolean contains(Key key) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        return get(key) != null;
    }
    
    public boolean isEmpty() {
        return N == 0;
    }
    
    public int size() {
        return N;
    }
    
    public int getTableSize() {
        return M;
    }
    
    public Iterable<Key> keys() {
        java.util.Queue<Key> queue = new java.util.LinkedList<>();
        for (int i = 0; i < M; i++) {
            for (Node<Key, Value> x = st[i]; x != null; x = x.next) {
                queue.add(x.key);
            }
        }
        return queue;
    }
    
    // Method for visualization
    public Node<Key, Value>[] getTable() {
        return st;
    }
}