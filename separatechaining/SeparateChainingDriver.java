package separatechaining;

public class SeparateChainingDriver {
    public static void main(String[] args) {
        System.out.println("=== Testing Separate Chaining Hash Table ===\n");
        
        SeparateChainingHashST<String, Integer> hashST = new SeparateChainingHashST<>(10);
        
        // Test put operations
        System.out.println("Adding key-value pairs:");
        System.out.println("put(\"apple\", 1)");
        hashST.put("apple", 1);
        System.out.println("put(\"banana\", 2)");
        hashST.put("banana", 2);
        System.out.println("put(\"cherry\", 3)");
        hashST.put("cherry", 3);
        System.out.println("put(\"date\", 4)");
        hashST.put("date", 4);
        System.out.println("put(\"elderberry\", 5)");
        hashST.put("elderberry", 5);
        System.out.println("put(\"fig\", 6)");
        hashST.put("fig", 6);
        
        System.out.println("\nSize: " + hashST.size());
        System.out.println("Table size: " + hashST.getTableSize());
        
        // Test get operations
        System.out.println("\n=== Testing get operations ===");
        System.out.println("get(\"apple\"): " + hashST.get("apple"));
        System.out.println("get(\"cherry\"): " + hashST.get("cherry"));
        System.out.println("get(\"fig\"): " + hashST.get("fig"));
        System.out.println("get(\"grape\"): " + hashST.get("grape") + " (expected: null)");
        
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
        int count = 0;
        for (String key : hashST.keys()) {
            System.out.println(++count + ". " + key + " -> " + hashST.get(key));
        }
        
        // Test collision handling (demonstrate separate chaining)
        System.out.println("\n=== Testing collision handling ===");
        SeparateChainingHashST<TestKey, String> collisionTest = new SeparateChainingHashST<>(5);
        
        // These keys will hash to the same value
        TestKey key1 = new TestKey("A", 1);
        TestKey key2 = new TestKey("B", 1);
        TestKey key3 = new TestKey("C", 1);
        
        collisionTest.put(key1, "Value1");
        collisionTest.put(key2, "Value2");
        collisionTest.put(key3, "Value3");
        
        System.out.println("Added 3 keys with same hash code to table size 5");
        System.out.println("Size: " + collisionTest.size());
        System.out.println("get(key1): " + collisionTest.get(key1));
        System.out.println("get(key2): " + collisionTest.get(key2));
        System.out.println("get(key3): " + collisionTest.get(key3));
        
        System.out.println("\n=== Test Complete ===");
    }
    
    // Helper class to demonstrate collisions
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