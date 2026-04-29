package linearprobing;

public class LinearProbingDriver {
    public static void main(String[] args) {
        System.out.println("=== Testing Linear Probing Hash Table ===\n");
        
        LinearProbingHashST<String, Integer> hashST = new LinearProbingHashST<>();
        
        // Test put operations
        System.out.println("Adding key-value pairs:");
        testPut(hashST, "apple", 1);
        testPut(hashST, "banana", 2);
        testPut(hashST, "cherry", 3);
        testPut(hashST, "date", 4);
        testPut(hashST, "elderberry", 5);
        testPut(hashST, "fig", 6);
        testPut(hashST, "grape", 7);
        testPut(hashST, "honeydew", 8);
        
        System.out.println("\nSize: " + hashST.size());
        System.out.println("Table size: " + hashST.getTableSize());
        
        // Test get operations
        System.out.println("\n=== Testing get operations ===");
        System.out.println("get(\"apple\"): " + hashST.get("apple"));
        System.out.println("get(\"cherry\"): " + hashST.get("cherry"));
        System.out.println("get(\"honeydew\"): " + hashST.get("honeydew"));
        System.out.println("get(\"kiwi\"): " + hashST.get("kiwi") + " (expected: null)");
        
        // Test update
        System.out.println("\n=== Testing update ===");
        System.out.println("Updating \"apple\" to 10");
        hashST.put("apple", 10);
        System.out.println("get(\"apple\"): " + hashST.get("apple"));
        
        // Test contains
        System.out.println("\n=== Testing contains ===");
        System.out.println("Contains \"banana\"? " + hashST.contains("banana"));
        System.out.println("Contains \"kiwi\"? " + hashST.contains("kiwi"));
        
        // Test delete
        System.out.println("\n=== Testing delete ===");
        System.out.println("Deleting \"date\"");
        hashST.delete("date");
        System.out.println("Contains \"date\"? " + hashST.contains("date"));
        System.out.println("Size after delete: " + hashST.size());
        
        // Test put with null value (should delete)
        System.out.println("\n=== Testing put with null value ===");
        System.out.println("put(\"elderberry\", null)");
        hashST.put("elderberry", null);
        System.out.println("Contains \"elderberry\"? " + hashST.contains("elderberry"));
        System.out.println("Size: " + hashST.size());
        
        // Display all keys
        System.out.println("\n=== All keys in hash table ===");
        displayTable(hashST);
        
        // Test resize behavior
        System.out.println("\n=== Testing resize behavior ===");
        LinearProbingHashST<Integer, String> resizeTest = new LinearProbingHashST<>(4);
        System.out.println("Initial table size: " + resizeTest.getTableSize());
        
        for (int i = 1; i <= 10; i++) {
            resizeTest.put(i, "Value" + i);
            System.out.println("Added key " + i + ", size: " + resizeTest.size() + 
                             ", table size: " + resizeTest.getTableSize());
        }
        
        System.out.println("\n=== Testing linear probing (cluster formation) ===");
        LinearProbingHashST<TestKey, String> probeTest = new LinearProbingHashST<>(10);
        
        // Create keys that hash to the same value
        TestKey key1 = new TestKey("A", 5);
        TestKey key2 = new TestKey("B", 5);
        TestKey key3 = new TestKey("C", 5);
        TestKey key4 = new TestKey("D", 5);
        
        probeTest.put(key1, "First");
        probeTest.put(key2, "Second");
        probeTest.put(key3, "Third");
        probeTest.put(key4, "Fourth");
        
        System.out.println("Added 4 keys that hash to index 5");
        System.out.println("All keys retrievable:");
        System.out.println("key1: " + probeTest.get(key1));
        System.out.println("key2: " + probeTest.get(key2));
        System.out.println("key3: " + probeTest.get(key3));
        System.out.println("key4: " + probeTest.get(key4));
        
        // Show cluster using proper generic type
        System.out.println("\nTable contents showing cluster:");
        LinearProbingHashST.Entry<TestKey, String>[] table = probeTest.getTable();
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null) {
                System.out.println("Index " + i + ": " + table[i].key + " -> " + table[i].val);
            }
        }
        
        System.out.println("\n=== Test Complete ===");
    }
    
    private static void testPut(LinearProbingHashST<String, Integer> st, String key, Integer val) {
        System.out.println("put(\"" + key + "\", " + val + ")");
        st.put(key, val);
    }
    
    private static void displayTable(LinearProbingHashST<String, Integer> st) {
        LinearProbingHashST.Entry<String, Integer>[] table = st.getTable();
        System.out.println("Index | Key -> Value");
        System.out.println("------|-------------");
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null) {
                System.out.printf("%5d | %s -> %d%n", i, table[i].key, table[i].val);
            }
        }
    }
    
    // Helper class to demonstrate clustering
    static class TestKey {
        String name;
        int hashCode;
        
        TestKey(String name, int hashCode) {
            this.name = name;
            this.hashCode = hashCode;
        }
        
        @Override
        public int hashCode() {
            return hashCode;
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TestKey)) return false;
            TestKey other = (TestKey) obj;
            return name.equals(other.name);
        }
        
        @Override
        public String toString() {
            return name;
        }
    }
}