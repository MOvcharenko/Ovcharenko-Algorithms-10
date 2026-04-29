package linearprobing;

public class LinearProbingHashST<Key, Value> {
    private int N;  // number of key-value pairs in the table
    private int M = 16;  // size of linear-probing table
    private Entry<Key, Value>[] table;  // single array for key-value pairs
    
    // Changed from private to public static for accessibility
    public static class Entry<Key, Value> {
        public Key key;
        public Value val;
        
        Entry(Key key, Value val) {
            this.key = key;
            this.val = val;
        }
        
        public Key getKey() { return key; }
        public Value getVal() { return val; }
    }
    
    public LinearProbingHashST() {
        table = (Entry<Key, Value>[]) new Entry[M];
    }
    
    public LinearProbingHashST(int capacity) {
        M = capacity;
        table = (Entry<Key, Value>[]) new Entry[M];
    }
    
    private int hash(Key key) {
        return (key.hashCode() & 0x7fffffff) % M;
    }
    
    private void resize(int capacity) {
        LinearProbingHashST<Key, Value> temp = new LinearProbingHashST<>(capacity);
        for (int i = 0; i < M; i++) {
            if (table[i] != null) {
                temp.put(table[i].key, table[i].val);
            }
        }
        table = temp.table;
        M = temp.M;
    }
    
    public void put(Key key, Value val) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        
        if (val == null) {
            delete(key);
            return;
        }
        
        if (N >= M/2) resize(2 * M);
        
        int i;
        for (i = hash(key); table[i] != null; i = (i + 1) % M) {
            if (table[i].key.equals(key)) {
                table[i].val = val;
                return;
            }
        }
        table[i] = new Entry<>(key, val);
        N++;
    }
    
    public Value get(Key key) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        
        for (int i = hash(key); table[i] != null; i = (i + 1) % M) {
            if (table[i].key.equals(key))
                return table[i].val;
        }
        return null;
    }
    
    public void delete(Key key) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        if (!contains(key)) return;
        
        int i = hash(key);
        while (!key.equals(table[i].key)) {
            i = (i + 1) % M;
        }
        
        table[i] = null;
        
        // Rehash all keys in the same cluster
        i = (i + 1) % M;
        while (table[i] != null) {
            Key keyToRedo = table[i].key;
            Value valToRedo = table[i].val;
            table[i] = null;
            N--;
            put(keyToRedo, valToRedo);
            i = (i + 1) % M;
        }
        
        N--;
        
        if (N > 0 && N <= M/8) resize(M/2);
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
            if (table[i] != null)
                queue.add(table[i].key);
        }
        return queue;
    }
    
    // Method for debugging/visualization
    public Entry<Key, Value>[] getTable() {
        return table;
    }
}